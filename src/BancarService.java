import ConturiBancare.ContBancar;
import ConturiBancare.ContCurent;
import ConturiBancare.ContEconomii;
import Fisiere.AuditService;
import Fisiere.CsvService;
import Operatiuni.Card;
import Operatiuni.Tranzactie;
import Utilizatori.Angajat;
import Utilizatori.Client;
import Utilizatori.Utilizator;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class BancarService {
    private final TreeSet<Client> clienti = new TreeSet<>();
    private final HashMap<Integer, Client> clientiPeId = new HashMap<>();
    private final List<Angajat> angajati = new ArrayList<>();
    private final HashMap<String, ContBancar> conturi = new HashMap<>();
    private final ArrayList<Tranzactie> tranzactii = new ArrayList<>();
    private final HashMap<String, Card> carduri = new HashMap<>();
    private static int ibanCounter = 0;

    private final AuditService audit = AuditService.getInstance();
    private final CsvService<Client> csvClienti;
    private final CsvService<Angajat> csvAngajati;
    private final CsvService<ContBancar> csvConturi;
    private final CsvService<Card> csvCarduri;
    private final CsvService<Tranzactie> csvTranzactii;

    public BancarService() {
        csvClienti    = new CsvService<>("data/clienti.csv",    Client::toCsv,    Client::fromCsv);
        csvAngajati   = new CsvService<>("data/angajati.csv",   Angajat::toCsv,   Angajat::fromCsv);
        csvConturi    = new CsvService<>("data/conturi.csv",    ContBancar::toCsv, ContBancar::fromCsv);
        csvCarduri    = new CsvService<>("data/carduri.csv",    Card::toCsv,      Card::fromCsv);
        csvTranzactii = new CsvService<>("data/tranzactii.csv", Tranzactie::toCsv, Tranzactie::fromCsv);
        incarcaDate();
    }

    private void incarcaDate() {
        try {
            List<Client> clientiIncarcati = csvClienti.citesteDinFisier();
            int maxId = -1;
            for (Client c : clientiIncarcati) {
                clienti.add(c);
                clientiPeId.put(c.getId(), c);
                if (c.getId() > maxId) maxId = c.getId();
            }

            List<Angajat> angajatiIncarcati = csvAngajati.citesteDinFisier();
            for (Angajat a : angajatiIncarcati) {
                angajati.add(a);
                if (a.getId() > maxId) maxId = a.getId();
            }
            Utilizator.setIdGenerator(maxId + 1);

            List<ContBancar> conturiIncarcate = csvConturi.citesteDinFisier();
            int maxIban = 0;
            for (ContBancar c : conturiIncarcate) {
                conturi.put(c.getIban(), c);
                int num = Integer.parseInt(c.getIban().substring(8));
                if (num > maxIban) maxIban = num;
            }
            ibanCounter = maxIban;

            List<Card> carduriIncarcate = csvCarduri.citesteDinFisier();
            int maxCard = 0;
            for (Card c : carduriIncarcate) {
                carduri.put(c.getNumarCard(), c);
                int num = Integer.parseInt(c.getNumarCard().substring(10));
                if (num > maxCard) maxCard = num;
            }
            Card.setCounter(maxCard);

            List<Tranzactie> tranzactiiIncarcate = csvTranzactii.citesteDinFisier();
            int maxTrz = -1;
            for (Tranzactie t : tranzactiiIncarcate) {
                tranzactii.add(t);
                if (t.getIdTranzactie() > maxTrz) maxTrz = t.getIdTranzactie();
            }
            Tranzactie.setIdGenerator(maxTrz + 1);

            int total = clientiIncarcati.size() + angajatiIncarcati.size()
                    + conturiIncarcate.size() + carduriIncarcate.size() + tranzactiiIncarcate.size();
            if (total > 0) {
                System.out.println("Date incarcate din CSV: " + clientiIncarcati.size() + " clienti, "
                        + angajatiIncarcati.size() + " angajati, " + conturiIncarcate.size() + " conturi, "
                        + carduriIncarcate.size() + " carduri, " + tranzactiiIncarcate.size() + " tranzactii.");
            }
        } catch (IOException e) {
            System.err.println("Eroare la incarcarea datelor: " + e.getMessage());
        }
    }

    private void salveazaClienti() {
        try { csvClienti.scrieInFisier(clienti); }
        catch (IOException e) { System.err.println("Eroare salvare clienti: " + e.getMessage()); }
    }

    private void salveazaAngajati() {
        try { csvAngajati.scrieInFisier(angajati); }
        catch (IOException e) { System.err.println("Eroare salvare angajati: " + e.getMessage()); }
    }

    private void salveazaConturi() {
        try { csvConturi.scrieInFisier(conturi.values()); }
        catch (IOException e) { System.err.println("Eroare salvare conturi: " + e.getMessage()); }
    }

    private void salveazaCarduri() {
        try { csvCarduri.scrieInFisier(carduri.values()); }
        catch (IOException e) { System.err.println("Eroare salvare carduri: " + e.getMessage()); }
    }

    private void salveazaTranzactii() {
        try { csvTranzactii.scrieInFisier(tranzactii); }
        catch (IOException e) { System.err.println("Eroare salvare tranzactii: " + e.getMessage()); }
    }

    public int getClientCount() { return clienti.size(); }
    public List<String> getConturiIbans() { return new ArrayList<>(conturi.keySet()); }

    // 0. Inregistrare Angajat
    public void inregistreazaAngajat(Angajat angajat) {
        angajati.add(angajat);
        salveazaAngajati();
        audit.logActiune("inregistrare_angajat");
        System.out.println("Angajat inregistrat: " + angajat);
    }

    // 1. Inregistrare Client
    public void registreazaClient(Client client) {
        for (Client c : clienti) {
            if (c.getCnp().equals(client.getCnp())) {
                System.out.println("Eroare: Client cu CNP " + client.getCnp() + " exista deja.");
                return;
            }
        }
        clienti.add(client);
        clientiPeId.put(client.getId(), client);
        salveazaClienti();
        audit.logActiune("inregistrare_client");
        System.out.println("Client inregistrat: " + client);
    }

    // 2. Deschidere Cont
    public String deschideCont(int clientId, String tipCont, String moneda) {
        if (!clientiPeId.containsKey(clientId)) {
            System.out.println("Eroare: Client cu ID " + clientId + " nu exista.");
            return null;
        }
        String iban = genereazaIBAN();
        ContBancar cont;
        if (tipCont.equalsIgnoreCase("curent")) {
            cont = new ContCurent(iban, 0, moneda, 10, 500);
        } else {
            cont = new ContEconomii(iban, 0, moneda, 3.5);
        }
        conturi.put(iban, cont);
        salveazaConturi();
        audit.logActiune("deschidere_cont");
        System.out.println("Cont deschis: " + cont);
        return iban;
    }

    // 3. Interogare Sold
    public double interogheazaSold(String iban) {
        ContBancar cont = conturi.get(iban);
        if (cont == null) {
            System.out.println("Eroare: Contul " + iban + " nu exista.");
            return -1;
        }
        audit.logActiune("interogare_sold");
        System.out.println("Sold " + iban + ": " + String.format("%.2f", cont.getSold()) + " " + cont.getMoneda());
        return cont.getSold();
    }

    // 4. Depunere Numerar
    public void depuneNumerar(String iban, double suma) {
        ContBancar cont = conturi.get(iban);
        if (cont == null) {
            System.out.println("Eroare: Contul " + iban + " nu exista.");
            return;
        }
        cont.setSold(cont.getSold() + suma);
        Tranzactie t = new Tranzactie("NUMERAR", iban, suma);
        tranzactii.add(t);
        salveazaConturi();
        salveazaTranzactii();
        audit.logActiune("depunere_numerar");
        System.out.println("Depunere efectuata: " + t);
    }

    // 5. Retragere Numerar
    public void retrageNumerar(String iban, double suma) {
        ContBancar cont = conturi.get(iban);
        if (cont == null) {
            System.out.println("Eroare: Contul " + iban + " nu exista.");
            return;
        }
        double limitaOverdraft = 0;
        if (cont instanceof ContCurent) {
            limitaOverdraft = ((ContCurent) cont).getLimitaOverdraft();
        }
        if (cont.getSold() + limitaOverdraft < suma) {
            System.out.println("Eroare: Fonduri insuficiente pentru retragere din " + iban + ".");
            return;
        }
        cont.setSold(cont.getSold() - suma);
        Tranzactie t = new Tranzactie(iban, "NUMERAR", suma);
        tranzactii.add(t);
        salveazaConturi();
        salveazaTranzactii();
        audit.logActiune("retragere_numerar");
        System.out.println("Retragere efectuata: " + t);
    }

    // 6. Transfer Bancar
    public void transferBancar(String ibanSursa, String ibanDestinatie, double suma) {
        ContBancar sursa = conturi.get(ibanSursa);
        ContBancar destinatie = conturi.get(ibanDestinatie);
        if (sursa == null) {
            System.out.println("Eroare: Contul sursa " + ibanSursa + " nu exista.");
            return;
        }
        if (destinatie == null) {
            System.out.println("Eroare: Contul destinatie " + ibanDestinatie + " nu exista.");
            return;
        }
        double limitaOverdraft = 0;
        if (sursa instanceof ContCurent) {
            limitaOverdraft = ((ContCurent) sursa).getLimitaOverdraft();
        }
        if (sursa.getSold() + limitaOverdraft < suma) {
            System.out.println("Eroare: Fonduri insuficiente pentru transfer din " + ibanSursa + ".");
            return;
        }
        sursa.setSold(sursa.getSold() - suma);
        destinatie.setSold(destinatie.getSold() + suma);
        Tranzactie t = new Tranzactie(ibanSursa, ibanDestinatie, suma);
        tranzactii.add(t);
        salveazaConturi();
        salveazaTranzactii();
        audit.logActiune("transfer_bancar");
        System.out.println("Transfer efectuat: " + t);
    }

    // 7. Emitere Card
    public Card emiteCard(String iban, String pin) {
        ContBancar cont = conturi.get(iban);
        if (cont == null) {
            System.out.println("Eroare: Contul " + iban + " nu exista.");
            return null;
        }
        if (!(cont instanceof ContCurent)) {
            System.out.println("Eroare: Cardurile pot fi emise doar pentru ContCurent.");
            return null;
        }
        Card card = new Card(pin, iban);
        carduri.put(card.getNumarCard(), card);
        salveazaCarduri();
        audit.logActiune("emitere_card");
        System.out.println("Card emis: " + card);
        return card;
    }

    // 8. Blocare Card
    public void blocheazaCard(String numarCard) {
        Card card = carduri.get(numarCard);
        if (card == null) {
            System.out.println("Eroare: Cardul " + numarCard + " nu exista.");
            return;
        }
        card.setStatus(Card.Status.BLOCAT);
        salveazaCarduri();
        audit.logActiune("blocare_card");
        System.out.println("Card blocat: " + card);
    }

    // 9. Istoric Tranzactii
    public List<Tranzactie> istoricTranzactii(String iban, LocalDate start, LocalDate end) {
        List<Tranzactie> rezultat = new ArrayList<>();
        for (Tranzactie t : tranzactii) {
            boolean implica = t.getIbanSursa().equals(iban) || t.getIbanDestinatie().equals(iban);
            boolean inInterval = !t.getData().isBefore(start) && !t.getData().isAfter(end);
            if (implica && inInterval) {
                rezultat.add(t);
            }
        }
        audit.logActiune("interogare_istoric_tranzactii");
        System.out.println("Istoric tranzactii pentru " + iban + " (" + start + " - " + end + "):");
        rezultat.forEach(System.out::println);
        return rezultat;
    }

    // 10. Raport Clienti
    public void raportClienti() {
        audit.logActiune("raport_clienti");
        System.out.println("=== Raport Clienti (ordine alfabetica) ===");
        clienti.forEach(System.out::println);
    }

    private String genereazaIBAN() {
        return String.format("RO49BANK%016d", ++ibanCounter);
    }
}
