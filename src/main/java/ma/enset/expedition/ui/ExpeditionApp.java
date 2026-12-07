package ma.enset.expedition.ui;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ExpeditionApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(ExpeditionApp.class.getResource("main-scene-dp.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Suivi des expéditions");
        stage.show();
    }
}
