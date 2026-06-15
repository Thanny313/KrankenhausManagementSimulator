public class Raum {

    private String name;
    private boolean belegt;
    private boolean inCooldown;
    private long cooldownEndeZeit;

    public Raum(String name) {
        this.name = name;
        this.belegt = false;
        this.inCooldown = false;
        this.cooldownEndeZeit = 0;
    }

    // raum ist verfügbar wenn weder belegt noch im cooldown
    public boolean isVerfuegbar() {
        return !belegt && !inCooldown;
    }

    // nach Behandlungsende ---> 30 Sekunden Cooldown starten
    public void starteCooldown() {
        this.belegt = false;
        this.inCooldown = true;
        this.cooldownEndeZeit = System.currentTimeMillis() + 30000;
    }

    // Wird jede Sekunde aufgerufen um Cooldown zu prüfen
    public void aktualisiereStatus() {
        if (inCooldown && System.currentTimeMillis() >= cooldownEndeZeit) {
            inCooldown = false;
        }
    }

    public long getVerbleibendesCooldown() {
        if (!inCooldown) return 0;
        long rest = (cooldownEndeZeit - System.currentTimeMillis()) / 1000;
        return Math.max(0, rest);
    }

    @Override
    public String toString() {
        if (belegt){
            return name + " - belegt";
        }

        if (inCooldown){
            return name + " - Cooldown (" + getVerbleibendesCooldown() + "s)";
        }
        return name + " - frei";
    }

    public String getName() {
        return name;
    }

    public boolean isBelegt() {
        return belegt;
    }

    public boolean isInCooldown() {
        return inCooldown;
    }

    public long getCooldownEndeZeit() {
        return cooldownEndeZeit;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBelegt(boolean belegt) {
        this.belegt = belegt;
    }

    public void setInCooldown(boolean inCooldown) {
        this.inCooldown = inCooldown;
    }

    public void setCooldownEndeZeit(long cooldownEndeZeit) {
        this.cooldownEndeZeit = cooldownEndeZeit;
    }
}