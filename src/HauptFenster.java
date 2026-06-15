import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;

public class HauptFenster extends Application {

    private Krankenhaus krankenhaus;
    private Random zufall = new Random();

    // ObservableLists automatisch geupdated
    private ObservableList<Patient> warteAnzeige = FXCollections.observableArrayList();
    private ObservableList<Patient> behandlungAnzeige = FXCollections.observableArrayList();
    private ObservableList<Patient> fertigAnzeige = FXCollections.observableArrayList();
    private ObservableList<Arzt> aerzteAnzeige = FXCollections.observableArrayList();
    private ObservableList<Raum> raeumeAnzeige = FXCollections.observableArrayList();

    // ListViews als felder damit alle methoden darauf zugreifen können
    private ListView<Patient> warteListView;
    private ListView<Patient> behandlungListView;
    private ListView<Patient> fertigListView;
    private ListView<Arzt> aerzteListView;
    private ListView<Raum> raeumeListView;

    // Zähler bis der nächste Patient erscheint
    private int sekundenBisNaechsterPatient;

    @Override
    public void start(Stage primaryStage) {
        krankenhaus = new Krankenhaus();


        // GUI erstellen
        Scene scene = erstelleScene(primaryStage);
        primaryStage.setTitle("Krankenhaus-Manager");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(580);
        primaryStage.show();

        // Listen mit aktuellen Daten befuellen
        aktualisiereAnzeigen();

        // Timer starten: jede Sekunde wird timerTick() aufgerufen
        sekundenBisNaechsterPatient = 10 + zufall.nextInt(15);
        Timeline timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> timerTick()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();

        
    }

    // GUI aufbau

