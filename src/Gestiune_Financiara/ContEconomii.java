package Gestiune_Financiara;

public class ContEconomii extends ContBancar {
    private int rataDobanda;

    public ContEconomii(String IBAN, int sold, String monoda, String dataDeschidere,  int rataDobanda) {
        super(IBAN, sold, monoda, dataDeschidere);
        this.rataDobanda = rataDobanda;
    }
}
