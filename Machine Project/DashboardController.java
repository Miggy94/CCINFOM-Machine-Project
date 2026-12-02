import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.DragEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Controller shared by Dashboard.fxml (home + add incident) and ViewRecords.fxml (records table).
 * Each FXML only contains some of the controls below; the rest stay null, so uses are null-checked.
 */
public class DashboardController implements Initializable {

    // ---- shared shell ----
    @FXML private AnchorPane main_form;
    @FXML private AnchorPane homeForm;
    @FXML private AnchorPane addIncidentForm;
    @FXML private AnchorPane recordsForm;
    @FXML private Button homeNavBtn;
    @FXML private Button addIncidentNavBtn;     // "Add Incident"
    @FXML private Button viewRecordsNavBtn;    // "View Records"
    @FXML private Button logout;
    @FXML private Button minimize;
    @FXML private Label username;
    @FXML private Button exit_button;

    // ---- home ----
    @FXML private Label totalCars;   // Total Cars
    @FXML private Label totalRepeatOffenders;    // Total Repeat Offenders
    @FXML private Label totalIncidents;  // Current Total (incidents)
    @FXML private BarChart<String, Number> carsPerMonthChart;

    // ---- Add Incident page (Dashboard.fxml) ----
    @FXML private TextField plateNumField;      // License plate
    @FXML private TextField manufacturerField;       // Manufacturer
    @FXML private TextField colorField;        // Color
    @FXML private TextField typeField;       // Type
    @FXML private TextField incidentDateField;    // Date (yyyy-MM-dd, blank = today)
    @FXML private TextField incidentTimeField;   // Time (HH:mm, blank = now)
    @FXML private TextField incidentDescField;  // Description
    @FXML private ChoiceBox<String> mediaTypeChoice;     // Media type (Video / Image / Audio / Other)
    @FXML private TextArea mediaDescArea;
    @FXML private StackPane mediaDropZone;
    @FXML private VBox mediaDropPrompt;
    @FXML private Label mediaFileName;
    @FXML private Button addIncidentBtn;
    @FXML private Button updateVehicleBtn;
    @FXML private Button deleteVehicleBtn;
    @FXML private Button clearFormBtn;

    // ---- View Records page (ViewRecords.fxml) ----
    @FXML private TableView<VehicleRecord> recordsTable;
    @FXML private TableColumn<VehicleRecord, String> col_plateNum;
    @FXML private TableColumn<VehicleRecord, String> col_manufacturer;
    @FXML private TableColumn<VehicleRecord, String> col_color;
    @FXML private TableColumn<VehicleRecord, String> col_type;
    @FXML private TableColumn<VehicleRecord, String> col_blocking_counter;
    @FXML private TableColumn<VehicleRecord, String> col_incidentTime;
    @FXML private TableColumn<VehicleRecord, String> col_incidentDate;
    @FXML private TextField searchField;
    @FXML private Button repeatOffenderReportBtn;   // "Repeat Offender Report"
    @FXML private Button incidentReportBtn;   // "Incident Report"

    private static final String ACTIVE = "-fx-background-color: linear-gradient(to bottom right, #3a4368, #28966c);";
    private static final String INACTIVE = "-fx-background-color: transparent";

    private double x = 0;
    private double y = 0;

    //Database Tools: every method opens its own Connection with Database.connectDB()
    //(try-with-resources closes it), so no shared connect / prepare / result fields are kept here.

    private File selectedMedia;

    // Bar chart state: ONE series is created once and reused, so Home never rebuilds the chart from scratch.
    private final XYChart.Series<String, Number> carsSeries = new XYChart.Series<>();
    private boolean chartReady = false;
    private String lastChartSnapshot = null;
    private ObservableList<VehicleRecord> records = FXCollections.observableArrayList();

    //Add Incident Button functions
    public void mediaTypeList(){
        if (mediaTypeChoice == null) return;
        mediaTypeChoice.setItems(FXCollections.observableArrayList("Video", "Image", "Audio", "Other"));
    }

    @FXML
    public void mediaDragOver(DragEvent event){
        if (event.getDragboard().hasFiles()) event.acceptTransferModes(TransferMode.COPY);
        event.consume();
    }

    @FXML
    public void mediaDropped(DragEvent event){
        if (event.getDragboard().hasFiles()) {
            setMedia(event.getDragboard().getFiles().get(0));
            event.setDropCompleted(true);
        } else {
            event.setDropCompleted(false);
        }
        event.consume();
    }

