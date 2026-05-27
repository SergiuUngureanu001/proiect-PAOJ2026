import ConturiBancare.ContBancar;
import ConturiBancare.ContCurent;
import ConturiBancare.ContEconomii;
import Database.DatabaseService;
import Fisiere.AuditService;
import Operatiuni.Card;
import Operatiuni.Tranzactie;
import Utilizatori.Angajat;
import Utilizatori.Client;
import Utilizatori.Utilizator;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class BancarService {
    private final TreeSet<Client> clienti = new TreeSet<>();
    private final HashMap<Integer, Client> clientiPeId = new HashMap<>();
    private final List<Angajat> angajati = new ArrayList<>();
    private final HashMap<String, ContBancar> conturi = new HashMap<>();
    private final ArrayList<Tranzactie> tranzactii = new ArrayList<>();
    private final HashMap<String, Card> carduri = new HashMap<>();
    private static int ibanCounter = 0;

    private final DatabaseService db;
    private final AuditService audit = AuditService.getInstance();

    public BancarService() {
        db = new DatabaseService();
        db.initSchema();
        incarcaDate();
    }

    private void incarcaDate() {
        try {
            List<Client> clientiIncarcati = db.incarcaClienti();
            int maxId = -1;
            for (Client c : clientiIncarcati) {
                clienti.add(c);
                clientiPeId.put(c.getId(), c);
                if (c.getId() > maxId) maxId = c.getId();
            }

            List<Angajat> angajatiIncarcati = db.incarcaAngajati();
            for (Angajat a : angajatiIncarcati) {
                angajati.add(a);
                if (a.getId() > maxId) maxId = a.getId();
            }
            Utilizator.setIdGenerator(maxId + 1);

            List<ContBancar> conturiIncarcate = db.incarcaConturi();
            for (ContBancar c : conturiIncarcate) {
                conturi.put(c.getIban(), c);
            }
            ibanCounter = db.getMaxIbanNum();

            List<Card> carduriIncarcate = db.incarcaCarduri();
            for (Card c : carduriIncarcate) {
                carduri.put(c.getNumarCard(), c);
            }
            Card.setCounter(db.getMaxCardNum());

            List<Tranzactie> tranzactiiIncarcate = db.incarcaTranzactii();
            for (Tranzactie t : tranzactiiIncarcate) {
                tranzactii.add(t);
            }
            Tranzactie.setIdGenerator(db.getMaxTranzactieId() + 1);

            int total = clientiIncarcati.size() + angajatiIncarcati.size()
                    + conturiIncarcate.size() + carduriIncarcate.size() + tranzactiiIncarcate.size();
            if (total > 0) {
                System.out.println("Date incarcate din baza de date: "
                        + clientiIncarcati.size() + " clienti, "
                        + angajatiIncarcati.size() + " angajati, "
                        + conturiIncarcate.size() + " conturi, "
                        + carduriIncarcate.size() + " carduri, "
                        + tranzactiiIncarcate.size() + " tranzactii.");
            }
        } catch (SQLException e) {
            System.err.println("Eroare la incarcarea datelor din baza de date: " + e.getMessage());
        }
    }

    public int getClientCount() { return clienti.size(); }
    public List<String> getConturiIbans() { return new ArrayList<>(conturi.keySet()); }

    // 0. Inregistrare Angajat
    public void inregistreazaAngajat(Angajat angajat) {
        angajati.add(angajat);
        try {
            db.salveazaAngajat(angajat);
            db.logActiune("inregistrare_angajat");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
        }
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
        try {
            db.salveazaClient(client);
            db.logActiune("inregistrare_client");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
        }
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
        cont.setClientId(clientId);
        conturi.put(iban, cont);
        try {
            db.salveazaCont(cont);
            db.logActiune("deschidere_cont");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
        }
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
        try {
            db.logActiune("interogare_sold");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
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
        try {
            db.actualizeazaSold(iban, cont.getSold());
            db.salveazaTranzactie(t);
            db.logActiune("depunere_numerar");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
        }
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
        try {
            db.actualizeazaSold(iban, cont.getSold());
            db.salveazaTranzactie(t);
            db.logActiune("retragere_numerar");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
        }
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
        try {
            db.actualizeazaSold(ibanSursa, sursa.getSold());
            db.actualizeazaSold(ibanDestinatie, destinatie.getSold());
            db.salveazaTranzactie(t);
            db.logActiune("transfer_bancar");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
        }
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
        try {
            db.salveazaCard(card);
            db.logActiune("emitere_card");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
        }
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
        try {
            db.actualizeazaStatusCard(numarCard, Card.Status.BLOCAT);
            db.logActiune("blocare_card");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
        }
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
        try {
            db.logActiune("interogare_istoric_tranzactii");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
        }
        audit.logActiune("interogare_istoric_tranzactii");
        System.out.println("Istoric tranzactii pentru " + iban + " (" + start + " - " + end + "):");
        rezultat.forEach(System.out::println);
        return rezultat;
    }

    // 10. Stergere Client
    public boolean stergeClient(int clientId) {
        Client client = clientiPeId.get(clientId);
        if (client == null) {
            System.out.println("Eroare: Client cu ID " + clientId + " nu exista.");
            return false;
        }
        clienti.remove(client);
        clientiPeId.remove(clientId);
        try {
            db.stergeClient(clientId);
            db.logActiune("stergere_client");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
            return false;
        }
        audit.logActiune("stergere_client");
        System.out.println("Client sters: " + client);
        return true;
    }

    // 11. Stergere Angajat
    public boolean stergeAngajat(int angajatId) {
        Angajat gasit = null;
        for (Angajat a : angajati) {
            if (a.getId() == angajatId) { gasit = a; break; }
        }
        if (gasit == null) {
            System.out.println("Eroare: Angajat cu ID " + angajatId + " nu exista.");
            return false;
        }
        angajati.remove(gasit);
        try {
            db.stergeAngajat(angajatId);
            db.logActiune("stergere_angajat");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
            return false;
        }
        audit.logActiune("stergere_angajat");
        System.out.println("Angajat sters: " + gasit);
        return true;
    }

    // 12. Inchidere Cont (sterge si cardurile asociate)
    public boolean inchideCont(String iban) {
        ContBancar cont = conturi.get(iban);
        if (cont == null) {
            System.out.println("Eroare: Contul " + iban + " nu exista.");
            return false;
        }
        carduri.values().removeIf(c -> c.getIbanCont().equals(iban));
        conturi.remove(iban);
        try {
            db.stergeCont(iban);
            db.logActiune("inchidere_cont");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
            return false;
        }
        audit.logActiune("inchidere_cont");
        System.out.println("Cont inchis: " + iban);
        return true;
    }

    // 13. Stergere Card
    public boolean stergeCard(String numarCard) {
        Card card = carduri.remove(numarCard);
        if (card == null) {
            System.out.println("Eroare: Cardul " + numarCard + " nu exista.");
            return false;
        }
        try {
            db.stergeCard(numarCard);
            db.logActiune("stergere_card");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
            return false;
        }
        audit.logActiune("stergere_card");
        System.out.println("Card sters: " + card);
        return true;
    }

    // 14. Raport Clienti
    public void raportClienti() {
        try {
            db.logActiune("raport_clienti");
        } catch (SQLException e) {
            System.err.println("Eroare DB: " + e.getMessage());
        }
        audit.logActiune("raport_clienti");
        System.out.println("=== Raport Clienti (ordine alfabetica) ===");
        clienti.forEach(System.out::println);
    }

    // ---- Statistici ----

    // Returneaza toate conturile sortate după data deschiderii
    public List<ContBancar> conturiSortateDupaData(boolean ascending) {
        List<ContBancar> lista = new ArrayList<>(conturi.values());
        Comparator<ContBancar> cmp = Comparator.comparing(ContBancar::getDataDeschiderii);
        lista.sort(ascending ? cmp : cmp.reversed());
        audit.logActiune("statistici_sortare_data");
        return lista;
    }

    // Returneaza toate conturile sortate după sold
    public List<ContBancar> conturiSortateDupaSold(boolean ascending) {
        List<ContBancar> lista = new ArrayList<>(conturi.values());
        Comparator<ContBancar> cmp = Comparator.comparingDouble(ContBancar::getSold);
        lista.sort(ascending ? cmp : cmp.reversed());
        audit.logActiune("statistici_sortare_sold");
        return lista;
    }

    // Returneaza suma totala a soldurilor pentru fiecare client (client_id -> total).
    public Map<Client, Double> soldTotalPerClient() {
        Map<Client, Double> rezultat = new LinkedHashMap<>();
        for (Client client : clienti) {
            double total = conturi.values().stream()
                    .filter(c -> c.getClientId() == client.getId())
                    .mapToDouble(ContBancar::getSold)
                    .sum();
            rezultat.put(client, total);
        }
        audit.logActiune("statistici_sold_total_per_client");
        return rezultat;
    }

    // Returneaza clientul cu cel mai mare sold total cumulat din toate conturile
    public Map.Entry<Client, Double> celMaiBogatClient() {
        audit.logActiune("statistici_cel_mai_bogat_client");
        return soldTotalPerClient().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
    }

    private String genereazaIBAN() {
        return String.format("RO49BANK%016d", ++ibanCounter);
    }
}
