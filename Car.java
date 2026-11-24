package model;
import java.util.Map;
import java.util.HashMap;
import java.util.function.Function;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.awt.image.BufferedImage;
import java.awt.*;
import javax.swing.*;


public class Car {
    
    private String color;
    private String manufacturer;
    private String license_plate;
    private String date_incident;
    private String time_incident;
    private List<BufferedImage> images = new ArrayList<>();

    /* Map to Group Getters */
    private static final Map<String, Function<Car, Object>> PROPERTY_MAP = new HashMap<>();

    /* Place and Map the getters using a key identifier as the input parameter: String */
    static {
        PROPERTY_MAP.put("color", Car::getColor);
        PROPERTY_MAP.put("manufacturer", Car::getManufacturer);
        PROPERTY_MAP.put("date", Car::getDateIncident);
        PROPERTY_MAP.put("time", Car::getTimeIncident);
    }

    /* Map to Group Setters */
    private static final Map<String, BiConsumer<Car, String>> SETTER_MAP = new HashMap<>();

    /* Place and Map the setters using a key identifier as the input parameter: String */
    static{
        SETTER_MAP.put("color", Car::setColor);
        SETTER_MAP.put("manufacturer", Car::setManufacturer);
        SETTER_MAP.put("license", Car::setLicensePlate);
        SETTER_MAP.put("date", Car::setDateIncident);
        SETTER_MAP.put("time", Car::setTimeIncident);
    }

    /* Overloaded Constructors */
    public Car() {};
    public Car(String color, String manufacturer, String license_plate, String date_incident, String time_incident){
        this.color = color;
        this.manufacturer = manufacturer;
        this.license_plate = license_plate;
        this.date_incident = date_incident;
        this.time_incident = time_incident;
    }
    
    /* Getters and Setters  */
    public String getColor(){
        return color;
    }

    public void setColor(String color){
        this.color = color;
    }

    public String getManufacturer(){
        return manufacturer;
    }

    public void setManufacturer(String manufacturer){
        this.manufacturer = manufacturer;
    }

    public String getLicensePlate(){
        return license_plate;
    }

    public void setLicensePlate(String license_plate){
        this.license_plate = license_plate;
    }
    
    public String getDateIncident(){
        return date_incident;
    }

    public void setDateIncident(String date_incident){
        this.date_incident = date_incident;
    }

    public String getTimeIncident(){
        return time_incident;
    }
    
    public void setTimeIncident(String time_incident){
        this.time_incident = time_incident;
    }

    public void addImage(BufferedImage image){
        images.add(image);
    }

    public List<BufferedImage> getImages(){
        return images;
    }

    public BufferedImage getSingleImage(int index){
        return images.get(index);
    }

    public void setImageElement(int index, BufferedImage image){
        images.set(index, image);
    }

    public void printDetails(int count){

        count++;
        System.out.println("Car Number: " + count);
        System.out.println("Color: " + color);
        System.out.println("Manufacturer: " + manufacturer);
        System.out.println("License Plate: " + license_plate);
        System.out.println("Date of Incident: " + date_incident);
        System.out.println("Time of Incident: " + time_incident);
        if (images.size() > 0){
            displayImages(this, 500, 500);
        }
        System.out.println("============================================================");
    }

    /* Helper Methods */
    public String convertToString(String count){ /* For File I/O Purposes */
        return String.format("|Car: %-15s|%-15s|%-15s|%-15s|%-15s|%-15s|\n", count, color, manufacturer, license_plate, date_incident, time_incident);
    }

    /* Dynamic way of getting Filtered Car List immediately using Streams */
    public static List<Car> CreateFilteredList(List<Car> Car_List, String Filter_Parameter, String Descriptor){
        Function<Car, Object> appropriate_getter = PROPERTY_MAP.get(Filter_Parameter.toLowerCase());

        return Car_List.stream().filter(item -> Objects.equals(String.valueOf(appropriate_getter.apply(item)), Descriptor)).collect(Collectors.toList());
        /* Returns a Filtered List where each element consists of the Car's Color, Manufacturer, License Plate, Date of Incident, Time of Incident */
    }

    public static List <Integer> getFilteredIndices(List<Car> Car_List, String Filter_Parameter, String Descriptor){
        Function<Car, Object> appropriate_getter = PROPERTY_MAP.get(Filter_Parameter.toLowerCase());

        return IntStream.range(0, Car_List.size()).filter(i -> Objects.equals(String.valueOf(appropriate_getter.apply(Car_List.get(i))), Descriptor)).boxed().collect(Collectors.toList());
        /* Returns a List of Indices from the Original Car List that will be added into the filteredCarList in CreateFilteredList() */
    }

    /* Dynamic way of getting a List of Extracted Descriptors based on the initial parameter using the appropriate getter */
    public static List<Object> getProperty(List<Car> Car_List, String Filter_Parameter){
        Function<Car, Object> appropriate_getter = PROPERTY_MAP.get(Filter_Parameter.toLowerCase());

        if (appropriate_getter == null){
            throw new IllegalArgumentException("Invalid Filter Parameter " + Filter_Parameter);
        }
        
        return Car_List.stream().filter(Objects::nonNull).map(PROPERTY_MAP.get(Filter_Parameter.toLowerCase())).distinct().collect(Collectors.toList());
        /* Returns a List <Object> that contains only the descriptors based on the input Parameter: Color, Manufacturer, Date of Incident, Time of Incident */
    }

    public static void applyFilter(Car car, String filter, String descriptor){
        BiConsumer<Car, String> setter = SETTER_MAP.get(filter.toLowerCase()); /* Chooses the appropriate setter based on the filter */

        if (setter != null){
            setter.accept(car, descriptor);
        }
        else{
            System.out.println("Error: Invalid Filter");
        }
    }

    public void displayImages(Car peskyCar, int length, int height){
        JFrame frame = new JFrame(peskyCar.getLicensePlate());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(0, 3, 10, 10));
        for (int i = 0; i < images.size(); i++){
            Image scaled = images.get(i).getScaledInstance(length, height, Image.SCALE_SMOOTH);
            panel.add(new JLabel(new ImageIcon(scaled)));
        }

        frame.add(new JScrollPane(panel));
        frame.setSize(600, 500);
        frame.setVisible(true);
    }
}
