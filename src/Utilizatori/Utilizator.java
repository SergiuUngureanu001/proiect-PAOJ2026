package Utilizatori;

public abstract class Utilizator {
    protected final int id;
    protected String nume;
    protected String prenume;
    protected String cnp;
    private static int idGenerator = 0;

    public Utilizator(String nume, String prenume, String cnp) {
        this.id = idGenerator++;
        this.nume = nume;
        this.prenume = prenume;
        this.cnp = cnp;
    }

    public int getId() { return id; }
    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }
    public String getPrenume() { return prenume; }
    public void setPrenume(String prenume) { this.prenume = prenume; }
    public String getCnp() { return cnp; }
    public void setCnp(String cnp) { this.cnp = cnp; }

    @Override
    public String toString() {
        return "[ID=" + id + "] " + nume + " " + prenume + " (CNP: " + cnp + ")";
    }
}
