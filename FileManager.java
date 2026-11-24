package model;
import java.io.*; //Import everything related to Input / Output (For exception handling)
import java.nio.file.*; //Import everything related to File Saving and Loading (Saving and Loading files)
import java.util.zip.*; //Import everything related to zipping files (ZIP feature)
import java.util.List;
import java.util.stream.Stream; //For checking the number of files in a given folder in a directory

public class FileManager {

    protected String Directory = "C:\\Users\\miggy\\Documents\\Personal Projects\\Portfolio Projects\\Driveway Blocking Logger\\saves"; /* The Location of the Folder from File Explorer */
    protected Path folder = Paths.get(Directory); /* Convert the Directory string into a Path object to be used as the location for File Input or Output */

    public void SaveDatabase(List<Car> Car_List, String fileName, String fileType){

        /* Update the file name to fit the desired file type */
        if (fileType.equalsIgnoreCase("txt")){
            fileName = setFileNameTXT(fileName);
        }
        else if (fileType.equalsIgnoreCase("csv")){
            fileName = setFileNameCSV(fileName);
        }
        else{
            System.out.println("Exiting File Manager....");
            return;
        }

        /* Actual File Handling */
        Path filePath = folder.resolve(fileName); /* Set the specified location of the actual file to be created with the corresponding name: fileName */

        /* Create Directories if it doesn't exist */
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {

            System.out.println("Error: Unable to create Directories");
            e.printStackTrace();
        }

        /* Write the Data to the file */
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)){ /* Creates the File at the specified location: filePath */
            for (int i = 0; i < Car_List.size(); i++){
                writer.write(Car_List.get(i).convertToString(String.valueOf(i + 1)));
            }
        }
        catch (IOException e){
            System.out.println("Error: Unable to save file: " + fileName);
        }
    }

    public void ZIPFolder(String folderName){
        String folderPath = Directory + '/' + setFolderNameZIP(folderName);
        
        if (isEmptyDirectory()){
            System.out.println("Error: Current Directory is Empty, unable to ZIP....");
            System.out.println("Exiting saveZIP....");
            return;
        }

        File[] folderFiles = getFilesFromDirectory(); 

        try (ZipOutputStream ZIPFile = new ZipOutputStream(new FileOutputStream(folderPath))){ /* Creates the ZIP File and shows it in the directory at the end of the try segment if there's no exception midway */
            for (int i = 0; i < folderFiles.length; i++){
                if (folderFiles[i].isFile() && !isZIPFile(folderFiles[i].toPath())){ /* Check if an element of the array is a file or not */
                    ZIPFile(folderFiles[i].toPath(), ZIPFile);
                }
            }
        }
        catch (IOException e){
            System.out.println("Unable to ZIP Folder:" + folderName);
            e.printStackTrace();
        }
    }

    public void LoadDatabase(CarManager manager, ImageManager images){
        File[] Database = getFilesFromDirectory();
        int count = 0;
        while (count < Database.length){
            /* Load Information in .txt or .csv files into the Arraylist of Car objects (Database in CarManager class)*/
            try (BufferedReader reader = new BufferedReader(new FileReader(Database[count].getAbsolutePath()))){ /* Make sure to pass the full directory (Absolute Directory) as our files are NOT in the relative path set by JVM */
                String line;
                while ((line = reader.readLine()) != null){
                    if (isZIPFile(Database[count].toPath())){
                        continue; //Skip the current iteration (Skip the ZIP file)
                    }   
                    String[] parts = line.split("\\|", -1); /* As we are splitting based on '|'. This is a special character meaning we need \\before '|' so its treated as a delimiter, NOT split on every single character 
                    NOTE: This will not show on screen if printed because it's a delimiter */
                    if (parts.length > 3){ /* Prevent Stray Stuff */
                        if (!manager.isDuplicateElement(parts[4].trim())){
                            manager.addCar(new Car(parts[2].trim(), parts[3].trim(), parts[4].trim(), parts[5].trim(), parts[6].trim()));
                        }
                    }
                }
            }
            catch (IOException e){
                System.out.println("Unable to Open File: " + Database[1].getName());
                e.printStackTrace();
            }
            
            /* Load Images from image files into the Arraylist of Car Objects */
            count++;
        }

    }


    /* Getters and Setters */
    public String getDirectory(){
        return Directory;
    }

    public void setDirectory(String Directory){
        this.Directory = Directory;
    }

    public File[] getFilesFromDirectory(){  /* Extracts the files out of the folder and returns an array containing each extracted file */
        return folder.toFile().listFiles();
    }

    /* Helper Methods */
    private String setFileNameTXT(String fileName){
        return fileName + ".txt"; /* Appends (Adds) .txt at the end of the fileName to save it as .txt file */
    }

    private String setFileNameCSV(String fileName){
        return fileName + ".csv";
    }

    private String setFolderNameZIP(String folderName){
        return folderName + ".zip";
    }

    private boolean isEmptyDirectory(){
        try (Stream<Path> Directory_Elements = Files.list(folder)){
            long count = Directory_Elements.filter(Files::isRegularFile).count();
            if (count != 0){
                return false;
            }
        }
        catch (IOException e){
            System.out.println("Error: Unable to scan the current folder");
            e.printStackTrace();
        }
        return true;
    }

    private static boolean isZIPFile(Path file){ /* Checks if a ZIP File is present in the current directory. This WON'T work if the ZIP file is corrupted */
        try (ZipFile zip = new ZipFile(file.toFile())){
            if (zip != null){
                return true;
            }
        }
        catch (IOException e){}
        return false;
    }

    private static void ZIPFile(Path file, ZipOutputStream ZOS){
        try {
            ZipEntry entry = new ZipEntry(file.getFileName().toString());
            ZOS.putNextEntry(entry);
            Files.copy(file, ZOS);
            ZOS.closeEntry();

        } catch (IOException e) {
            System.out.println("Error: Unable to ZIP File: " + file.getFileName().toString());
        }
    } 
}
