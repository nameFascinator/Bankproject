package bankprojekt.oberflaeche;

import javafx.collections.FXCollections;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.Parent;
import javafx.scene.control.TextField;
import bankprojekt.basisdaten.Waehrung;

/**
 * Eine Oberfläche für ein einzelnes Konto. Man kann einzahlen
 * und abheben und sperren und die Adresse des Kontoinhabers ändern
 * @author Doro
 */
public class KontoOberflaeche{
	private BorderPane flaeche;
	private Text txtUeberschrift;
	private GridPane gridAnzeige;
	private Text txtNummer;
	private Text txtStand;
	private HBox boxAktionen;
	private Text txtGesperrt;
	private Text txtAdresse;

	/**
	 * Anzeige und Änderung des Gesperrt-Zustandes
	 */
	private CheckBox gesperrt;
	/**
	 * Anzeige der Kontonummer
	 */
	private Text nummer;
	/**
	 * Anzeige des Kontostandes
	 */
	private Text stand;
	/**
	 * Anzeige und Änderung der Adresse des Kontoinhabers
	 */
	private TextArea adresse;
	/**
	 * Auswahl des Betrags für eine Kontoaktion
	 */
	private TextField betrag;
	/**
	 * Auswahl für die Währung des Betrages für eine Kontoaktion
	 */
	private ChoiceBox<Waehrung> waehrung;
	/**
	 * löst eine Einzahlung aus
	 */
	private Button einzahlen;
	/**
	 * löst eine Abhebung aus
	 */
	private Button abheben;
	/**
	 * Anzeige von Meldungen über Kontoaktionen
	 */
	private Text meldung;

	/**
	 * erstellt die Oberfläche
	 */
	public KontoOberflaeche()
	{
		flaeche = new BorderPane();
		txtUeberschrift = new Text("Ein Konto verändern");
		txtUeberschrift.setFont(new Font("Sans Serif", 25));
		BorderPane.setAlignment(txtUeberschrift, Pos.CENTER);
		flaeche.setTop(txtUeberschrift);

		gridAnzeige = new GridPane();
		gridAnzeige.setPadding(new Insets(20));
		gridAnzeige.setVgap(10);
		gridAnzeige.setAlignment(Pos.CENTER);

		txtNummer = new Text("Kontonummer:");
		txtNummer.setFont(new Font("Sans Serif", 15));
		gridAnzeige.add(txtNummer, 0, 0);
		nummer = new Text();
		nummer.setFont(new Font("Sans Serif", 15));
		GridPane.setHalignment(nummer, HPos.RIGHT);
		gridAnzeige.add(nummer, 1, 0);

		txtStand = new Text("Kontostand:");
		txtStand.setFont(new Font("Sans Serif", 15));
		gridAnzeige.add(txtStand, 0, 1);
		stand = new Text();
		stand.setFont(new Font("Sans Serif", 15));
		GridPane.setHalignment(stand, HPos.RIGHT);
		gridAnzeige.add(stand, 1, 1);

		txtGesperrt = new Text("Gesperrt: ");
		txtGesperrt.setFont(new Font("Sans Serif", 15));
		gridAnzeige.add(txtGesperrt, 0, 2);
		gesperrt = new CheckBox();
		GridPane.setHalignment(gesperrt, HPos.RIGHT);
		gridAnzeige.add(gesperrt, 1, 2);

		txtAdresse = new Text("Adresse: ");
		txtAdresse.setFont(new Font("Sans Serif", 15));
		gridAnzeige.add(txtAdresse, 0, 3);
		adresse = new TextArea();
		adresse.setPrefColumnCount(25);
		adresse.setPrefRowCount(2);
		GridPane.setHalignment(adresse, HPos.RIGHT);
		gridAnzeige.add(adresse, 1, 3);

		meldung = new Text("Willkommen lieber Benutzer");
		meldung.setFont(new Font("Sans Serif", 15));
		meldung.setFill(Color.RED);
		gridAnzeige.add(meldung,  0, 4, 2, 1);

		flaeche.setCenter(gridAnzeige);

		boxAktionen = new HBox();
		boxAktionen.setSpacing(10);
		boxAktionen.setAlignment(Pos.CENTER);

		betrag = new TextField("100.00");
		waehrung = new ChoiceBox<Waehrung>();
		waehrung.setItems(FXCollections.observableArrayList(Waehrung.values()));
		waehrung.getSelectionModel().select(0);
		boxAktionen.getChildren().add(betrag);
		boxAktionen.getChildren().add(waehrung);
		einzahlen = new Button("Einzahlen");
		boxAktionen.getChildren().add(einzahlen);
		abheben = new Button("Abheben");
		boxAktionen.getChildren().add(abheben);

		flaeche.setBottom(boxAktionen);

	}

	/**
	 * gibt die Oberfläche zum Einfügen in den Scene-Graphen zurück
	 * @return die gefüllte Oberfläche
	 */
	public Parent getView() {
		return flaeche;
	}

    /**
     * Liefert das Text-Element zur Anzeige der Kontonummer.
     * @return Text fur die Kontonummer
     */
    public Text getNummerText() { return nummer; }

    /**
     * Liefert das Text-Element zur Anzeige des Kontostands.
     * @return Text fur den Kontostand
     */
    public Text getStandText() { return stand; }

    /**
     * Liefert die CheckBox fur den gesperrt-Zustand.
     * @return CheckBox fur gesperrt
     */
    public CheckBox getGesperrtCheckBox() { return gesperrt; }

    /**
     * Liefert das TextArea-Feld fur die Adresse des Kontoinhabers.
     * @return TextArea fur die Adresse
     */
    public TextArea getAdresseArea() { return adresse; }

    /**
     * Liefert das Eingabefeld fur den Betrag einer Kontoaktion.
     * @return TextField fur den Betrag
     */
    public TextField getBetragField() { return betrag; }

    /**
     * Liefert die ChoiceBox zur Auswahl der Wahrung.
     * @return ChoiceBox mit Wahrungswerten
     **/
    public ChoiceBox<Waehrung> getWaehrungChoiceBox() { return waehrung; }

    /**
     * Liefert den Einzahlungbutton
     * @return Button "Einzahlen"
     */
    public Button getEinzahlenButton() { return einzahlen; }

    /**
     * Liefert den Abhebungbutton, der eine Abhebung auslost.
     * @return Button "Abheben"
     */
    public Button getAbhebenButton() { return abheben; }

    /**
     * Text fur die Meldungsanzeige
     * @param text anzuzeigende Meldung
     */
    public void setMeldung(String text) { meldung.setText(text); }

}
