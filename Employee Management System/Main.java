import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Main extends Application{

    //x and y coordinates
    private double x = 0;
    private double y = 0;

    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("LoginScreen.fxml"));

        Scene scene = new Scene(root);

        //Function that triggers an event when the user presses any mouse button (Left, Middle, Right)
        root.setOnMousePressed((MouseEvent event) -> {
            //getScene() -> With reference to top left corner: (0, 0) of the given layout e.g: AnchorPane
            x = event.getSceneX(); //Get x coordinate of GUI 
            y = event.getSceneY(); //Get y coordinate of GUI
        });

        //Function that triggers an event when the user holds and drags using any mouse button
        root.setOnMouseDragged((MouseEvent event) ->{
            //Stage refers to JavaFX GUI
            stage.setX(event.getScreenX() - x);  //getScreen() -> With reference to top left corner: (0,0) of monitor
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

    public static void main(String[] args) {
        launch(args);
    }
}
