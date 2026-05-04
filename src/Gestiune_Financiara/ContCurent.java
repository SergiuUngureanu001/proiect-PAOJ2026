package Gestiune_Financiara;

public class ContCurent extends ContBancar {

    private int taxaAdministrare;
    private int limitaOverdraft;

    public ContCurent(String IBAN, int sold, String monoda, String dataDeschidere, int  taxaAdministrare, int limitaOverdraft) {
        super(IBAN, sold, monoda, dataDeschidere);
        this.taxaAdministrare = taxaAdministrare;
        this.limitaOverdraft = limitaOverdraft;
    }
}
