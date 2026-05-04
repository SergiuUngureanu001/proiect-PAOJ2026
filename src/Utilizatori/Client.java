package Utilizatori;

public class Client extends Utilizator implements Comparable<Client> {
    private String adresa;
    private String numarTelefon;
    private final String dataInregistrare;

    public Client(String nume, String prenume, String cnp, String adresa, String numarTelefon, String dataInregistrare) {
        super(nume, prenume, cnp);
        this.adresa = adresa;
        this.numarTelefon = numarTelefon;
        this.dataInregistrare = dataInregistrare;
    }

    public String getAdresa() { return adresa; }
    public void setAdresa(String adresa) { this.adresa = adresa; }
    public String getNumarTelefon() { return numarTelefon; }
    public void setNumarTelefon(String numarTelefon) { this.numarTelefon = numarTelefon; }
    public String getDataInregistrare() { return dataInregistrare; }

    @Override
    public int compareTo(Client other) {
        int cmp = this.nume.compareToIgnoreCase(other.nume);
        if (cmp != 0) return cmp;
        cmp = this.prenume.compareToIgnoreCase(other.prenume);
        if (cmp != 0) return cmp;
        return this.cnp.compareTo(other.cnp);
    }

    @Override
    public String toString() {
        return super.toString() + " | Tel: " + numarTelefon + " | Adresa: " + adresa + " | Inregistrat: " + dataInregistrare;
    }
}
