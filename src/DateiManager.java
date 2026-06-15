import java.io.*;
import java.util.ArrayList;

public class DateiManager {

    private static final String spielstand_ordner = "spielstand";
    private static final String rechnungen_ordner = "rechnungen";
    private static final String spielstand_datei  = spielstand_ordner + "/spielstand.txt";

    // Ordner erstellen falls er nd existiert
    public static void erstelleOrdner() {
        new File(spielstand_ordner).mkdirs();
        new File(rechnungen_ordner).mkdirs();
    }

    // speichern

    public static void speichereSpielstand(Krankenhaus krankenhaus) {
        erstelleOrdner();
    }

    public static boolean ladeSpielstand(Krankenhaus krankenhaus) {
        return false;
    }

    private static void verarbeiteZeile(String zeile, Krankenhaus krankenhaus) {
    }

    private static Patient lesePatient(String zeile, Krankenhaus krankenhaus) {
        return null;
    }

    // rechnung

    public static void erstelleRechnung(Patient patient) {
        erstelleOrdner();
        String dateiName = rechnungen_ordner + "/"
                + patient.getVorname() + patient.getNachname() + "_Rechnung.txt";

        try (PrintWriter writer = new PrintWriter(new FileWriter(dateiName))) {
            writer.println("============================================");
            writer.println("          KRANKENHAUSRECHNUNG               ");
            writer.println("============================================");
            writer.println("Name:                  " + patient.getVorname() + " " + patient.getNachname());
            writer.println("Sozialversicherungsnr: " + patient.getSvn());
            writer.println("E-Mail:                " + patient.getEmail());
            writer.println("--------------------------------------------");
            writer.println("Verletzung:            " + patient.getVerletzung());
            writer.println("Behandlung:            " + patient.getBehandlung());
            writer.println("Behandlungsdauer:      " + patient.getBehandlungsZeitStunden() + " Stunden");
            writer.println("--------------------------------------------");

            Arzt arzt = patient.getZugewiesenerArzt();
            if (arzt != null) {
                writer.println("Behandelnder Arzt:     " + arzt.getName());
                writer.println("Arzt-Level:            " + arzt.getLevelText());

                int kostenProStunde;
                if      (arzt.getLevel() == 1) kostenProStunde = 50;
                else if (arzt.getLevel() == 2) kostenProStunde = 100;
                else                           kostenProStunde = 200;

                int gesamtkosten = kostenProStunde * patient.getBehandlungsZeitStunden();
                writer.println("Kosten pro Stunde:     " + kostenProStunde + " EUR");
                writer.println("Gesamtkosten:          " + gesamtkosten   + " EUR");
            }

            writer.println("============================================");
            writer.println("Vielen Dank fuer Ihren Aufenthalt!");
            writer.println("============================================");

        } catch (IOException e) {
            System.out.println("Fehler beim Erstellen der Rechnung: " + e.getMessage());
        }
    }
}