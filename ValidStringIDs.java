package model;
public enum ValidStringIDs {
    COLOR, 
    MANUFACTURER,
    DATE,
    TIME;

    public static boolean isValid(String Parameter){
        try {
            ValidStringIDs.valueOf(Parameter.toUpperCase());
            return true;
        } catch (Exception e) {
            System.out.println("Error: Invalid Parameter");
            return false;
        }
    }
}
