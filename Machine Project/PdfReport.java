import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tiny PDF writer with no external libraries (landscape Letter, Courier font).
 * Courier is monospaced, so tables line up by padding text to a fixed number of characters.
 * Long cell text is wrapped onto extra lines; long tables continue on new pages with the header repeated.
 *
 * Usage:
 *   PdfReport pdf = new PdfReport();
 *   pdf.line("Title", true, 16);
 *   pdf.table(headers, widths, rows);
 *   pdf.save(file);
 */
public class PdfReport {

    private static final int PAGE_W = 792;
    private static final int PAGE_H = 612;
    private static final int MARGIN = 36;
    private static final float BODY = 8f;
    private static final float CHAR_W = 0.6f;   // every Courier glyph is 0.6 x the font size wide

    private final List<StringBuilder> pages = new ArrayList<>();
    private float y;

    public PdfReport() {
        newPage();
    }

    private void newPage() {
        pages.add(new StringBuilder());
        y = PAGE_H - MARGIN;
    }

    private void ensureSpace(float needed) {
        if (y - needed < MARGIN + 16) {   // keep room for the page-number footer
            newPage();
        }
    }

    /** How many characters of the given font size fit across one line. */
    public int maxChars(float size) {
        return (int) ((PAGE_W - 2 * MARGIN) / (size * CHAR_W));
    }

    /** Writes one line of text (no wrapping - use table() for long text). */
    public void line(String text, boolean bold, float size) {
        float lead = size * 1.3f;
        ensureSpace(lead);
        y -= lead;
        pages.get(pages.size() - 1)
                .append("BT /").append(bold ? "F2" : "F1").append(' ').append(size).append(" Tf ")
                .append(MARGIN).append(' ').append(y).append(" Td (")
                .append(escape(text)).append(") Tj ET\n");
    }

    public void blank() {
        y -= BODY * 1.3f;
    }

    /** Draws a table. widths are in characters; the total including 2-space gaps must fit maxChars(8). */
    public void table(String[] headers, int[] widths, List<String[]> rows) {
        if (rows.isEmpty()) {
            line("(no records)", false, BODY);
            return;
        }
        printHeader(headers, widths);
        for (String[] row : rows) {
            List<List<String>> cells = new ArrayList<>();
            int height = 1;
            for (int i = 0; i < widths.length; i++) {
                List<String> wrapped = wrap(i < row.length ? row[i] : "", widths[i]);
                cells.add(wrapped);
                height = Math.max(height, wrapped.size());
            }

            int pagesBefore = pages.size();
            ensureSpace(height * BODY * 1.3f);
            if (pages.size() != pagesBefore) {
                printHeader(headers, widths);   // repeat the header on the new page
            }

            for (int k = 0; k < height; k++) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < widths.length; i++) {
                    String part = k < cells.get(i).size() ? cells.get(i).get(k) : "";
                    sb.append(pad(part, widths[i]));
                    if (i < widths.length - 1) {
                        sb.append("  ");
                    }
                }
                line(sb.toString(), false, BODY);
            }
        }
    }

    private void printHeader(String[] headers, int[] widths) {
        StringBuilder sb = new StringBuilder();
        int total = 0;
        for (int i = 0; i < widths.length; i++) {
            sb.append(pad(headers[i], widths[i]));
            total += widths[i];
            if (i < widths.length - 1) {
                sb.append("  ");
                total += 2;
            }
        }
        line(sb.toString(), true, BODY);
        line("-".repeat(total), false, BODY);
    }

    static List<String> wrap(String s, int width) {
        List<String> out = new ArrayList<>();
        String text = (s == null ? "" : s).replace('\t', ' ').replace('\r', ' ').replace('\n', ' ').trim();
        if (text.isEmpty()) {
            out.add("");
            return out;
        }
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" +")) {
            while (word.length() > width) {   // a single word longer than the column (e.g. a file path)
                if (cur.length() > 0) {
                    out.add(cur.toString());
                    cur.setLength(0);
                }
                out.add(word.substring(0, width));
                word = word.substring(width);
            }
            if (cur.length() == 0) {
                cur.append(word);
            } else if (cur.length() + 1 + word.length() <= width) {
                cur.append(' ').append(word);
            } else {
                out.add(cur.toString());
                cur.setLength(0);
                cur.append(word);
            }
        }
        if (cur.length() > 0) {
            out.add(cur.toString());
        }
        return out;
    }

    private static String pad(String s, int width) {
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < width) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '\\' || c == '(' || c == ')') {
                sb.append('\\').append(c);
            } else if (c < 32 || c > 255) {
                sb.append('?');                  // outside the standard font's character set
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Writes the finished PDF to disk. */
    public void save(File file) throws IOException {
        int n = pages.size();
        for (int i = 0; i < n; i++) {            // page-number footer, right aligned
            String footer = "Page " + (i + 1) + " of " + n;
            float x = PAGE_W - MARGIN - footer.length() * BODY * CHAR_W;
            pages.get(i).append("BT /F1 ").append(BODY).append(" Tf ").append(x).append(" 20 Td (")
                    .append(footer).append(") Tj ET\n");
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int objCount = 4 + 2 * n;
        int[] offsets = new int[objCount + 1];

        write(out, "%PDF-1.4\n");
        offsets[1] = out.size();
        write(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) {
            kids.append(5 + 2 * i).append(" 0 R ");
        }
        offsets[2] = out.size();
        write(out, "2 0 obj\n<< /Type /Pages /Kids [" + kids + "] /Count " + n + " >>\nendobj\n");

        offsets[3] = out.size();
        write(out, "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>\nendobj\n");
        offsets[4] = out.size();
        write(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        for (int i = 0; i < n; i++) {
            int pageObj = 5 + 2 * i;
            int contentObj = 6 + 2 * i;
            offsets[pageObj] = out.size();
            write(out, pageObj + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + PAGE_W + " " + PAGE_H + "] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + contentObj + " 0 R >>\nendobj\n");

            byte[] content = pages.get(i).toString().getBytes(StandardCharsets.ISO_8859_1);
            offsets[contentObj] = out.size();
            write(out, contentObj + " 0 obj\n<< /Length " + content.length + " >>\nstream\n");
            out.write(content, 0, content.length);
            write(out, "\nendstream\nendobj\n");
        }

        int xref = out.size();
        StringBuilder x = new StringBuilder();
        x.append("xref\n0 ").append(objCount + 1).append("\n0000000000 65535 f \n");
        for (int i = 1; i <= objCount; i++) {
            x.append(String.format(Locale.ROOT, "%010d 00000 n \n", offsets[i]));
        }
        x.append("trailer\n<< /Size ").append(objCount + 1).append(" /Root 1 0 R >>\nstartxref\n")
                .append(xref).append("\n%%EOF\n");
        write(out, x.toString());

        try (FileOutputStream fo = new FileOutputStream(file)) {
            out.writeTo(fo);
        }
    }

    private static void write(ByteArrayOutputStream out, String s) {
        byte[] b = s.getBytes(StandardCharsets.ISO_8859_1);
        out.write(b, 0, b.length);
    }
}
