package Utilizatori;

public class Angajat extends Utilizator {
    private String functie;
    private String sucursala;

    public Angajat(String nume, String prenume, String cnp, String functie, String sucursala) {
        super(nume, prenume, cnp);
        this.functie = functie;
        this.sucursala = sucursala;
    }

    public Angajat(int id, String nume, String prenume, String cnp, String functie, String sucursala) {
        super(id, nume, prenume, cnp);
        this.functie = functie;
        this.sucursala = sucursala;
    }

    public String toCsv() {
        return id + ";" + nume + ";" + prenume + ";" + cnp + ";" + functie + ";" + sucursala;
    }

    public static Angajat fromCsv(String linie) {
        String[] p = linie.split(";");
        return new Angajat(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], p[5]);
    }

    public String getFunctie() { return functie; }
    public void setFunctie(String functie) { this.functie = functie; }
    public String getSucursala() { return sucursala; }
    public void setSucursala(String sucursala) { this.sucursala = sucursala; }

    @Override
    public String toString() {
        return super.toString() + " | Functie: " + functie + " | Sucursala: " + sucursala;
    }
}
