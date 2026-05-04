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
