package model;
import java.util.Scanner;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Files;

public class DrivewayApp{

    String license_plate = "JACLA", date_incident = "None";
    /* Class level Object: Initializes values already and can be accessed already by
       the functions in this class
    */
    private boolean PrematurelyTerminated = false; //Class Level Variable to check for premature termination in the addCar() or editCar() functions
    private String global_descriptor;
    private String global_FileType; //For File Handling 

    private Car car = new Car(); 
    private FileManager file = new FileManager();
    private ImageManager image = new ImageManager();

    public static void main(String[] args){
        DrivewayApp app = new DrivewayApp();

        app.startUi();
    }
    
    public void startUi() {
        
        final Scanner scanner = new Scanner(System.in);
        CarManager manager = new CarManager();
        int choice = 0;

        file.LoadDatabase(manager, image);
        
        System.out.println("Capstone Project # 1: Driveway Blocking Incident Tracker App");
        System.out.println("==================== Main Menu ====================");

        while (true){

            System.out.println("[1] Add Car [2] Display Cars [3] Edit Car [4] Delete Car [5] File I/O [6] Store Images [7] Exit: ");

            if (isEmptyLists(manager)){
                System.out.println("Error: No Data to Use....");
                if (reEnter(scanner) == false){
                    return;
                }
                addCar(scanner, manager, setCount(scanner));
            }
            else{
                System.out.print("Enter your Choice: ");
                choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice){
                    case 1 -> {
                        addCar(scanner, manager, setCount(scanner));
                        break;
                    }
                    case 2 -> {
                        if (manager.getCarList().size() != 0 || manager.getFilteredCarList().size() != 0){
                            displayCar(manager, scanner, false);
                        }
                        else{
                            System.out.println("Error: No Violators to Display....");
                        }
                        break;
                    }
                    case 3 -> {
                        editCar(manager, scanner);
                        break;
                    }
                    case 4 ->{
                        deleteCar(manager, scanner);
                        break;
                    }
                    case 5 ->{
                        FileManagement(scanner, manager, file);
                        break;
                    }
                    case 6 ->{
                        System.out.println("Image Management: Under Development....");
                        break;
                    }
                    default -> {
                        System.out.println("Exiting Program....");
                        return;
                    }
                }
            }

        }
    }

    public void addCar(Scanner scanner, CarManager manager, int count){
        int i = 0;

        if (count == -999){
            System.out.println("Adding Car Prematurely Terminated....");
            return;
        }
        System.out.println("==================== Add Car ====================");
        do {
                carDetails(manager, scanner, -999, false);
                if (PrematurelyTerminated){
                    System.out.println("Adding Car Prematurely Terminated....");
                    if (reEnter(scanner) == false){
                        return;
                    }
                }
                i++;
        }while (i < count); 
    }


    public int displayCar(CarManager manager, Scanner scanner, boolean isImageEditing){
        int choice = 0;
        
        System.out.println("==================== Display Car ====================");

        System.out.print("[1] Display All Cars [2] Display Single Car [3] Filter Cars: ");
        choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1){
            manager.displayPeskyCars(1, 0);
        }
        else if (choice == 2){
            license_plate = carLicensePlate(scanner, manager);
            manager.displayPeskyCars(2, manager.LinearSearchAlgorithm(license_plate));
        }
        else if (!isImageEditing && choice == 3){
            setFilters(scanner, manager);
            manager.displayPeskyCars(manager.getFilteredCarList());
        }
        else{
            System.out.println("Exiting Display Car....");
        }

        return choice;
    }

    public void editCar(CarManager manager, Scanner scanner){
        String choice = "";
        int index = 0;
        System.out.println("==================== Edit Car ====================");
        do {
            System.out.print("[1] Single Edit [2] Multi Edit: ");
            choice = scanner.nextLine(); 
            /* Verify the User Inputted Choice */
        } while (!checkStringInput(choice));

        /* Check if the Choice selected is the string Single or contains the string Single or contains 1
           using enhanced switch statements
         */
        switch (choice){
            case "1", "Single" ->{ 
                license_plate = "";
                do {
                        System.out.println("Enter License Plate: ");
                        license_plate = scanner.nextLine();
                } while (!checkLicensePlate(manager, license_plate));

                index = manager.LinearSearchAlgorithm(license_plate);
                manager.displayPeskyCars(2, index);
                /* Edit Details */
                carDetails(manager, scanner, index, true);
                break;
            }
            case "2", "Multi"->{
                String filter = setFilters(scanner, manager);
                manager.displayPeskyCars(manager.getFilteredCarList());

                /* Display Available Indices */
                List<Integer> filteredIndices = Car.getFilteredIndices(manager.getCarList(), filter, global_descriptor);
                System.out.println(filteredIndices);
                
                while (true){
                    System.out.println("Enter Index from Available Choices [-999 to exit]: ");
                    index = scanner.nextInt();
                    scanner.nextLine(); //Clear the input buffer

                    if (isValidIndex(index, filteredIndices)){
                        carDetails(manager, scanner, index, true);
                    }
                    else{
                        if (index == -999){
                            System.out.println("Exiting Multi Edit....");
                            return;
                        }
                        else if (reEnter(scanner) == false){
                            return;
                        }
                    }
                }
            }
            default -> {
                System.out.println("Leaving Edit Car Function....");
                break;
            }
        }
        
    }

    public void deleteCar(CarManager manager, Scanner scanner){
        String choice = null, license_plate = null;

        System.out.println("==================== Delete Car ====================");
        System.out.print("[1] Delete All [2] Single Delete [3] Multi Delete: ");
        choice = scanner.nextLine();

        switch (choice){
            case "1", "Delete", "All" ->{
                manager.deleteCarLists();
                System.out.println("Successfully cleared out Car Databases....");
                break;
            }
            case "2", "Single" ->{
                do {
                    license_plate = carLicensePlate(scanner, manager);
                    int index = manager.LinearSearchAlgorithm(license_plate);
                    if (index >= 0){
                        System.out.println("Found Entry at Index: " + (index + 1));
                        if (confirmDelete(scanner)){
                            manager.deleteCarListElement(index);
                            System.out.println("Successfuly Deleted Entry at Index: " + (index + 1));
                            return;
                        }
                    }
                    else{
                        System.out.println("Error: Unable to find entry....");
                        if (reEnter(scanner) == false){
                            System.out.println("Exiting Delete Car....");
                            return;
                        }
                    }
                } while (true);
            }
            case "3", "Multi"->{
                String filter = setFilters(scanner, manager);   
                manager.displayPeskyCars(manager.getFilteredCarList());

                while (true){
                    System.out.print("Select Indices to Delete [-999 to Exit]: ");
                    int index = scanner.nextInt() - 1;
                    
                    if (isValidIndex(index, Car.getFilteredIndices(manager.getCarList(), filter, global_descriptor)) && index >= 0){
                        if(confirmDelete(scanner)){
                            manager.deleteCarListElement(index);
                            System.out.println("Successfully Deleted Entry at index: " + (index + 1));
                        }
                        else{
                            System.out.println("Entry at index: " + (index + 1) + " not deleted");
                            return;
                        }
                    }
                    else{
                        System.out.println("Exiting Multi Edit....");
                        return;
                    }
                }
            }
        }
    }

    public void FileManagement(Scanner scanner, CarManager manager, FileManager fileManager){
        String fileName = null;
        System.out.println("==================== File I/O ====================");

        System.out.print("Choose: [1] Save File [2] Load File [3] Zip File/s: ");
        switch (scanner.nextLine()){
            case "1", "Save" ->{
                fileName = SaveFileDetails(scanner, null); /* Null is just a dummy variable to stop errors with incomplete passing of function prameters */
                fileManager.SaveDatabase(manager.getCarList(), fileName, global_FileType);
                break;
            }
            case "2", "Load" ->{
                LoadFileDetails(scanner, manager, fileManager);
                break;
            }
            case "3", "Zip", "ZIP" ->{
                fileName = fileName(scanner);
                fileManager.ZIPFolder(fileName);
                break;
            }
            default->{
                System.out.println("Exiting File I/O: ");
                break;
            }
        }
    }

    /* public void ImageManagement(Scanner scanner, CarManager manager, FileManager fileManager, ImageManager imageManager){
        String choice = null;
        boolean isRunning = true;
        int i = 0;

        System.out.println("==================== Image Management ====================");
        while (isRunning && i < manager.getCarList().size()){
            System.out.print("[1] Add Image [2] Edit Image [3] Delete Image: ");
            choice = scanner.nextLine();

            switch (choice){
                case "1", "Add" ->{
                    imageManager.addImage(manager.getCarListElement(i));
                    break;
                }
                case "2", "Edit" ->{
                    System.out.println("Edit Image: Under Development");
                    break;
                }
                case "3", "Delete" ->{
                    System.out.println("Delete Image: Under Development");
                    break;
                }
                default ->{
                    System.out.println("Exiting Image Management....");
                    isRunning = false;
                }
            }
            i++;
        }
    } */

    /* Helper Methods */
    private void carDetails(CarManager manager, Scanner scanner, int index, boolean isEditing){ /* "Super" helper function for adding entries or editing entries */
        String color = null, manufacturer = null, license_plate = null;
        String date_incident = null, time_incident = null;

        color = carColor(scanner); /* Non Unique Searching Criteria */
        if (color == null){ /* Terminate the function immediately: This is NOT a good practice but idk how to fix this yet lol */
            PrematurelyTerminated = true;
            return;
        }

        manufacturer = carManufacturer(scanner); /* Non Unique Searching Criteria */
        if (manufacturer == null){
            PrematurelyTerminated = true;
            return;
        }
        
        license_plate = carLicensePlate(scanner, manager); /* Unique Searching Criteria */
        if (license_plate == null){
            PrematurelyTerminated = true;
            return;
        }

        date_incident = DateofIncident(scanner); /* Non Unique Searching Criteria */
        if (date_incident == null){
            PrematurelyTerminated = true;
            return;
        }

        time_incident = TimeofIncident(scanner); /* Non Unique Search Criteria */
        if (time_incident == null){
            PrematurelyTerminated = true;
            return;
        }

        if (!isEditing && !manager.isDuplicateElement(license_plate)){
            System.out.println("Bitch!");
            manager.addCar(new Car(color, manufacturer, license_plate, date_incident, time_incident));
        }
        else if (isEditing){ /* Ensuring to actually use state variable: isEditing if the mode is actually in Editing mode */
            manager.setCarElementColor(index, color);
            manager.setCarElementManufacturer(index, manufacturer);
            manager.setCarElementLicensePlate(index, license_plate);
            manager.setCarElementDateIncident(index, date_incident);
            manager.setCarElementTimeIncident(index, time_incident);

            System.out.println("Successfully edited Entry # " + (index + 1));
        }
    }

    private String carColor(Scanner scanner){
        String color = "";
        boolean isRunning = true;
        do {
                System.out.print("Enter Color: ");
                color = scanner.nextLine();

                if (color.length() == 0){
                    checkStringInput(color);
                    if (reEnter(scanner) == false){
                        return null;
                    }
                }
                else if (checkStringInput(color) == true){
                    isRunning = false;
                }
                else{
                    System.out.println("Error: Invalid Color");
                }
        } while (isRunning);

        return color;
    }

    private String carManufacturer(Scanner scanner){
        String manufacturer = "";
        boolean isRunning = true;
        do {
                System.out.print("Enter Manufacturer: ");
                manufacturer = scanner.nextLine();

                if (manufacturer.length() == 0){
                    checkStringInput(manufacturer);
                    if (reEnter(scanner) == false){
                        return null;
                    }
                }
                else if (checkStringInput(manufacturer) == true){
                    isRunning = false;
                }
                else{
                    System.out.println("Error: Invalid Manufacturer");
                }
        } while (isRunning);

        return manufacturer;
    }
    
    private String carLicensePlate(Scanner scanner, CarManager manager){
        String License_Plate = "";
        boolean isRunning = true;
        do {
                System.out.print("Enter License Plate: ");
                License_Plate = scanner.nextLine();

                if (License_Plate.length() == 0){
                    checkLicensePlate(License_Plate, manager);
                    if (reEnter(scanner) == false){
                        return null;
                    }
                }
                else if (checkLicensePlate(manager, License_Plate)){
                    isRunning = false;
                }
                else{
                    System.out.println("Error: Invalid License Plate....");
                }

        } while (isRunning);

        return License_Plate;
    }

    private String DateofIncident(Scanner scanner){
        String date_incident = "";
        boolean isRunning = true;
        do {
                System.out.print("Enter Date [mm/dd/yyyy]: ");
                date_incident = scanner.nextLine();

                if (date_incident.length() == 0){
                    checkDateStructure(date_incident);
                    if (reEnter(scanner) == false){
                        return null;
                    }
                }
                else if (checkDateStructure(date_incident)){
                    isRunning = false;
                }
                else{
                    System.out.println("Error: Invalid Date....");
                }

        } while (isRunning);
        return date_incident;
    }

    private String TimeofIncident(Scanner scanner){
        String time_incident = "";
        boolean isRunning = true;

        do {
                System.out.print("Enter Time [12hr Format]: ");
                time_incident = scanner.nextLine();

                if (time_incident.length() == 0){
                    checkTimeofIncident(time_incident);
                    if(reEnter(scanner) == false){
                        return null;
                    }
                    else{
                        time_incident = logTimeIncident();
                    }
                }
                else{
                    isRunning = false;
                }
                
        } while (isRunning);

        return time_incident;
    }

    private boolean reEnter(Scanner scanner){
        String decision = null;

        System.out.print("Continue [Yes] [No]: ");
        decision = scanner.nextLine();

        if (decision.equalsIgnoreCase("Yes")){
            return true;
        }
        return false;
    }

    private int setCount(Scanner scanner){
        int count = -999;
        while (count <= 0){
            System.out.print("Enter Number of Entries [-999 to exit]: ");
            count = scanner.nextInt();

            if (count <= 0 && count != -999){
                System.out.println("Error: Invalid Number of Entries");
            }

            if (count == -999){
                break;
            }
        }
        scanner.nextLine(); //Remove the newline buffer
        return count;
    }

    private boolean confirmDelete(Scanner scanner){
        System.out.println("Confirm Delete [Yes] [No]: ");
        if (scanner.nextLine().equalsIgnoreCase("Yes") || scanner.nextLine().contains("Y")){
            return true;
        }
        return false;
    }

    /* Common Ground for filtered displaying and batch editing  */
    private String setFilters(Scanner scanner, CarManager manager){
        String filter = "", user_descriptor = null;
        ValidStringIDs IDs = null;
        List <Object> filteredDescriptors = new ArrayList<>();

        do {
                System.out.println("Filter Options:");
                System.out.println("[1] Color [2] Manufacturer [3] Date [4] Time: ");
                System.out.print("Enter Filter: ");
                filter = scanner.nextLine();
        } while (!ValidParameter(filter, IDs));

            /* Shows the Available Parameters to Select From as Descriptor */
            filteredDescriptors = Car.getProperty(manager.getCarList(), filter);
            manager.displayFilteredDescriptors(filteredDescriptors, filter);
            do {
                System.out.print("Enter Descriptor: ");
                user_descriptor = scanner.nextLine();
                global_descriptor = user_descriptor;
                /* Validate the Descriptor based on its format and availability in the list */
            } while (!ValidDescriptor(user_descriptor, filteredDescriptors));

        manager.filterCarList(filter, car, user_descriptor);
        return filter;
    }

    private String SaveFileDetails(Scanner scanner, ValidFileTypes fileTypes){
        String fileName = null, fileType = null;
        boolean isValid = false;

        while(true){
            fileName = fileName(scanner);

            System.out.print("Enter File Type [txt, csv, zip]: ");
            fileType = scanner.nextLine();

            isValid = checkStringInput(fileName) && ValidFileTypes.validFileType(fileType);

            if (isValid){
                global_FileType = fileType;
                return fileName; /* Valid File Name:  */
            }
            else{
                System.out.println("Invalid File Name...." + (ValidFileTypes.validFileType(fileType) ? " but File Type is Valid" : " and File Type is Invalid"));
                if (reEnter(scanner) == false){
                    System.out.println("Exiting File Details....");
                    return null;
                }
            }
        }
    }

    private void LoadFileDetails(Scanner scanner, CarManager manager, FileManager fileManager){
        fileManager.setDirectory(DirectoryDetails(scanner));
        fileManager.LoadDatabase(manager, image);
    }

    private String fileName(Scanner scanner){
        String fileName = null;
        boolean isValid = false;
        do {
                System.out.print("Enter File Name: ");
                fileName = scanner.nextLine();
                
                isValid = (checkStringInput(fileName)) ? true : false;
        } while (!isValid);

        return fileName;
    }

    private String DirectoryDetails(Scanner scanner){
        do {
                System.out.println("Enter Directory [Absolute or Relative]: ");
        } while (!isValidDirectory(scanner.nextLine()));

        return scanner.nextLine();
    }
    
    /* Checking Methods */
    private boolean checkStringInput(String Input){ 
        if (!Input.matches("[^!#@]*")){
            System.out.println("Error: Invalid Descriptor! No special characters are allowed!");
            return false;
        }

        if (Input.length() == 0){
            System.out.println("Error: Invalid Descriptor! Blank Descriptors are not allowed!");
            return false;
        }
        return true; /* Input follows prescribed format */
    }
    
    private boolean checkLicensePlate(String license_plate, CarManager manager){
        /* Prescribed license plate length for Standard Private Cars in the Philippines
            1. 7 Characters (3 Uppercase Letters + Dash + 3 Digits with no space)
        */
        if (license_plate.length() < 7){ 
            System.out.println("Error: License Plate is too short!");
            return false;
        }

        /* Regex Checking to see if the License Plate follows standard protocol for
           standard Private Cars in the Philippines
        */
        if (!license_plate.matches("[A-Z]{3}-\\d{3}")){
            System.out.println("Error: Invalid License Plate Form!");
            return false;
        }

        /* Check if the License Plate exists in the Existing Car List: Applicable for only addCar() feature */
        for (int k = 0; k < manager.getCarList().size(); k++){
            if (license_plate.equals(manager.getCarListElement(k).getLicensePlate())){
            System.out.println("Error: License Plate already exists in Database!");
            return false;
            }
        }
        return true;
    }

    /* Overloaded Method for checkLicensePlate: Polymorphism. For displayCar() -> Single Car Display and editCar() -> Single Edit and Multi Edit features */
    private boolean checkLicensePlate(CarManager manager, String Key_License_Plate){
        if (Key_License_Plate.length() < 7){ 
            System.out.println("Error: License Plate is too short!");
            return false;
        }

        /* Regex Checking to see if the License Plate follows standard protocol for
           standard Private Cars in the Philippines
        */
        if (!Key_License_Plate.matches("[A-Z]{3}-\\d{3}")){
            System.out.println("Error: Invalid License Plate Form!");
            return false;
        }

        return true;
    }

    private boolean checkDateStructure(String date_incident){ /* Format follows Windows Date Display */
        String dateRegex = "^(0?[1-9]|1[0-2])/(0?[1-9]|[12][0-9]|3[0-1])/([0-9]{4})";
        if (!date_incident.matches(dateRegex)){
            System.out.println("Error: Invalid Date Structure!");
        }
        return date_incident.matches(dateRegex);
    }

    private boolean checkTimeofIncident(String time_incident){

        String timeregex = "^(1[0-2]|0?[1-9]):[0-5][0-9]\\s?(AM|PM|am|pm)$";
        
        return time_incident.matches(timeregex);
    }
    
    private String logTimeIncident(){

        LocalTime now = LocalTime.now();

        DateTimeFormatter time_format = DateTimeFormatter.ofPattern("hh:mm a");

        String formattedTime = now.format(time_format);

        return formattedTime;
    }

    private boolean ValidParameter(String parameter, ValidStringIDs IDs){
        
        if (!checkStringInput(parameter)){
            return false;
        }

        if (!ValidStringIDs.isValid(parameter)){
            return false;
        }
        
        return true;
    }

    /* Checks if the selected descriptor is part of the acquired descriptors in Filtered_ListDescriptors relating to Color, Manufacturer, etc. 
       Basically, a linear search algorithm just for validation of a user input descriptor based on a List of Descriptors based on a Filter
    */
    private boolean ValidDescriptor(String user_descriptor, List<Object> Filtered_ListDescriptors){
        for (int i = 0; i < Filtered_ListDescriptors.size(); i++){
            /* Check if a user descriptor matches any of the available descriptors available */
            if (user_descriptor.equalsIgnoreCase(String.valueOf(Filtered_ListDescriptors.get(i)))){
                return true;
            }
        }
        System.out.println("Error: Invalid Descriptor....");
        return false;
    }

    /* Linear Search Algorithm for checking if the user inputted index is part of the acquired Filtered Indices from Car.getFilteredIndices() */
    private boolean isValidIndex(int index, List<Integer> FilteredIndices){
        if (index < 0){ /* Prematurely Exit Function as index < 0 signifies quit */
            return true;
        }

        for (int i = 0; i < FilteredIndices.size(); i++){
            if (index == FilteredIndices.get(i) && index >= 0){
                return true;
            }
        }
        System.out.println("Error: Invalid Index");
        return false;
    }

    private boolean isEmptyLists(CarManager manager){
        if (manager.getCarList().size() == 0){
            return true;
        }
        return false;
    }

    private boolean isValidDirectory(String directory){
        File working_directory = new File(directory);
        Path p = (working_directory.isAbsolute()) ? Path.of(directory) : Path.of(working_directory.getAbsolutePath());
        
        if (Files.exists(p)){
            System.out.println("Extracting Files from Directory: " + working_directory.getAbsolutePath());
            return true;
        }
        else{
            if (!Files.exists(p)){
                System.out.println("Error: Directory doesn't exist....");
            }
            else{
                System.out.println("Error: Directory is NOT a valid directory....");
            }
        }
        return false;
    }
}
