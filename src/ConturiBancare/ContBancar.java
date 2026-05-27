package ConturiBancare;

import java.time.LocalDate;

public abstract class ContBancar {
    protected String iban;
    protected double sold;
    protected String moneda;
    protected final LocalDate dataDeschiderii;
    protected int clientId = -1;

    public ContBancar(String iban, double sold, String moneda) {
        this.iban = iban;
        this.sold = sold;
        this.moneda = moneda;
        this.dataDeschiderii = LocalDate.now();
    }

    protected ContBancar(String iban, double sold, String moneda, LocalDate dataDeschiderii) {
        this.iban = iban;
        this.sold = sold;
        this.moneda = moneda;
        this.dataDeschiderii = dataDeschiderii;
    }

    public String getIban() { return iban; }
    public double getSold() { return sold; }
    public void setSold(double sold) { this.sold = sold; }
    public String getMoneda() { return moneda; }
    public LocalDate getDataDeschiderii() { return dataDeschiderii; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public abstract String getTip();

    public abstract String toCsv();

    public static ContBancar fromCsv(String linie) {
        String[] p = linie.split(";");
        String tip = p[0];
        String iban = p[1];
        double sold = Double.parseDouble(p[2]);
        String moneda = p[3];
        LocalDate data = LocalDate.parse(p[4]);
        if (tip.equals("ContCurent")) {
            return new ContCurent(iban, sold, moneda, data, Double.parseDouble(p[5]), Double.parseDouble(p[6]));
        } else {
            return new ContEconomii(iban, sold, moneda, data, Double.parseDouble(p[7]));
        }
    }

    @Override
    public String toString() {
        return getTip() + " | IBAN: " + iban + " | Sold: " + String.format("%.2f", sold) + " " + moneda + " | Deschis: " + dataDeschiderii;
    }
}
