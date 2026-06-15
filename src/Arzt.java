public class Arzt {

    private String name;
    private int level;       // 1 = Praktikant, 2 = Arzt, 3 = Oberarzt
    private boolean verfuegbar;

    public Arzt(String name, int level) {
        this.name = name;
        this.level = level;
        this.verfuegbar = true;
    }

    public String getLevelText() {
        if (level == 1) {
            return "Praktikant";
        }
        else if (level == 2) {
            return "Arzt";
        }
        else {
            return "Oberarzt";
        }
    }

    @Override
    public String toString() {
        String status;
        if (verfuegbar) {
            status = "verfuegbar";
        } else {
            status = "belegt";
        }
        return status;
    }


    public String getName() {
        return name;
    }
    public int getLevel() {
        return level;
    }
    public boolean isVerfuegbar() {
        return verfuegbar;
    }

    public void setName(String name) {
        this.name = name;
    }
    public void setLevel(int level) {
        this.level = level;
    }
    public void setVerfuegbar(boolean verfuegbar) {
        this.verfuegbar = verfuegbar;
    }
}