    private Scene erstelleScene(Stage primaryStage) {

        // Warte-Panel (oben links)
        warteListView = new ListView<>(warteAnzeige);

        // Farben je nach Prioritaet setzen
        warteListView.setCellFactory(lv -> new ListCell<Patient>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    if (item.getPrioritaet() == 1) {
                        setStyle("-fx-background-color: #ff6666;"); // rot = Notfall
                    } else if (item.getPrioritaet() == 2) {
                        setStyle("-fx-background-color: #ffdd44;"); // gelb = dringend
                    } else {
                        setStyle("-fx-background-color: #66bbff;"); // blau = nicht dringend
                    }
                }
            }
        });

        // Klick auf Patient öffnet zuweisungs-Dialog
        warteListView.setOnMouseClicked(e -> {
            Patient ausgewaehlt = warteListView.getSelectionModel().getSelectedItem();
            if (ausgewaehlt != null) {
                zeigeZuweisungsDialog(ausgewaehlt, primaryStage);
            }
        });

        // Farbbalken oben im Patienten Panel
        Label lblPatienten = new Label("Patienten");
        Label lblNotfall = new Label("Notfall");
        Label lblDringend = new Label("dringend");
        Label lblNichtDring = new Label("nicht dringend");

        lblPatienten.setPadding(new Insets(3, 8, 3, 5));
        lblNotfall.setPadding(new Insets(3, 8, 3, 8));
        lblDringend.setPadding(new Insets(3, 8, 3, 8));
        lblNichtDring.setPadding(new Insets(3, 8, 3, 8));

        lblNotfall.setStyle("-fx-background-color: #ff6666;");
        lblDringend.setStyle("-fx-background-color: #ffdd44;");
        lblNichtDring.setStyle("-fx-background-color: #66bbff;");

        HBox farbBalken = new HBox(0, lblPatienten, lblNotfall, lblDringend, lblNichtDring);
        farbBalken.setStyle("-fx-border-color: black; -fx-border-width: 0 0 1 0;");

        VBox wartePanel = new VBox(3, farbBalken, warteListView);
        wartePanel.setPadding(new Insets(5));
        wartePanel.setStyle("-fx-border-color: black; -fx-border-width: 1;");
        VBox.setVgrow(warteListView, Priority.ALWAYS);

        // Fertige Patienten (oben rechts)
        fertigListView = new ListView<>(fertigAnzeige);
        fertigListView.setOnMouseClicked(e -> {
            Patient ausgewaehlt = fertigListView.getSelectionModel().getSelectedItem();
            if (ausgewaehlt != null) {
                zeigeFertigDialog(ausgewaehlt, primaryStage);
            }
        });
        VBox fertigPanel = erstellePanel("Fertige Patienten", fertigListView);

        // Obere Reihe
        HBox obenBox = new HBox(10, wartePanel, fertigPanel);
        HBox.setHgrow(wartePanel, Priority.ALWAYS);
        HBox.setHgrow(fertigPanel, Priority.ALWAYS);
        obenBox.setPrefHeight(230);

        // Aerzte (unten links)
        aerzteListView = new ListView<>(aerzteAnzeige);
        VBox aerztePanel = erstellePanel("Aerzte", aerzteListView);

        // Patienten in Behandlung (unten mitte)
        behandlungListView = new ListView<>(behandlungAnzeige);

        // Countdown anzeigen
        behandlungListView.setCellFactory(lv -> new ListCell<Patient>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    long sek = item.getVerbleibendeZeitSekunden();
                    long min = sek / 60;
                    long s = sek % 60;
                    setText(item.toString() + "  [" + min + "m " + s + "s]");
                }
            }
        });
        VBox behandlungPanel = erstellePanel("Patienten in Behandlung", behandlungListView);

        // Räume (unten rechts)
        raeumeListView = new ListView<>(raeumeAnzeige);
        VBox raeumePanel = erstellePanel("Raeume", raeumeListView);

        // Untere Reihe
        HBox untenBox = new HBox(10, aerztePanel, behandlungPanel, raeumePanel);
        HBox.setHgrow(aerztePanel, Priority.ALWAYS);
        HBox.setHgrow(behandlungPanel, Priority.ALWAYS);
        HBox.setHgrow(raeumePanel, Priority.ALWAYS);
        untenBox.setPrefHeight(280);

        // Button-Leiste
        Button speichernBtn = new Button("Speichern");
        speichernBtn.setOnAction(e -> {
            DateiManager.speichereSpielstand(krankenhaus);
            zeigeInfo("Spielstand gespeichert!");
        });

        HBox buttonBar = new HBox(10, speichernBtn);
        buttonBar.setPadding(new Insets(5));

        // Root-Layout
        VBox root = new VBox(8, buttonBar, obenBox, untenBox);
        root.setPadding(new Insets(10));
        VBox.setVgrow(obenBox, Priority.ALWAYS);
        VBox.setVgrow(untenBox, Priority.ALWAYS);

        return new Scene(root, 950, 580);
    }

    // Hilfsmethode: einfaches Panel mit titel und ListView erstellen
    private VBox erstellePanel(String titel, Control inhalt) {
        Label titelLabel = new Label(titel);
        VBox panel = new VBox(5, titelLabel, inhalt);
        panel.setPadding(new Insets(5));
        panel.setStyle("-fx-border-color: black; -fx-border-width: 1;");
        VBox.setVgrow(inhalt, Priority.ALWAYS);
        return panel;
    }

    // timer

    private void timerTick() {
        // Abgeschlossene Behandlungen pruefen
        krankenhaus.aktualisiereBehandlungen();

        // Neuen Patienten generieren wenn Zeit abgelaufen
        sekundenBisNaechsterPatient--;
        if (sekundenBisNaechsterPatient <= 0) {
            krankenhaus.generierePatient();
            sekundenBisNaechsterPatient = 20 + zufall.nextInt(40);
        }

        // Alle Listen neu laden
        aktualisiereAnzeigen();
    }

    private void aktualisiereAnzeigen() {
        warteAnzeige.setAll(krankenhaus.getWarteliste());
        behandlungAnzeige.setAll(krankenhaus.getInBehandlung());
        fertigAnzeige.setAll(krankenhaus.getFertigePatient());
        aerzteAnzeige.setAll(krankenhaus.getAerzte());
        raeumeAnzeige.setAll(krankenhaus.getRaeume());
    }

    // dialoge

    // Dialog: Patient einem Arzt und Raum zuweisen
    private void zeigeZuweisungsDialog(Patient patient, Stage owner) {
        Stage dialog = new Stage();
        dialog.setTitle("Patient zuweisen");
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL); // Hauptfenster sperren

        // Patienteninformationen anzeigen
        Label lblTitel = new Label("--- Patienteninformation ---");
        Label lblSvn = new Label("SVN: " + patient.getSvn());
        Label lblName = new Label("Name: " + patient.getVorname() + " " + patient.getNachname());
        Label lblMail = new Label("E-Mail: " + patient.getEmail());
        Label lblVer = new Label("Verletzung: " + patient.getVerletzung());
        Label lblBeh = new Label("Behandlung: " + patient.getBehandlung());
        Label lblZeit = new Label("Behandlungszeit: " + patient.getBehandlungsZeitStunden() + " Stunden");
        Label lblPrio = new Label("Prioritaet: " + patient.getPrioritaetText());
        Label lblLevel = new Label("Mindest-Arzt: " + patient.getArztLevelText());

        // Arzt-Auswahl: nur verfuegbare Aerzte mit passendem Level
        Label lblArztWahl = new Label("Arzt auswaehlen:");
        ComboBox<Arzt> arztBox = new ComboBox<>();
        for (Arzt a : krankenhaus.getAerzte()) {
            if (a.isVerfuegbar() && a.getLevel() >= patient.getMindestArztLevel()) {
                arztBox.getItems().add(a);
            }
        }
        arztBox.setMaxWidth(Double.MAX_VALUE);

        // Raum-Auswahl: nur freie Raeume
        Label lblRaumWahl = new Label("Raum auswaehlen:");
        ComboBox<Raum> raumBox = new ComboBox<>();
        for (Raum r : krankenhaus.getRaeume()) {
            if (r.isVerfuegbar()) {
                raumBox.getItems().add(r);
            }
        }
        raumBox.setMaxWidth(Double.MAX_VALUE);

        Label lblFehler = new Label("");
        lblFehler.setStyle("-fx-text-fill: red;");

        Button zuweisBtn = new Button("Zuweisen");
        Button abbrechenBtn = new Button("Abbrechen");

        // Zuweisen-Logik
        zuweisBtn.setOnAction(e -> {
            Arzt gewaehlterArzt = arztBox.getValue();
            Raum gewaehlterRaum = raumBox.getValue();

            if (gewaehlterArzt == null) {
                lblFehler.setText("Bitte einen Arzt auswaehlen!");
                return;
            }
            if (gewaehlterRaum == null) {
                lblFehler.setText("Bitte einen Raum auswaehlen!");
                return;
            }

            krankenhaus.weiseZu(patient, gewaehlterArzt, gewaehlterRaum);
            aktualisiereAnzeigen();
            dialog.close();
        });

        abbrechenBtn.setOnAction(e -> dialog.close());

        // Buttons deaktivieren wenn keine Auswahl möglich
        if (arztBox.getItems().isEmpty()) {
            lblFehler.setText("Kein Arzt mit passendem Level verfuegbar!");
            zuweisBtn.setDisable(true);
        }
        if (raumBox.getItems().isEmpty()) {
            lblFehler.setText("Kein Raum verfuegbar!");
            zuweisBtn.setDisable(true);
        }

        HBox btnBox = new HBox(10, zuweisBtn, abbrechenBtn);

        VBox layout = new VBox(7,
                lblTitel,
                lblSvn, lblName, lblMail, lblVer, lblBeh, lblZeit, lblPrio, lblLevel,
                new Separator(),
                lblArztWahl, arztBox,
                lblRaumWahl, raumBox,
                lblFehler,
                btnBox);
        layout.setPadding(new Insets(15));

        dialog.setScene(new Scene(layout, 380, 470));
        dialog.showAndWait();
    }

    // Dialog: Fertig-Patient entlassen oder Rechnung schicken
    private void zeigeFertigDialog(Patient patient, Stage owner) {
        Stage dialog = new Stage();
        dialog.setTitle("Behandlung abgeschlossen");
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);

        Label lblName = new Label("Patient: " + patient.getVorname() + " " + patient.getNachname());
        Label lblSvn = new Label("SVN: " + patient.getSvn());
        Label lblInfo = new Label("Behandlung abgeschlossen.");

        Button rechnungBtn = new Button("Rechnung schicken");
        Button entlassenBtn = new Button("Entlassen");

        // Entlassen erst möglich nach Rechnungsversand
        entlassenBtn.setDisable(!patient.isRechnungGesendet());

        // Rechnung schon versendet? -> Knopf deaktivieren
        if (patient.isRechnungGesendet()) {
            rechnungBtn.setDisable(true);
        }

        rechnungBtn.setOnAction(e -> {
            DateiManager.erstelleRechnung(patient);
            patient.setRechnungGesendet(true);
            rechnungBtn.setDisable(true);
            entlassenBtn.setDisable(false);
            zeigeInfo("Rechnung wurde in 'rechnungen/' gespeichert!");
        });

        entlassenBtn.setOnAction(e -> {
            krankenhaus.entlassePatient(patient);
            aktualisiereAnzeigen();
            dialog.close();
        });

        HBox btnBox = new HBox(10, rechnungBtn, entlassenBtn);

        VBox layout = new VBox(10, lblName, lblSvn, lblInfo, new Separator(), btnBox);
        layout.setPadding(new Insets(15));

        dialog.setScene(new Scene(layout, 310, 155));
        dialog.showAndWait();
    }

    // Einfache Info-Meldung
    private void zeigeInfo(String nachricht) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(nachricht);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}