package bankprojekt.oberflaeche;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Konto;
import bankprojekt.basisdaten.Waehrung;
import bankprojekt.exceptions.GesperrtException;
import javafx.beans.binding.Bindings;
import javafx.scene.paint.Color;


/**
 * Controller fur die KontoOberflaeche.
 * Verbindet Model (Konto) und View (KontoOberflaeche)
 */
public class KontoController {
    private final KontoOberflaeche view;
    private final Konto model;


    public KontoController(KontoOberflaeche view, Konto model) {
        this.view = view;
        this.model = model;
        initBindings();
        initHandlers();
    }

    /**
     * Richtet die Bindings zwischen Model und View ein.
     */
    private void initBindings() {
        // Kontonummer
        view.getNummerText().setText(String.format("%010d", model.getKontonummer()));

        view.getAbhebenButton().disableProperty().bind(model.gesperrtProperty());

        // Kontostand aktuell anzeigen
        view.getStandText().textProperty().bind(model.kontostandProperty().asString());

        // Farbe
        view.getStandText().fillProperty().bind(
                Bindings.when(model.kontostandImPlusProperty())
                        .then(Color.DARKGREEN)
                        .otherwise(Color.DARKRED)
        );

        // checkbox
        view.getGesperrtCheckBox().selectedProperty().bindBidirectional(model.gesperrtProperty());

        // Adresse - TextArea
        view.getAdresseArea().textProperty().bindBidirectional(model.getInhaber().adresseProperty());

        // Wenn gesperrt: keine Abhebung, keine Adresse-Anderung
        view.getBetragField().disableProperty().bind(model.gesperrtProperty());
        view.getAdresseArea().disableProperty().bind(model.gesperrtProperty());
        view.getEinzahlenButton().disableProperty().bind(model.gesperrtProperty());
        view.getAbhebenButton().disableProperty().bind(model.gesperrtProperty());

    }

    /**
     * Registriert die Ereignishandler fur die Buttons der Oberflache.
     */
    private void initHandlers() {
        view.getEinzahlenButton().setOnAction(e -> einzahlen());
        view.getAbhebenButton().setOnAction(e -> abheben());
    }

    /**
     * Fuhrt eine Einzahlung aus
     */
    private void einzahlen() {
        try {
            Geldbetrag b = leseBetragAusGui();
            model.einzahlen(b);
            Waehrung w = view.getWaehrungChoiceBox().getValue();
            view.setMeldung("Einzahlung: " + b + " (" + w + ")");
        } catch (Exception ex) {
            view.setMeldung("Fehler bei Einzahlung: " + ex.getMessage());
        }
    }

    /**
     * Fuhrt eine Abhebung aus
     */
    private void abheben() {
        try {
            Geldbetrag b = leseBetragAusGui();
            boolean ok = model.abheben(b);
            Waehrung w = view.getWaehrungChoiceBox().getValue();

            if (ok) {
                view.setMeldung("Abhebung: " + b + " (" + w + ")");
            } else {
                view.setMeldung("Abhebung nicht moglich (zu wenig Geld).");
            }
        } catch (GesperrtException ex) {
            view.setMeldung("Konto ist gesperrt!");
        } catch (Exception ex) {
            view.setMeldung("Fehler bei Abhebung: " + ex.getMessage());
        }
    }

    /**
     * Liest den Betrag aus dem Textfeld, pruft ihn und wandelt ihn in einen Geldbetrag um.
     * @return Geldbetrag aus dem eingegebenen Text
     * @throws IllegalArgumentException wenn der Text leer ist oder der Betrag <= 0 ist
     * @throws NumberFormatException wenn der Text keine Zahl ist
     */
    private Geldbetrag leseBetragAusGui() {
        String txt = view.getBetragField().getText();
        if (txt == null || txt.isBlank()) {
            throw new IllegalArgumentException("Bitte Betrag eingeben.");
        }

        txt = txt.trim().replace(',', '.');
        double wert = Double.parseDouble(txt);

        if (wert <= 0) {throw new IllegalArgumentException("Betrag muss > 0 sein.");}

        return new Geldbetrag(wert);
    }


}
