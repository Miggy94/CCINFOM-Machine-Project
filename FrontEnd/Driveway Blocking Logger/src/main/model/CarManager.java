package model;
import java.util.ArrayList;
import java.util.List;

public class CarManager{
    private static ArrayList<Car> car_list = new ArrayList<>();
    private static List<Car> filtered_car_list = new ArrayList<>();

    public void addCar(Car peskyCar){
        car_list.add(peskyCar);
        System.out.println("Successfully added Car with License Plate " + peskyCar.getLicensePlate());
    }

    public void displayPeskyCars(int choice, int index){
        int i;

        System.out.println("========== Driver Incidents Log =========");
        if (choice == 1){ /* Display All Cars */
            for (i = 0; i < car_list.size(); i++){
                car_list.get(i).printDetails(i);
            }
        }
        else{ /* Display a Single Car: Related to single edit feature */
            if (index < 0){
                System.out.println("Error: Unable to Find Car....");
                return;
            }
            car_list.get(index).printDetails(index);
        }
    }
    /*Overloaded Method: Polymorphism */
    public void displayPeskyCars(List<Car> Filtered_Cars){
        for (int i = 0; i < Filtered_Cars.size(); i++){
            Filtered_Cars.get(i).printDetails(i);
        }
    }

    public void displayFilteredDescriptors(List<Object> Filtered_Descriptors, String filter){
        System.out.println("=====================================");
        System.out.println("Filtered By: " + filter);
        System.out.println("Available " + filter + "/s"); /* Available Color/s, Manufacturer/s, Date/s, Time/s */
        for (int i = 0; i < Filtered_Descriptors.size(); i++){
            System.out.printf("[%d]: %s\n", i+1, Filtered_Descriptors.get(i));
        }
    }

    public void filterCarList(String Filter, Car car, String descriptor){
        List<Car> FilteredList = new ArrayList<>();
        
        /* Gets the Descriptors based on the Type of Filter: Color, Model, Date, Time */
        FilteredList = Car.CreateFilteredList(car_list, Filter, descriptor);

        for (int i = 0; i < FilteredList.size(); i++){
            if (!isDuplicateElement(FilteredList.get(i).getLicensePlate())){
                filtered_car_list.add(FilteredList.get(i));
            }
        }
    }

    public void deleteCarLists(){ /* Removes the Databases for the Cars and Filtered Cars */
        car_list.clear(); /* Delete Database for all Car entries*/
        filtered_car_list.clear(); /* Delete Database for all filtered Car entries */
    }

    public void deleteCarListElement(int index){
        car_list.remove(index);
    }

    /* Getters */
    public ArrayList<Car> getCarList(){
        return car_list;
    }

    public List<Car> getFilteredCarList(){
        return filtered_car_list;
    }

    public Car getCarListElement(int index){
        return car_list.get(index);
    }

    /* Setters */
    public void setCarElementColor(int index, String color){
        car_list.get(index).setColor(color);
    }

    public void setCarElementManufacturer(int index, String manufacturer){
        car_list.get(index).setManufacturer(manufacturer);
    }

    public void setCarElementLicensePlate(int index, String license_plate){
        car_list.get(index).setLicensePlate(license_plate);
    }

    public void setCarElementDateIncident(int index, String date_incident){
        car_list.get(index).setDateIncident(date_incident);
    }

    public void setCarElementTimeIncident(int index, String time_incident){
        car_list.get(index).setTimeIncident(time_incident);
    }

    protected void displayCarListElement(int index){

        System.out.println("Car with License Plate Found at Position: " + index);
        System.out.println("========== Details ==========");
        car_list.get(index).printDetails(index);
    }

    
    /* Helper Methods */
    public boolean isDuplicateElement(String License_Plate){ /* Check if an Element already exist in the Filtered Car List  */
        for (int j = 0; j < car_list.size(); j++){
            if (License_Plate.equals(car_list.get(j).getLicensePlate())){
                System.out.println("Error: Car with License Plate " + License_Plate + " already exists in Database...."); /* User needs to know that the Car already exists in the Database */
                return true;
            }
            
            if (filtered_car_list.size() != 0){
                if (License_Plate.equals(filtered_car_list.get(j).getLicensePlate())){ /* User doesn't need to know about filtered Car duplicates because
                filtered Car is just for Filtered Display. */
                    return true;
                }
            }
        }
        return false;
    }

    public int LinearSearchAlgorithm(String Key){ /* Search for an Element in the Car List for the Single Edit feature: Key = License Plate */
        for (int i = 0; i < car_list.size(); i++){
            if (Key.equals(car_list.get(i).getLicensePlate())){
                return i;
            }
        }
        return -999;
    }
}
