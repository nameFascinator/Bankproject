package bankprojekt.oberflaeche;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Konto;
import bankprojekt.basisdaten.Waehrung;
import bankprojekt.exceptions.GesperrtException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * FXML-Controller fur die Konto-Oberflache.
 */
public class KontoFXMLController {
    @FXML private Label nummer;
    @FXML private Label stand;
    @FXML private CheckBox gesperrt;
    @FXML private TextArea adresse;
    @FXML private TextField betrag;
    @FXML private ChoiceBox<Waehrung> waehrung;
    @FXML private Label meldung;

    private Konto model;

    /**
     * Wird automatisch vom FXMLLoader nach dem Erzeugen der UI-Elemente aufgerufen.
     * Initialisiert die ChoiceBox usw.
     */
    @FXML
    private void initialize() {
        waehrung.setItems(FXCollections.observableArrayList(Waehrung.values()));
        waehrung.getSelectionModel().select(0);
    }

    /** Model von außen setzen (macht KontoStarter nach dem FXMLLoader.load())
     *  @param model Konto, das in der Oberflache angezeigt und verandert wird
     */
    public void setModel(Konto model) {
        this.model = model;
        nummer.setText(String.format("%010d", model.getKontonummer()));

        // kontostand text binding
        stand.textProperty().bind(model.kontostandProperty().asString());

        gesperrt.selectedProperty().bindBidirectional(model.gesperrtProperty());
        adresse.textProperty().bindBidirectional(model.getInhaber().adresseProperty());
    }

    /**
     * Event-Handler fur den "Einzahlen"-Button.
     */
    @FXML
    private void einzahlen() {
        if (model == null) {
            meldung.setText("Model fehlt (setModel nicht aufgerufen).");
            return;
        }
        try {
            Geldbetrag b = leseBetragAusGui();
            model.einzahlen(b);
            meldung.setText("Einzahlung: " + b + " (" + waehrung.getValue() + ")");
        } catch (Exception ex) {
            meldung.setText("Fehler bei Einzahlung: " + ex.getMessage());
        }
    }

    /**
     * Event-Handler fur den "Abheben"-Button.
     */
    @FXML
    private void abheben() {
        if (model == null) {
            meldung.setText("Model fehlt (setModel nicht aufgerufen).");
            return;
        }
        try {
            Geldbetrag b = leseBetragAusGui();
            boolean ok = model.abheben(b);

            if (ok) {
                meldung.setText("Abhebung: " + b + " (" + waehrung.getValue() + ")");
            } else {
                meldung.setText("Abhebung nicht moglich (zu wenig Geld).");
            }
        } catch (GesperrtException ex) {
            meldung.setText("Konto ist gesperrt!");
        } catch (Exception ex) {
            meldung.setText("Fehler bei Abhebung: " + ex.getMessage());
        }
    }

    /**
     * Liest den Betrag aus dem Textfeld und wandelt ihn in einen Geldbetrag um.
     * @return Geldbetrag aus der Eingabe
     * @throws IllegalArgumentException wenn Eingabe leer oder ungultig oder <= 0 ist
     */
    private Geldbetrag leseBetragAusGui() {
        String txt = betrag.getText();
        if (txt == null || txt.isBlank()) {
            throw new IllegalArgumentException("Bitte Betrag eingeben.");
        }
        txt = txt.trim().replace(',', '.');
        double wert = Double.parseDouble(txt);
        if (wert <= 0) {
            throw new IllegalArgumentException("Betrag muss > 0 sein.");
        }
        return new Geldbetrag(wert);
    }
}
