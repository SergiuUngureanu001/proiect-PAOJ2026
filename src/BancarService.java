import ConturiBancare.ContBancar;
import ConturiBancare.ContCurent;
import ConturiBancare.ContEconomii;
import Operatiuni.Card;
import Operatiuni.Tranzactie;
import Utilizatori.Client;

import java.time.LocalDate;
import java.util.*;

public class BancarService {
    private final TreeSet<Client> clienti = new TreeSet<>();
    private final HashMap<Integer, Client> clientiPeId = new HashMap<>();
    private final HashMap<String, ContBancar> conturi = new HashMap<>();
    private final ArrayList<Tranzactie> tranzactii = new ArrayList<>();
    private final HashMap<String, Card> carduri = new HashMap<>();
    private static int ibanCounter = 0;

    private String genereazaIBAN() {
        return String.format("RO49BANK%016d", ++ibanCounter);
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
        System.out.println("Istoric tranzactii pentru " + iban + " (" + start + " - " + end + "):");
        rezultat.forEach(System.out::println);
        return rezultat;
    }

    // 10. Raport Clienti
    public void raportClienti() {
        System.out.println("=== Raport Clienti (ordine alfabetica) ===");
        clienti.forEach(System.out::println);
    }
}
