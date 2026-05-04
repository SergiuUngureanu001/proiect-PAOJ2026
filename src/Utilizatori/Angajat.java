package Utilizatori;

public class Angajat extends Utilizator {
    private String functie;
    private String sucursala;

    public Angajat(String nume, String prenume, String cnp, String functie, String sucursala) {
        super(nume, prenume, cnp);
        this.functie = functie;
        this.sucursala = sucursala;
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
