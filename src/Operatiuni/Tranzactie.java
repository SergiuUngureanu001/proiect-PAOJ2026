package Operatiuni;

import java.time.LocalDate;

public class Tranzactie {
    private static int idGenerator = 0;
    private final int idTranzactie;
    private final String ibanSursa;
    private final String ibanDestinatie;
    private final double suma;
    private final LocalDate data;

    public Tranzactie(String ibanSursa, String ibanDestinatie, double suma) {
        this.idTranzactie = idGenerator++;
        this.ibanSursa = ibanSursa;
        this.ibanDestinatie = ibanDestinatie;
        this.suma = suma;
        this.data = LocalDate.now();
    }

    public Tranzactie(int idTranzactie, String ibanSursa, String ibanDestinatie, double suma, LocalDate data) {
        this.idTranzactie = idTranzactie;
        this.ibanSursa = ibanSursa;
        this.ibanDestinatie = ibanDestinatie;
        this.suma = suma;
        this.data = data;
    }

    public static void setIdGenerator(int nextId) {
        idGenerator = nextId;
    }

    public String toCsv() {
        return idTranzactie + ";" + ibanSursa + ";" + ibanDestinatie + ";" + suma + ";" + data;
    }

    public static Tranzactie fromCsv(String linie) {
        String[] p = linie.split(";");
        return new Tranzactie(Integer.parseInt(p[0]), p[1], p[2], Double.parseDouble(p[3]), LocalDate.parse(p[4]));
    }

    public int getIdTranzactie() { return idTranzactie; }
    public String getIbanSursa() { return ibanSursa; }
    public String getIbanDestinatie() { return ibanDestinatie; }
    public double getSuma() { return suma; }
    public LocalDate getData() { return data; }

    @Override
    public String toString() {
        return "[TRZ-" + idTranzactie + "] " + ibanSursa + " -> " + ibanDestinatie
                + " | " + String.format("%.2f", suma) + " | Data: " + data;
    }
}
