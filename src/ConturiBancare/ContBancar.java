package ConturiBancare;

import java.time.LocalDate;

public abstract class ContBancar {
    protected String iban;
    protected double sold;
    protected String moneda;
    protected final LocalDate dataDeschiderii;

    public ContBancar(String iban, double sold, String moneda) {
        this.iban = iban;
        this.sold = sold;
        this.moneda = moneda;
        this.dataDeschiderii = LocalDate.now();
    }

    public String getIban() { return iban; }
    public double getSold() { return sold; }
    public void setSold(double sold) { this.sold = sold; }
    public String getMoneda() { return moneda; }
    public LocalDate getDataDeschiderii() { return dataDeschiderii; }

    public abstract String getTip();

    @Override
    public String toString() {
        return getTip() + " | IBAN: " + iban + " | Sold: " + String.format("%.2f", sold) + " " + moneda + " | Deschis: " + dataDeschiderii;
    }
}
