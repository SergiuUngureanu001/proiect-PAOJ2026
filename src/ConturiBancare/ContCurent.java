package ConturiBancare;

public class ContCurent extends ContBancar {
    private double taxaAdministrare;
    private double limitaOverdraft;

    public ContCurent(String iban, double sold, String moneda, double taxaAdministrare, double limitaOverdraft) {
        super(iban, sold, moneda);
        this.taxaAdministrare = taxaAdministrare;
        this.limitaOverdraft = limitaOverdraft;
    }

    public ContCurent(String iban, double sold, String moneda, java.time.LocalDate dataDeschiderii,
                      double taxaAdministrare, double limitaOverdraft) {
        super(iban, sold, moneda, dataDeschiderii);
        this.taxaAdministrare = taxaAdministrare;
        this.limitaOverdraft = limitaOverdraft;
    }

    public double getTaxaAdministrare() { return taxaAdministrare; }
    public void setTaxaAdministrare(double taxaAdministrare) { this.taxaAdministrare = taxaAdministrare; }
    public double getLimitaOverdraft() { return limitaOverdraft; }
    public void setLimitaOverdraft(double limitaOverdraft) { this.limitaOverdraft = limitaOverdraft; }

    @Override
    public String getTip() { return "ContCurent"; }

    @Override
    public String toCsv() {
        return "ContCurent;" + iban + ";" + sold + ";" + moneda + ";" + dataDeschiderii
                + ";" + taxaAdministrare + ";" + limitaOverdraft + ";0.0";
    }

    @Override
    public String toString() {
        return super.toString() + " | Taxa: " + taxaAdministrare + " RON/luna | Overdraft: " + limitaOverdraft;
    }
}
