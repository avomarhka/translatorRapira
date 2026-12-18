import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.File;

public class FxMain extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        File given = new File("C:/Users/ankah/Desktop/mainView.fxml");
        Parent root = FXMLLoader.load(given.toURI().toURL());
        stage.setTitle("Транслятор Рапира");
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
