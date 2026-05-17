package ConturiBancare;

public class ContEconomii extends ContBancar {
    private double rataDobanzii;

    public ContEconomii(String iban, double sold, String moneda, double rataDobanzii) {
        super(iban, sold, moneda);
        this.rataDobanzii = rataDobanzii;
    }

    public ContEconomii(String iban, double sold, String moneda, java.time.LocalDate dataDeschiderii, double rataDobanzii) {
        super(iban, sold, moneda, dataDeschiderii);
        this.rataDobanzii = rataDobanzii;
    }

    public double getRataDobanzii() { return rataDobanzii; }
    public void setRataDobanzii(double rataDobanzii) { this.rataDobanzii = rataDobanzii; }

    @Override
    public String getTip() { return "ContEconomii"; }

    @Override
    public String toCsv() {
        return "ContEconomii;" + iban + ";" + sold + ";" + moneda + ";" + dataDeschiderii
                + ";0.0;0.0;" + rataDobanzii;
    }

    @Override
    public String toString() {
        return super.toString() + " | Rata Dobanda: " + rataDobanzii + "%";
    }
}
