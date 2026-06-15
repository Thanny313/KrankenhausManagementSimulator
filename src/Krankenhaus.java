import java.util.ArrayList;
import java.util.Random;

public class Krankenhaus {

    private ArrayList<Patient> warteliste;
    private ArrayList<Patient> inBehandlung;
    private ArrayList<Patient> fertigePatient;
    private ArrayList<Arzt>    aerzte;
    private ArrayList<Raum>    raeume;
    private ArrayList<String>  verwendeteNamen;
    private int naechsteSvn;
    private Random zufall;

    // Vornamen-Pool
    private static final String[] vornamen = {
            "Anna","Adin", "Max", "Lena", "Tom", "Laura", "Julian","Felix", "Emma", "David",
            "Sophie", "Jonas","Lionel", "Mia", "Lukas", "Hannah","David", "Paul", "Lea", "Ben",
            "Julia", "Nico", "Katharina","Nicolas", "Stefan", "Maria", "Peter", "Sandra", "Michael"
    };

    // Nachnamen-Pool
    private static final String[] nachnamen = {
            "Mueller", "Schmidt", "Schneider", "Fischer", "Weber", "Olariu", "Meyer",
            "Wagner", "Becker", "Schulz", "Hoffmann", "Koch", "Hansmann","Richter",
            "Klein", "Wolf", "Schroeder", "Neumann", "Schwarz", "Zimmermann",
            "Braun", "Krause", "Hartmann", "Lange", "Kremer", "Roth"};

    // Verletzungsdaten: [verletzung, behandlung, minStunden, maxStunden, prioritaet, mindestLevel]
    private static final String[][] verletzungen = {
            {"Knochenbruch", "Eingipsung", "2", "4", "2", "1"},
            {"Herzinfarkt", "Notoperation", "5", "7", "1", "3"},
            {"Schnittwunde", "Naeher", "1", "2", "3", "1"},
            {"Blinddarmentzuendung", "Operation", "4", "6", "1", "3"},
            {"Verstauchung", "Bandagierung", "1", "2", "3", "1"},
            {"Lungenentzuendung", "Medikamentengabe", "3", "5", "2", "2"},
            {"Vergiftung", "Magenspuelen", "2", "3", "1", "2"},
            {"Schlaganfall", "Intensivbehandlung", "5", "7", "1", "3"},
            {"Prellungen", "Kuehlbehandlung", "1", "2", "3", "1"},
            {"Rippenbruch", "Fixierung", "2", "4", "2", "2"},
            {"Gehirnerschuetterung", "Beobachtung", "3", "5", "2", "2"},
            {"Allergieschock", "Notfallmedikament", "1", "3", "1", "2"},
    };

    public Krankenhaus() {
        warteliste      = new ArrayList<>();
        inBehandlung    = new ArrayList<>();
        fertigePatient  = new ArrayList<>();
        aerzte          = new ArrayList<>();
        raeume          = new ArrayList<>();
        verwendeteNamen = new ArrayList<>();
        naechsteSvn     = 1;
        zufall          = new Random();

        initialisiereAerzte();
        initialisiereRaeume();
    }

    private void initialisiereAerzte() {
        aerzte.add(new Arzt("Dr. Hans Gruber",    3));
        aerzte.add(new Arzt("Dr. Maria Klein",    2));
        aerzte.add(new Arzt("Peter Bauer",        1));
        aerzte.add(new Arzt("Dr. Klaus Wolf",     3));
        aerzte.add(new Arzt("Lisa Braun",         1));
        aerzte.add(new Arzt("Dr. Eva Mayer",      2));
        aerzte.add(new Arzt("Tobias Huber",       1));
        aerzte.add(new Arzt("Dr. Sandra Roth",    2));
    }