    @FXML
    public void chooseMedia() {
        FileChooser chooser = new FileChooser();
        File file = chooser.showOpenDialog(main_form.getScene().getWindow());
        if (file != null) setMedia(file);
    }

    private void setMedia(File file) {
        selectedMedia = file;
        if (mediaTypeChoice != null) mediaTypeChoice.setValue(mediaTypeOf(file));
        mediaFileName.setText(file.getName());
        mediaFileName.setVisible(true);
        mediaFileName.setManaged(true);
        mediaDropPrompt.setVisible(false);
        mediaDropPrompt.setManaged(false);
    }

    private String mediaTypeOf(File f) {
        String n = f.getName().toLowerCase();
        if (n.matches(".*\\.(mp4|mov|avi|mkv|wmv|webm)$")) return "Video";
        if (n.matches(".*\\.(jpg|jpeg|png|gif|bmp|webp)$")) return "Image";
        if (n.matches(".*\\.(mp3|wav|m4a|aac|ogg)$")) return "Audio";
        return "Other";
    }

    private String val(TextField f) {
        return f == null || f.getText() == null ? "" : f.getText().trim();
    }

    /** Plate number as stored: upper case, no spaces or dashes, so "abc 1234" and "ABC-1234" are the same car. */
    private String plate(TextField f) {
        return val(f).toUpperCase().replaceAll("[\\s-]", "");
    }

    private static final int MAX_PLATE_LENGTH = 7;   // Philippine plates: 3 letters + 4 numbers (e.g. ABC1234)

    /** Upper-cases whatever is typed in the plate box and stops it at 7 characters. */
    private void setupPlateField() {
        if (plateNumField == null) return;
        plateNumField.setTextFormatter(new TextFormatter<String>(change -> {
            if (change.isContentChange()) {
                change.setText(change.getText().toUpperCase());
                String compact = change.getControlNewText().replaceAll("[\\s-]", "");
                if (compact.length() > MAX_PLATE_LENGTH) return null;
            }
            return change;
        }));
    }

