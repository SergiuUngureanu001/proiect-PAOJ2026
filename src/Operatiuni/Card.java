package Operatiuni;

import java.time.LocalDate;

public class Card {
    public enum Status { ACTIV, BLOCAT }

    private static int counter = 0;
    private final String numarCard;
    private final LocalDate dataExpirare;
    private String pin;
    private Status status;
    private final String ibanCont;

    public Card(String pin, String ibanCont) {
        this.numarCard = String.format("4000000000%06d", ++counter);
        this.dataExpirare = LocalDate.now().plusYears(3);
        this.pin = pin;
        this.status = Status.ACTIV;
        this.ibanCont = ibanCont;
    }

    public Card(String numarCard, LocalDate dataExpirare, String pin, Status status, String ibanCont) {
        this.numarCard = numarCard;
        this.dataExpirare = dataExpirare;
        this.pin = pin;
        this.status = status;
        this.ibanCont = ibanCont;
    }

    public static void setCounter(int nextCounter) {
        counter = nextCounter;
    }

    public String toCsv() {
        return numarCard + ";" + dataExpirare + ";" + pin + ";" + status + ";" + ibanCont;
    }

    public static Card fromCsv(String linie) {
        String[] p = linie.split(";");
        return new Card(p[0], LocalDate.parse(p[1]), p[2], Status.valueOf(p[3]), p[4]);
    }

    public String getNumarCard() { return numarCard; }
    public LocalDate getDataExpirare() { return dataExpirare; }
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getIbanCont() { return ibanCont; }

    @Override
    public String toString() {
        return "Card: " + numarCard + " | Expira: " + dataExpirare + " | Status: " + status + " | Cont: " + ibanCont;
    }
}