    private void initialisiereRaeume() {
        raeume.add(new Raum("OP-Raum 1"));
        raeume.add(new Raum("OP-Raum 2"));
        raeume.add(new Raum("Behandlungsraum 1"));
        raeume.add(new Raum("Behandlungsraum 2"));
        raeume.add(new Raum("Notaufnahme"));
        raeume.add(new Raum("Roentgenraum"));
    }

    // Neuen zufälligen Patienten erstellen und zur Warteliste hinzufügen
    public Patient generierePatient() {
        // Eindeutigen Namen suchen
        String vorname, nachname, vollname;
        int versuche = 0;
        do {
            vorname  = vornamen[zufall.nextInt(vornamen.length)];
            nachname = nachnamen[zufall.nextInt(nachnamen.length)];
            vollname = vorname + " " + nachname;
            versuche++;
        } while (verwendeteNamen.contains(vollname) && versuche < 200);

        verwendeteNamen.add(vollname);

        // random verletztung auswählen
        String[] vd     = verletzungen[zufall.nextInt(verletzungen.length)];
        int minZeit     = Integer.parseInt(vd[2]);
        int maxZeit     = Integer.parseInt(vd[3]);
        int zeit        = minZeit + zufall.nextInt(maxZeit - minZeit + 1);
        int prioritaet  = Integer.parseInt(vd[4]);
        int level       = Integer.parseInt(vd[5]);

        Patient p = new Patient(naechsteSvn++, vorname, nachname, vd[0], vd[1], zeit, prioritaet, level);
        warteliste.add(p);
        return p;
    }

    // Patient einem Arzt und Raum zuweisen -> wandert "in Behandlung"
    public void weiseZu(Patient patient, Arzt arzt, Raum raum) {
        patient.setZugewiesenerArzt(arzt);
        patient.setZugewiesenerRaum(raum);
        arzt.setVerfuegbar(false);
        raum.setBelegt(true);

        // 1h Sim = 1min irl = 60.000ms
        long endeZeit = System.currentTimeMillis()
                + (long) patient.getBehandlungsZeitStunden() * 60 * 1000;
        patient.setBehandlungsEndeZeit(endeZeit);

        warteliste.remove(patient);
        inBehandlung.add(patient);
    }

    // Wird jede Sekunde aufgerufen nach fertiger behandlungen prüfen
    public void aktualisiereBehandlungen() {
        ArrayList<Patient> fertig = new ArrayList<>();

        for (Patient p : inBehandlung) {
            if (System.currentTimeMillis() >= p.getBehandlungsEndeZeit()) {
                fertig.add(p);
            }
        }

        for (Patient p : fertig) {
            p.setBehandlungAbgeschlossen(true);

            if (p.getZugewiesenerArzt() != null) {
                p.getZugewiesenerArzt().setVerfuegbar(true);
            }
            if (p.getZugewiesenerRaum() != null) {
                p.getZugewiesenerRaum().starteCooldown();
            }

            inBehandlung.remove(p);
            fertigePatient.add(p);
        }

        // Raum Cooldowns aktualisieren
        for (Raum r : raeume) {
            r.aktualisiereStatus();
        }
    }

    public void entlassePatient(Patient patient) {
        fertigePatient.remove(patient);
        patient.setEntlassen(true);
    }

    public ArrayList<Patient> getWarteliste() {
        return warteliste;
    }

    public ArrayList<Patient> getInBehandlung() {
        return inBehandlung;
    }

    public ArrayList<Patient> getFertigePatient() {
        return fertigePatient;
    }

    public ArrayList<Arzt> getAerzte() {
        return aerzte;
    }

    public ArrayList<Raum> getRaeume() {
        return raeume;
    }

    public ArrayList<String> getVerwendeteNamen() {
        return verwendeteNamen;
    }

    public int getNaechsteSvn() {
        return naechsteSvn;
    }

    public Random getZufall() {
        return zufall;
    }

    public void setNaechsteSvn(int svn) {
        this.naechsteSvn = svn;
    }
}