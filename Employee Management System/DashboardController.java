import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class DashboardController implements Initializable{

    @FXML
    private AnchorPane main_form;

    @FXML
    private Button addEmployee_addBtn;

    @FXML
    private Button addEmployee_btn;

    @FXML
    private Button addEmployee_clearBtn;

    @FXML
    private TableColumn<employeeData, String> addEmployee_col_date;

    @FXML
    private TableColumn<employeeData, String> addEmployee_col_employeeID;

    @FXML
    private TableColumn<employeeData, String> addEmployee_col_firstName;

    @FXML
    private TableColumn<employeeData, String> addEmployee_col_gender;

    @FXML
    private TableColumn<employeeData, String> addEmployee_col_lastName;

    @FXML
    private TableColumn<employeeData, String> addEmployee_col_phone;

    @FXML
    private TableColumn<employeeData, String> addEmployee_col_position;

    @FXML
    private Button addEmployee_deleteBtn;

    @FXML
    private TextField addEmployee_employeeID;

    @FXML
    private TextField addEmployee_firstName;

    @FXML
    private AnchorPane addEmployee_form;

    @FXML
    private ComboBox<?> addEmployee_gender;

    @FXML
    private ImageView addEmployee_image;

    @FXML
    private Button addEmployee_importBtn;

    @FXML
    private TextField addEmployee_lastName;

    @FXML
    private TextField addEmployee_phone;

    @FXML
    private ComboBox<?> addEmployee_position;

    @FXML
    private TextField addEmployee_search;

    @FXML
    private TableView<employeeData> addEmployee_tableView;

    @FXML
    private Button addEmployee_updateBtn;

    @FXML
    private Button home_btn;

    @FXML
    private BarChart<?, ?> home_chart;

    @FXML
    private AnchorPane home_form;

    @FXML
    private Label home_totalEmployees;

    @FXML
    private Label home_totalInactiveEm;

    @FXML
    private Label home_totalPresents;

    @FXML
    private Button logout;

    @FXML
    private Button minimize;

    @FXML
    private Label salary_Position;

    @FXML
    private Button salary_btn;

    @FXML
    private Button salary_clearBtn;

    @FXML
    private TableColumn<?, ?> salary_col_employeeID;

    @FXML
    private TableColumn<?, ?> salary_col_firstName;

    @FXML
    private TableColumn<?, ?> salary_col_lastName;

    @FXML
    private TableColumn<?, ?> salary_col_position;

    @FXML
    private TableColumn<?, ?> salary_col_salary;

    @FXML
    private TextField salary_employeeID;

    @FXML
    private Label salary_firstName;

    @FXML
    private AnchorPane salary_form;

    @FXML
    private Label salary_lastName;

    @FXML
    private TextField salary_salary;

    @FXML
    private TableView<?> salary_tableView;

    @FXML
    private Button salary_updateBtn;

    @FXML
    private Button close_btn;


    @FXML
    private Label username;
    
    private double x = 0;
    private double y = 0;

     //Database Tools
    private Connection connect;
    private Statement statement;
    private PreparedStatement prepare;
    private ResultSet result;

    private Image image;

    //Add Employee Button functions
    public ObservableList<employeeData> addEmployeeListData(){ //Get everything from the table and add it to an observable ArrayList
        
        ObservableList<employeeData> listData = FXCollections.observableArrayList();
        String sql = "SELECT * FROM employee";

        connect = Database.connectDB();

        try {
            prepare = connect.prepareStatement(sql); //Converts SQL string into SQL query
            result = prepare.executeQuery(); //Sends the SQL query and retrives the data based on SQL query

            employeeData employeeD;

            //Loop row by row, until the end (result.next() turns false if no data is present based on SQL query or end of table is reached)
            while (result.next()){
                employeeD = new employeeData(result.getInt("employee_id")
                        , result.getString("firstName")
                        , result.getString("lastName")
                        , result.getString("gender")
                        , result.getString("phoneNum")
                        , result.getString("position")
                        , result.getString("image")
                        , result.getDate("date"));
                        
                        listData.add(employeeD);
            }
        } catch (Exception e) {
           e.printStackTrace();
        }

        return listData;
    }

    private ObservableList<employeeData> addEmployeeList;
    private String[] positionList = {"Marketing Coordinator", "Web Developer (Back End)", "Web Designer (Front End)", "App Developer"};

    public void addEmployeePositionList(){
        List<String> listP = new ArrayList<>();

        for (int i = 0; i < positionList.length; i++){
            listP.add(positionList[i]);
        }

        ObservableList listData = FXCollections.observableArrayList(listP);
        addEmployee_position.setItems(listData);
    }

    private String[] genderList = {"Male", "Female", "Other"};
    public void addEmployeeGenderList(){
        List<String> listG = new ArrayList<>();

        for (int i = 0; i < genderList.length; i++){
            listG.add(genderList[i]);
        }

        ObservableList listData = FXCollections.observableArrayList(listG);
        addEmployee_gender.setItems(listData);
    }

    //Show the acquired data in the table
    public void addEmployeeShowData(){
        addEmployeeList = addEmployeeListData();
        
        //Choose the appropriate getter to get the data from withn the Observable List: addEmployeeList
        addEmployee_col_employeeID.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        addEmployee_col_firstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        addEmployee_col_lastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        addEmployee_col_gender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        addEmployee_col_phone.setCellValueFactory(new PropertyValueFactory<>("phoneNum"));
        addEmployee_col_position.setCellValueFactory(new PropertyValueFactory<>("position"));
        addEmployee_col_date.setCellValueFactory(new PropertyValueFactory<>("date"));

        addEmployee_tableView.setItems(addEmployeeList);
    }

    //Allows the admin to select a record in the displayed table
    public void addEmployeeSelect(){
        employeeData employeeD = addEmployee_tableView.getSelectionModel().getSelectedItem(); //Select the record
        int num = addEmployee_tableView.getSelectionModel().getSelectedIndex(); //Get the index of the selected record
        
        if ((num - 1) < -1) {return; }

        //Set the individual data points of the record
        addEmployee_employeeID.setText(String.valueOf(employeeD.getEmployeeId()));
        addEmployee_firstName.setText(employeeD.getFirstName());
        addEmployee_lastName.setText(employeeD.getLastName());
        addEmployee_phone.setText(employeeD.getPhoneNum());

        String uri = "file:" + employeeD.getImage();
        image = new Image(uri, 101, 127, false, true);
        addEmployee_image.setImage(image);
    }

    public void addEmployeeInsertImage(){
        FileChooser open = new FileChooser(); //Allows user to choose the file
        File file = open.showOpenDialog(main_form.getScene().getWindow());

        if (file != null){
            getData.path = file.getAbsolutePath();

            image = new Image(file.toURI().toString(), 101, 127, false, true);
            addEmployee_image.setImage(image);
        }
    }

    public void addEmployeeAdd(){

        Date date = new Date();
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());

        String sql = "INSERT INTO employee " + 
                     " (employee_id,firstName,lastName,gender,phoneNum,position,image,date) "
                     + " VALUES (?,?,?,?,?,?,?,?) ";
        
        //Connect to the database
        connect = Database.connectDB();

        try {
            Alert alert;
            prepare = connect.prepareStatement(sql);

            if (addEmployee_employeeID.getText().isEmpty() || addEmployee_firstName.getText().isEmpty()
                || addEmployee_lastName.getText().isEmpty() || addEmployee_gender.getSelectionModel().getSelectedItem() == null
                || addEmployee_phone.getText().isEmpty() || addEmployee_position.getSelectionModel().getSelectedItem() == null 
                || getData.path == null || getData.path == ""){
                    alert = new Alert(AlertType.ERROR);
                    alert.setTitle("Error Message");
                    alert.setHeaderText(null);
                    alert.setContentText("Please Fill All Blank Fields!");
                    alert.showAndWait();
                }
            else{

                String check = "SELECT employee_id FROM employee WHERE employee_id = " + addEmployee_employeeID.getText();

                statement = connect.createStatement();
                result = statement.executeQuery(check);

                if (result.next()){
                    alert = new Alert(AlertType.ERROR);
                    alert.setTitle("Error Message");
                    alert.setHeaderText(null);
                    alert.setContentText("Employee ID: " + addEmployee_employeeID.getText() + " already exists!");
                    alert.showAndWait();
                }

                //Replace the questions marks in the sql Statement
                prepare.setString(1, addEmployee_employeeID.getText());
                prepare.setString(2, addEmployee_firstName.getText());
                prepare.setString(3, addEmployee_lastName.getText());
                prepare.setString(4, (String)addEmployee_gender.getSelectionModel().getSelectedItem());
                prepare.setString(5, addEmployee_phone.getText());
                prepare.setString(6, (String)addEmployee_position.getSelectionModel().getSelectedItem());

                String uri = getData.path;
                uri = uri.replace("\\", "\\\\");

                prepare.setString(7, uri);
                prepare.setString(8, String.valueOf(sqlDate));
                prepare.executeUpdate();

                alert = new Alert(AlertType.INFORMATION);
                alert.setTitle("Information Message");
                alert.setHeaderText(null);
                alert.setContentText("Succesfully Added: " + addEmployee_employeeID.getText() + " !");
                alert.showAndWait();

                addEmployeeShowData();
                addEmployeeReset(); //Temporary Placement
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addEmployeeReset(){
        addEmployee_employeeID.setText("");
        addEmployee_firstName.setText("");
        addEmployee_lastName.setText("");
        addEmployee_gender.getSelectionModel().clearSelection();
        addEmployee_phone.setText("");
        addEmployee_position.getSelectionModel().clearSelection();
        addEmployee_image.setImage(null);
        getData.path = null;

    }
    //End of Add Employee Button Functions
    public void displayUsername(){
        username.setText(getData.username);
    }

    public void switchForm(ActionEvent event){
        if (event.getSource() == home_btn){
            home_form.setVisible(true);
            addEmployee_form.setVisible(false);
            salary_form.setVisible(false);

            //What happens if I don't have this?
            home_btn.setStyle("-fx-background-color: linear-gradient(to bottom right, #3a4368, #28966c);");
            addEmployee_btn.setStyle("-fx-background-color: transparent");
            salary_btn.setStyle("-fx-background-color: transparent");
        }
        else if (event.getSource() == addEmployee_btn){
            home_form.setVisible(false);
            addEmployee_form.setVisible(true);
            salary_form.setVisible(false);

            home_btn.setStyle("-fx-background-color: transparent");
            addEmployee_btn.setStyle("-fx-background-color: linear-gradient(to bottom right, #3a4368, #28966c)");
            salary_btn.setStyle("-fx-background-color: transparent");

            addEmployeeGenderList();
            addEmployeePositionList();
        }
        else if (event.getSource() == salary_btn){
            home_form.setVisible(false);
            addEmployee_form.setVisible(false);
            salary_form.setVisible(true);

            home_btn.setStyle("-fx-background-color: transparent");
            addEmployee_btn.setStyle("-fx-background-color: transparent");
            salary_btn.setStyle("-fx-background-color: linear-gradient(to bottom right, #3a4368, #28966c);");
        }
    }

    public void logout(){
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Confirmation Message");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to log out?");
        Optional<ButtonType> option = alert.showAndWait();

        try {
            if (option.get().equals(ButtonType.OK)){
                logout.getScene().getWindow().hide();

                Parent root = FXMLLoader.load(getClass().getResource("FXMLDocument.fxml"));
                Stage stage = new Stage();
                Scene scene = new Scene(root);

                root.setOnMousePressed((MouseEvent event) -> {
                    x = event.getSceneX(); //Get x coordinate of GUI 
                    y = event.getSceneY(); //Get y coordinate of GUI
                });

                root.setOnMouseDragged((MouseEvent event) ->{
                    stage.setX(event.getScreenX() - x);
                    stage.setY(event.getScreenY() - y);
                    stage.setOpacity(0.8);
                });

                root.setOnMouseReleased((MouseEvent event) ->{
                    stage.setOpacity(1);
                });

                stage.initStyle(StageStyle.TRANSPARENT);
                stage.setScene(scene);
                stage.show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void close(){
        System.exit(0);
    }
    

    public void minimize(){
        Stage stage = (Stage)main_form.getScene().getWindow();
        stage.setIconified(true);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        addEmployeeShowData();
        addEmployeeGenderList();
        addEmployeePositionList();
    }

}
