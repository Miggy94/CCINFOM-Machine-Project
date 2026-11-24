package model;
public enum ValidFileTypes {    
    TXT,
    CSV,
    ZIP;

    public static boolean validFileType(String FileType){
        try{
            ValidFileTypes.valueOf(FileType.toUpperCase());
            return true;
        }
        catch (Exception e){
            System.out.println("Error: Invalid File Type....");
            return false;
        }
    }
}
