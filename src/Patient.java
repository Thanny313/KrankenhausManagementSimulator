public class Patient {

    private int svn;
    private String vorname;
    private String nachname;
    private String email;
    private String verletzung;
    private String behandlung;
    private int behandlungsZeitStunden; // 1h Sim = 1 min irl
    private int prioritaet;             // 1=Notfall, 2=dringend, 3=nicht dringend
    private int mindestArztLevel;       // 1, 2 oder 3
    private Arzt zugewiesenerArzt;
    private Raum zugewiesenerRaum;
    private boolean behandlungAbgeschlossen;
    private boolean rechnungGesendet;
    private boolean entlassen;
    private long behandlungsEndeZeit;   // currentTime in Millisek

    public Patient(int svn, String vorname, String nachname, String verletzung,
                   String behandlung, int behandlungsZeitStunden, int prioritaet, int mindestArztLevel) {
        this.svn = svn;
        this.vorname = vorname;
        this.nachname = nachname;
        this.email = vorname.toLowerCase() + "." + nachname.toLowerCase() + "@gmail.com";
        this.verletzung = verletzung;
        this.behandlung = behandlung;
        this.behandlungsZeitStunden = behandlungsZeitStunden;
        this.prioritaet = prioritaet;
        this.mindestArztLevel = mindestArztLevel;
        this.behandlungAbgeschlossen = false;
        this.rechnungGesendet = false;
        this.entlassen = false;
        this.behandlungsEndeZeit = 0;
        this.zugewiesenerArzt = null;
        this.zugewiesenerRaum = null;
    }

    public String getPrioritaetText() {
        if (prioritaet == 1) return "Notfall";
        else if (prioritaet == 2) return "dringend";
        else return "nicht dringend";
    }

    public String getArztLevelText() {
        if (mindestArztLevel == 1) return "Level 1 - Praktikant";
        else if (mindestArztLevel == 2) return "Level 2 - Arzt";
        else return "Level 3 - Oberarzt";
    }

    // Verbleibende Behandlungszeit in Sekunden berechnen
    public long getVerbleibendeZeitSekunden() {
        if (behandlungsEndeZeit == 0) return 0;
        long rest = (behandlungsEndeZeit - System.currentTimeMillis()) / 1000;
        return Math.max(0, rest);
    }

    @Override
    public String toString() {
        return "SVN " + svn + " - " + vorname + " " + nachname;
    }


    public int getSvn() {
        return svn;
    }

    public String getVorname() {
        return vorname;
    }

    public String getNachname() {
        return nachname;
    }

    public String getEmail() {
        return email;
    }

    public String getVerletzung() {
        return verletzung;
    }

    public String getBehandlung() {
        return behandlung;
    }

    public int getBehandlungsZeitStunden() {
        return behandlungsZeitStunden;
    }

    public int getPrioritaet() {
        return prioritaet;
    }

    public int getMindestArztLevel() {
        return mindestArztLevel;
    }

    public Arzt getZugewiesenerArzt() {
        return zugewiesenerArzt;
    }

    public Raum getZugewiesenerRaum() {
        return zugewiesenerRaum;
    }

    public boolean isBehandlungAbgeschlossen() {
        return behandlungAbgeschlossen;
    }

    public boolean isRechnungGesendet() {
        return rechnungGesendet;
    }

    public boolean isEntlassen() {
        return entlassen;
    }

    public long getBehandlungsEndeZeit() {
        return behandlungsEndeZeit;
    }

    public void setSvn(int svn) {
        this.svn = svn;
    }

    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setVerletzung(String verletzung) {
        this.verletzung = verletzung;
    }

    public void setBehandlung(String behandlung) {
        this.behandlung = behandlung;
    }

    public void setBehandlungsZeitStunden(int behandlungsZeitStunden) {
        this.behandlungsZeitStunden = behandlungsZeitStunden;
    }

    public void setPrioritaet(int prioritaet) {
        this.prioritaet = prioritaet;
    }

    public void setMindestArztLevel(int mindestArztLevel) {
        this.mindestArztLevel = mindestArztLevel;
    }

    public void setZugewiesenerArzt(Arzt zugewiesenerArzt) {
        this.zugewiesenerArzt = zugewiesenerArzt;
    }

    public void setZugewiesenerRaum(Raum zugewiesenerRaum) {
        this.zugewiesenerRaum = zugewiesenerRaum;
    }

    public void setBehandlungAbgeschlossen(boolean behandlungAbgeschlossen) {
        this.behandlungAbgeschlossen = behandlungAbgeschlossen;
    }

    public void setRechnungGesendet(boolean rechnungGesendet) {
        this.rechnungGesendet = rechnungGesendet;
    }

    public void setEntlassen(boolean entlassen) {
        this.entlassen = entlassen;
    }

    public void setBehandlungsEndeZeit(long behandlungsEndeZeit) {
        this.behandlungsEndeZeit = behandlungsEndeZeit;
    }
}