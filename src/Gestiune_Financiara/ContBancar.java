package Gestiune_Financiara;

public abstract class ContBancar {
    protected final String IBAN;
    protected int sold;
    protected String monoda;
    protected final String dataDeschidere;

    public ContBancar(String IBAN, int sold, String monoda, String dataDeschidere) {
        this.IBAN = IBAN;
        this.sold = sold;
        this.monoda = monoda;
        this.dataDeschidere = dataDeschidere;
    }


}
