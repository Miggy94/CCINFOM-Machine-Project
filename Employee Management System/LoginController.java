import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class LoginController {

    @FXML
    private Button close;

    @FXML
    private Button loginBtn;

    @FXML
    private AnchorPane main_form;

    @FXML
    private PasswordField password;

    @FXML
    private TextField username;

    //Database Tools
    private Connection connect; //Physical and Logical Connection to the Database (Step 1)
    private PreparedStatement prepare; //Sends the SQL query to the database (Step 2)
    private ResultSet result; //Retrives the result of the SQL query (Step 3)

    private double x = 0;
    private double y = 0;
    
    public void loginAdmin(){
        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?"; //SQL Query

        connect = Database.connectDB(); //Connect to the Database

        try {
            prepare = connect.prepareStatement(sql); //Sends the SQL query as a string

            //Replace the question marks in the sql statement 
            prepare.setString(1, username.getText()); //1 -> First Question Mark || username
            prepare.setString(2, password.getText()); //2 -> Second Question Mark || password

            //getText() -> Gets the string contents from UI controls and shapes e.g: TextField and PasswordField -> Returns a String
            result = prepare.executeQuery(); //Execute the SQL query in prepareStatement() that has been modified by setString()

            Alert alert; //JavaFX object for dealing with errors / information via alerting the user

            if (username.getText().isEmpty() || password.getText().isEmpty()){
                alert = new Alert(AlertType.ERROR);
                alert.setTitle("Error Message");
                alert.setHeaderText(null);
                alert.setContentText("Please fill all blank fields!");
                alert.showAndWait(); //Shows the Alert Message, Wait till user presses the ok button
            }
            else{
                if (result.next()){

                    getData.username = username.getText(); //getText() is one of the functions for the Textfield class
                    alert = new Alert(AlertType.INFORMATION);
                    alert.setTitle("Information Message");
                    alert.setHeaderText(null);
                    alert.setContentText("Sucessful Login");
                    alert.showAndWait();

                    loginBtn.getScene().getWindow().hide();
                    
                    Parent root = FXMLLoader.load(getClass().getResource("Dashboard.fxml"));
                    Stage stage = new Stage();
                    Scene scene = new Scene(root);

                    root.setOnMousePressed((MouseEvent event)->{
                        x = event.getSceneX();
                        y = event.getSceneY();
                    });

                    root.setOnMouseDragged((MouseEvent event)->{
                        stage.setX(event.getScreenX() - x);
                        stage.setY(event.getScreenY() - y);
                        stage.setOpacity(0.8);
                    });

                    root.setOnMouseReleased((MouseEvent event)->{
                        stage.setOpacity(1.0);
                    });

                    stage.initStyle(StageStyle.TRANSPARENT);
                    stage.setScene(scene);
                    stage.show();
                }
                else{
                    alert = new Alert(AlertType.ERROR);
                    alert.setTitle("Error Message");
                    alert.setHeaderText(null);
                    alert.setContentText("Invalid Username / Password");
                    alert.showAndWait();
                }
            }

        } catch (Exception e) {
           e.printStackTrace();
        }
    }

    public void close(ActionEvent event) {
        System.exit(0);
    }

}
