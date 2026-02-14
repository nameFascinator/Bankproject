package bankprojekt.oberflaeche;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Girokonto;
import bankprojekt.basisdaten.Kunde;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.time.LocalDate;


/**
 * Startklasse fur die Konto-Oberflache.
 */
public class KontoStarter extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("KontoOberflaeche.fxml"));
        Parent root = loader.load();

        KontoFXMLController controller = loader.getController();

        Kunde inhaber = new Kunde(
                "Max", "Mustermann", "Musterstr. 1\n12345 Berlin",
                LocalDate.of(1990, 1, 1)
        );
        Girokonto model = new Girokonto(inhaber, 1234567, new Geldbetrag(500));

        controller.setModel(model);

        Scene scene = new Scene(root, 600, 350);
        stage.setTitle("Konto");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