    private int nextId(Connection c, String table, String column) throws Exception {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(" + column + "), 0) + 1 FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private boolean vehicleExists(Connection c, String plateNum) throws Exception {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM vehicle_records WHERE plateNum = ?")) {
            ps.setString(1, plateNum);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @FXML
    public void addIncident() {
        String plateNum = plate(plateNumField);
        String manufacturer = val(manufacturerField);
        String color = val(colorField);
        String type = val(typeField);
        String incidentDate = checkDate(val(incidentDateField)) ? val(incidentDateField): null;
        String incidentTime = checkTime(val(incidentTimeField)) ? val(incidentTimeField): null;
        String incidentDesc = val(incidentDescField);

        if (plateNum.isEmpty()) { alert(AlertType.ERROR, "Please enter a license plate."); return; }
        if (!validPlateNum(plateNum.toString())) {
               alert(AlertType.ERROR, "License Plate does NOT follow prescribed format e.g: ABC1234"); return;}

        java.sql.Date sqlIncidentDate;
        java.sql.Time sqlIncidentTime;
        try {
            sqlIncidentDate = java.sql.Date.valueOf(incidentDate.isEmpty() ? LocalDate.now() : LocalDate.parse(incidentDate));
            LocalTime t = incidentTime.isEmpty() ? LocalTime.now().withNano(0)
                    : LocalTime.parse(incidentTime.length() == 4 && incidentTime.charAt(1) == ':' ? "0" + incidentTime : incidentTime);
            sqlIncidentTime = java.sql.Time.valueOf(t.withNano(0));
        } catch (Exception e) {
            return;
        }

        Connection c = Database.connectDB();
        if (c == null) { dbError(); return; }
        try {
            c.setAutoCommit(false);

            boolean alreadyOnRecord = vehicleExists(c, plateNum);
            if (!alreadyOnRecord) {
                if (manufacturer.isEmpty() || color.isEmpty() || type.isEmpty()) {
                    c.rollback();
                    alert(AlertType.ERROR, "New vehicle: please fill in Manufacturer, Color and Type.");
                    return;
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO vehicle_records (plateNum, manufacturer, color, type) VALUES (?,?,?,?)")) {
                    ps.setString(1, plateNum);
                    ps.setString(2, manufacturer);
                    ps.setString(3, color);
                    ps.setString(4, type);
                    ps.executeUpdate();
                }
            }

            int eventID = nextId(c, "blockingevent_records", "eventID");
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO blockingevent_records (eventID, plateNum, incidentDate, incidentTime, incidentDesc) VALUES (?,?,?,?,?)")) {
                ps.setInt(1, eventID);
                ps.setString(2, plateNum);
                ps.setDate(3, sqlIncidentDate);
                ps.setTime(4, sqlIncidentTime);
                ps.setString(5, incidentDesc);
                ps.executeUpdate(); // trigger raises blocking_counter
            }

            if (selectedMedia != null) {
                int mediaID = nextId(c, "eventmedia_records", "mediaID");
                String mediaDesc = mediaDescArea.getText() == null ? "" : mediaDescArea.getText().trim();
                if (mediaDesc.isEmpty()) mediaDesc = selectedMedia.getName();
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO eventmedia_records (mediaID, eventID, mediaType, mediaDesc) VALUES (?,?,?,?)")) {
                    ps.setInt(1, mediaID);
                    ps.setInt(2, eventID);
                    ps.setString(3, mediaTypeChoice.getValue() != null ? mediaTypeChoice.getValue() : mediaTypeOf(selectedMedia));
                    ps.setString(4, mediaDesc);
                    ps.executeUpdate();
                }
            }

            // read the counter back so the message shows the merged total
            int counter = 0;
            try (PreparedStatement ps = c.prepareStatement("SELECT blocking_counter FROM vehicle_records WHERE plateNum = ?")) {
                ps.setString(1, plateNum);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) counter = rs.getInt(1);
                }
            }

            c.commit();
            if (alreadyOnRecord) {
                alert(AlertType.INFORMATION, "Plate " + plateNum + " is already on record, so no new row was made.\n"
                        + "Incident " + eventID + " was added and its blocking counter is now " + counter + ".");
            } else {
                alert(AlertType.INFORMATION, "Incident " + eventID + " added for new plate " + plateNum + ".");
            }
            clearForm();
            refreshHome();
        } catch (Exception e) {
            try { c.rollback(); } catch (Exception ignored) { }
            e.printStackTrace();
            alert(AlertType.ERROR, "Could not add incident:\n" + e.getMessage());
        } finally {
            try { c.close(); } catch (Exception ignored) { }
        }
    }

    /** Update: changes Manufacturer / Color / Type of the vehicle with the given license plate. */
    @FXML
    public void updateVehicle() {
        String plateNum = plate(plateNumField);
        String manufacturer = val(manufacturerField);
        String color = val(colorField);
        String type = val(typeField);

        if (plateNum.isEmpty() || manufacturer.isEmpty() || color.isEmpty() || type.isEmpty()) {
            alert(AlertType.ERROR, "Fill in License Plate, Manufacturer, Color and Type to update a vehicle.");
            return;
        }
        try (Connection c = Database.connectDB()) {
            if (c == null) { dbError(); return; }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE vehicle_records SET manufacturer = ?, color = ?, type = ? WHERE plateNum = ?")) {
                ps.setString(1, manufacturer);
                ps.setString(2, color);
                ps.setString(3, type);
                ps.setString(4, plateNum);
                int n = ps.executeUpdate();
                alert(n > 0 ? AlertType.INFORMATION : AlertType.ERROR,
                      n > 0 ? "Vehicle " + plateNum + " updated." : "No vehicle with plate " + plateNum + " exists.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            alert(AlertType.ERROR, "Could not update:\n" + e.getMessage());
        }
    }

    /** Delete: removes the vehicle with the given license plate (its incidents and media cascade). */
    @FXML
    public void deleteVehicle() {
        String plateNum = plate(plateNumField);
        if (plateNum.isEmpty()) { alert(AlertType.ERROR, "Enter the License Plate of the vehicle to delete."); return; }

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setHeaderText(null);
        confirm.setContentText("Delete vehicle " + plateNum + " and ALL of its incidents and media?");
        Optional<ButtonType> opt = confirm.showAndWait();
        if (!opt.isPresent() || !opt.get().equals(ButtonType.OK)) return;

        try (Connection c = Database.connectDB()) {
            if (c == null) { dbError(); return; }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM vehicle_records WHERE plateNum = ?")) {
                ps.setString(1, plateNum);
                int n = ps.executeUpdate();
                alert(n > 0 ? AlertType.INFORMATION : AlertType.ERROR,
                      n > 0 ? "Vehicle " + plateNum + " deleted." : "No vehicle with plate " + plateNum + " exists.");
                if (n > 0) { clearForm(); refreshHome(); }
            }
        } catch (Exception e) {
            e.printStackTrace();
            alert(AlertType.ERROR, "Could not delete:\n" + e.getMessage());
        }
    }

    @FXML
    public void clearForm() {
        TextField[] fields = { plateNumField, manufacturerField, colorField,
                typeField, incidentDateField, incidentTimeField, incidentDescField };
        for (TextField f : fields) if (f != null) f.clear();
        if (mediaDescArea != null) mediaDescArea.clear();
        selectedMedia = null;
        if (mediaTypeChoice != null) mediaTypeChoice.setValue(null);
        if (mediaFileName != null) {
            mediaFileName.setText("");
            mediaFileName.setVisible(false);
            mediaFileName.setManaged(false);
        }
        if (mediaDropPrompt != null) {
            mediaDropPrompt.setVisible(true);
            mediaDropPrompt.setManaged(true);
        }
    }
    //End of Add Incident Button Functions

    //View Records Button functions
    public void recordsShowData() {
        if (recordsTable == null) return;

        col_plateNum.setCellValueFactory(new PropertyValueFactory<>("plateNum"));
        col_manufacturer.setCellValueFactory(new PropertyValueFactory<>("manufacturer"));
        col_color.setCellValueFactory(new PropertyValueFactory<>("color"));
        col_type.setCellValueFactory(new PropertyValueFactory<>("type"));
        col_blocking_counter.setCellValueFactory(new PropertyValueFactory<>("blocking_counter"));
        col_incidentTime.setCellValueFactory(new PropertyValueFactory<>("incidentTime"));
        col_incidentDate.setCellValueFactory(new PropertyValueFactory<>("incidentDate"));

        FilteredList<VehicleRecord> filtered = new FilteredList<>(records, r -> true);
        if (searchField != null) {
            searchField.textProperty().addListener((obs, old, text) -> {
                String q = text == null ? "" : text.toLowerCase().trim();
                filtered.setPredicate(r -> q.isEmpty()
                        || r.getPlateNum().toLowerCase().contains(q)
                        || r.getManufacturer().toLowerCase().contains(q)
                        || r.getColor().toLowerCase().contains(q)
                        || r.getType().toLowerCase().contains(q)
                        || r.getBlocking_counter().contains(q)
                        || r.getIncidentTime().contains(q)
                        || r.getIncidentDate().contains(q));
            });
        }
        recordsTable.setItems(filtered);
        loadRecords();
    }

    private String nz(String s) { return s == null ? "" : s; }

    private void loadRecords() {
        if (recordsTable == null) return;
        records.clear();
        // One row per vehicle: joined only to its MOST RECENT incident, so a car that was logged
        // several times is merged into a single row and just its blocking_counter goes up.
        String sql = "SELECT v.plateNum, v.manufacturer, v.color, v.type, v.blocking_counter, b.incidentTime, b.incidentDate "
                   + "FROM vehicle_records v LEFT JOIN blockingevent_records b ON b.eventID = ("
                   + "    SELECT b2.eventID FROM blockingevent_records b2 WHERE b2.plateNum = v.plateNum "
                   + "    ORDER BY b2.incidentDate DESC, b2.incidentTime DESC, b2.eventID DESC LIMIT 1) "
                   + "ORDER BY b.incidentDate DESC, b.incidentTime DESC, v.plateNum";
        try (Connection c = Database.connectDB()) {
            if (c == null) { dbError(); return; }
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    records.add(new VehicleRecord(
                            nz(rs.getString("plateNum")), nz(rs.getString("manufacturer")),
                            nz(rs.getString("color")), nz(rs.getString("type")),
                            String.valueOf(rs.getInt("blocking_counter")),
                            nz(rs.getString("incidentTime")), nz(rs.getString("incidentDate"))));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** "Incident Report": PDF of the incidents of the selected vehicle, or of all incidents if nothing is selected. */
    @FXML
    public void showIncidentReport() {
        VehicleRecord sel = recordsTable.getSelectionModel().getSelectedItem();
        String sql = "SELECT b.eventID, b.plateNum, b.incidentDate, b.incidentTime, b.incidentDesc, "
                   + "(SELECT COUNT(*) FROM eventmedia_records m WHERE m.eventID = b.eventID) AS media "
                   + "FROM blockingevent_records b " + (sel != null ? "WHERE b.plateNum = ? " : "")
                   + "ORDER BY b.incidentDate DESC, b.incidentTime DESC";
        List<String[]> rows = new ArrayList<>();
        try (Connection c = Database.connectDB()) {
            if (c == null) { dbError(); return; }
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                if (sel != null) ps.setString(1, sel.getPlateNum());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rows.add(new String[] {
                            String.valueOf(rs.getInt("eventID")),
                            nz(rs.getString("plateNum")),
                            nz(rs.getString("incidentDate")),
                            nz(rs.getString("incidentTime")),
                            String.valueOf(rs.getInt("media")),
                            nz(rs.getString("incidentDesc")) });
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            alert(AlertType.ERROR, "Could not build report:\n" + e.getMessage());
            return;
        }

        PdfReport pdf = new PdfReport();
        pdf.line("Incident Report" + (sel != null ? " - " + sel.getPlateNum() : " - all vehicles"), true, 16);
        pdf.line("Generated: " + LocalDate.now() + " " + LocalTime.now().withNano(0), false, 9);
        pdf.line("Total incidents: " + rows.size(), false, 9);
        pdf.blank();
        pdf.table(new String[] { "Event", "Plate", "Date", "Time", "Media", "Description" },
                  new int[] { 6, 10, 10, 8, 5, 98 }, rows);
        savePdf(pdf, "IncidentReport" + (sel != null ? "_" + sel.getPlateNum() : ""));
    }

    /** "Repeat Offender Report": PDF of the vehicles blocked more than once. */
    @FXML
    public void showRepeatOffenderReport() {
        List<String[]> rows = new ArrayList<>();
        try (Connection c = Database.connectDB()) {
            if (c == null) { dbError(); return; }
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT plateNum, manufacturer, color, type, blocking_counter FROM vehicle_records "
                     + "WHERE blocking_counter > 1 ORDER BY blocking_counter DESC, plateNum")) {
                while (rs.next()) {
                    rows.add(new String[] {
                        nz(rs.getString("plateNum")),
                        nz(rs.getString("manufacturer")),
                        nz(rs.getString("color")),
                        nz(rs.getString("type")),
                        String.valueOf(rs.getInt("blocking_counter")) });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            alert(AlertType.ERROR, "Could not build report:\n" + e.getMessage());
            return;
        }

        PdfReport pdf = new PdfReport();
        pdf.line("Repeat Offender Report", true, 16);
        pdf.line("Generated: " + LocalDate.now() + " " + LocalTime.now().withNano(0), false, 9);
        pdf.line("Vehicles blocked more than once: " + rows.size(), false, 9);
        pdf.blank();
        pdf.table(new String[] { "Plate", "Manufacturer", "Color", "Type", "Times Blocked" },
                  new int[] { 10, 20, 15, 15, 13 }, rows);
        savePdf(pdf, "RepeatOffenderReport");
    }

    /** Asks where to save the PDF, writes it, then tries to open it. */
    private void savePdf(PdfReport pdf, String baseName) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save report as PDF");
        chooser.setInitialFileName(baseName + "_" + LocalDate.now() + ".pdf");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF files (*.pdf)", "*.pdf"));
        File file = chooser.showSaveDialog(main_form.getScene().getWindow());
        if (file == null) return;   // user cancelled
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }
        try {
            pdf.save(file);
        } catch (Exception e) {
            e.printStackTrace();
            alert(AlertType.ERROR, "Could not save the PDF:\n" + e.getMessage());
            return;
        }
        alert(AlertType.INFORMATION, "Report saved to:\n" + file.getAbsolutePath());
        openFile(file);
    }

    private void openFile(File file) {
        Thread t = new Thread(() -> {
            try {
                if (java.awt.Desktop.isDesktopSupported()) java.awt.Desktop.getDesktop().open(file);
            } catch (Exception ignored) { }
        });
        t.setDaemon(true);
        t.start();
    }
    //End of View Records Button Functions

    //Home functions
    private void refreshHome() {
        if (totalCars == null) return;
        try (Connection c = Database.connectDB()) {
            if (c == null) return;
            totalCars.setText(scalar(c, "SELECT COUNT(*) FROM vehicle_records"));
            totalRepeatOffenders.setText(scalar(c, "SELECT COUNT(*) FROM vehicle_records WHERE blocking_counter > 1"));
            totalIncidents.setText(scalar(c, "SELECT COUNT(*) FROM blockingevent_records"));

            if (carsPerMonthChart != null) {
                setupChart();
                List<String> months = new ArrayList<>();
                List<Integer> counts = new ArrayList<>();
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery(
                         "SELECT DATE_FORMAT(incidentDate, '%Y-%m') AS m, COUNT(DISTINCT plateNum) AS n "
                         + "FROM blockingevent_records WHERE incidentDate IS NOT NULL GROUP BY m ORDER BY m")) {
                    while (rs.next()) {
                        months.add(rs.getString("m"));
                        counts.add(rs.getInt("n"));
                    }
                }

                // Same numbers as last time -> leave the chart alone (no redraw, nothing to jump around)
                String snapshot = months + "|" + counts;
                if (!snapshot.equals(lastChartSnapshot)) {
                    lastChartSnapshot = snapshot;
                    List<XYChart.Data<String, Number>> points = new ArrayList<>();
                    for (int i = 0; i < months.size(); i++) {
                        points.add(new XYChart.Data<String, Number>(months.get(i), counts.get(i)));
                    }
                    CategoryAxis xAxis = (CategoryAxis) carsPerMonthChart.getXAxis();
                    carsSeries.getData().clear();
                    xAxis.setCategories(FXCollections.observableArrayList(months));
                    carsSeries.getData().addAll(points);

                    // Fixed whole-number Y scale (0..max) so the axis never re-ranges / jumps when Home is shown
                    int max = 1;
                    for (int n : counts) max = Math.max(max, n);
                    NumberAxis yAxis = (NumberAxis) carsPerMonthChart.getYAxis();
                    int step = Math.max(1, (int) Math.ceil(max / 5.0));
                    int upper = ((max + step - 1) / step) * step;
                    yAxis.setAutoRanging(false);
                    yAxis.setLowerBound(0);
                    yAxis.setUpperBound(upper);
                    yAxis.setTickUnit(step);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** One-time chart setup: no animation (that is what made the bars jump on every visit to Home) and whole-number ticks. */
    private void setupChart() {
        if (chartReady || carsPerMonthChart == null) return;
        chartReady = true;
        carsPerMonthChart.setAnimated(false);
        carsPerMonthChart.setLegendVisible(false);
        carsPerMonthChart.setBarGap(4);
        carsPerMonthChart.setCategoryGap(40);   // keeps a single month from drawing one giant bar
        carsPerMonthChart.getXAxis().setAnimated(false);
        carsPerMonthChart.getYAxis().setAnimated(false);

        NumberAxis yAxis = (NumberAxis) carsPerMonthChart.getYAxis();
        yAxis.setMinorTickCount(0);
        yAxis.setTickLabelFormatter(new NumberAxis.DefaultFormatter(yAxis) {
            @Override
            public String toString(Number n) {
                double d = n.doubleValue();
                return d == Math.rint(d) ? String.valueOf((int) d) : "";   // cars are whole numbers
            }
        });

        carsSeries.setName("Cars");
        carsPerMonthChart.getData().add(carsSeries);
    }

    private String scalar(Connection c, String sql) throws Exception {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? String.valueOf(rs.getInt(1)) : "0";
        }
    }
    //End of Home functions

    //Helper functions
    private void report(String title, String body) {
        Alert a = new Alert(AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(title);
        TextArea area = new TextArea(body);
        area.setEditable(false);
        area.setPrefSize(560, 320);
        a.getDialogPane().setContent(area);
        a.setResizable(true);
        a.showAndWait();
    }

    private void alert(AlertType type, String msg) {
        Alert a = new Alert(type);
        a.setTitle(type == AlertType.ERROR ? "Error Message" : "Information Message");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void dbError() {
        alert(AlertType.ERROR, "Cannot connect to the database 'vehicleblocktracker'.\n"
                + "Check that MySQL is running, the SQL script was imported, and the password in Database.java is correct.");
    }

    public void displayUsername(){
        if (username != null && getData.username != null) {
            username.setText(getData.username);
        }
    }

    private boolean isRecordsPage() {
        return recordsTable != null;
    }

    @FXML
    public void switchForm(ActionEvent event){
        if (event.getSource() == homeNavBtn){
            if (isRecordsPage()) openPage("Dashboard.fxml", "home"); else showSection("home");
        }
        else if (event.getSource() == addIncidentNavBtn){
            if (isRecordsPage()) openPage("Dashboard.fxml", "add"); else showSection("add");
        }
        else if (event.getSource() == viewRecordsNavBtn){
            if (isRecordsPage()) showSection("records"); else openPage("ViewRecords.fxml", "records");
        }
    }

    /** section: "home", "add" (Add Incident page) or "records" (View Records page). */
    public void showSection(String section) {
        boolean home = section.equals("home");
        if (homeForm != null) homeForm.setVisible(home);
        if (addIncidentForm != null) addIncidentForm.setVisible(section.equals("add"));
        if (recordsForm != null) recordsForm.setVisible(section.equals("records"));

        if (homeNavBtn != null) homeNavBtn.setStyle(home ? ACTIVE : INACTIVE);
        if (addIncidentNavBtn != null) addIncidentNavBtn.setStyle(section.equals("add") ? ACTIVE : INACTIVE);
        if (viewRecordsNavBtn != null) viewRecordsNavBtn.setStyle(section.equals("records") ? ACTIVE : INACTIVE);

        if (home) refreshHome();
        if (section.equals("records")) loadRecords();
    }

    /** Swap the current window's content for another FXML page that shares this controller. */
    private void openPage(String fxml, String section) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();
            DashboardController next = loader.getController();
            next.showSection(section);

            Scene scene = main_form.getScene();
            Stage stage = (Stage) scene.getWindow();
            scene.setRoot(root);
            next.enableDrag(root, stage);
        } catch (Exception e) {
            e.printStackTrace();
            alert(AlertType.ERROR, "Could not open " + fxml + ":\n" + e);
        }
    }

    void enableDrag(Parent root, Stage stage) {
        root.setOnMousePressed((MouseEvent event) -> {
            x = event.getSceneX();
            y = event.getSceneY();
        });
        root.setOnMouseDragged((MouseEvent event) -> {
            stage.setX(event.getScreenX() - x);
            stage.setY(event.getScreenY() - y);
            stage.setOpacity(0.8);
        });
        root.setOnMouseReleased((MouseEvent event) -> stage.setOpacity(1));
    }

    public void logout() {
        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation Message");
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to log out?");
        Optional<ButtonType> option = confirm.showAndWait();

        try {
            if (option.isPresent() && option.get().equals(ButtonType.OK)) {
                logout.getScene().getWindow().hide();

                Parent root = FXMLLoader.load(getClass().getResource("LoginScreen.fxml"));
                Stage stage = new Stage();
                Scene scene = new Scene(root);
                enableDrag(root, stage);
                stage.initStyle(StageStyle.TRANSPARENT);
                stage.setScene(scene);
                stage.show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void close(ActionEvent event) {
        System.exit(0);
    }

    public void minimize() {
        Stage stage = (Stage) main_form.getScene().getWindow();
        stage.setIconified(true);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        displayUsername();
        mediaTypeList();
        setupPlateField();
        setupChart();
        recordsShowData();
        refreshHome();
    }

    private boolean validPlateNum(String PlateNum){
        if (!PlateNum.matches("[A-Z]{3}\\d{3,4}")){
            return false;
        }
        return true;
    }

    private boolean checkDate(String date_incident){
        String dateRegex = "^([0-9]{4})-(0?[1-9]|1[0-2])-(0?[1-9]|[12][0-9]|3[0-1])";
        if (!date_incident.matches(dateRegex) && date_incident.length() != 0){
            alert(AlertType.ERROR, "Date must be yyyy-MM-dd (e.g. 2026-12-01) and time HH:mm (e.g. 14:30).");
            return false;
        }

        try {
            LocalDate date = LocalDate.parse(date_incident);
            if (date.isAfter(LocalDate.now())){
                alert(AlertType.ERROR, "Date cannot be in the future!");
                return false;
            }
        } catch (Exception e) {
           e.printStackTrace();
        }
        return true;
    }

    private boolean checkTime(String time_incident){
        String timeRegex = "(([01]\\d|2[0-3]):[0-5]\\d)";

        if (!time_incident.matches(timeRegex) && time_incident.length() != 0){
            alert(AlertType.ERROR, "Time must be in 24HR format");
            return false;
        }

        try {
            LocalTime time = LocalTime.parse(time_incident);

            if (time.isAfter(LocalTime.now())){
                alert(AlertType.ERROR, "Time cannot be in the future!");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return true;
    }

}

