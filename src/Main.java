import Operatiuni.Card;
import Utilizatori.Angajat;
import Utilizatori.Client;

import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        BancarService service = new BancarService();

        if (service.getClientCount() == 0) {
            primeRulare(service);
        } else {
            rulareUlterioara(service);
        }
    }

    private static void primeRulare(BancarService service) {
        System.out.println("=== Prima rulare: initializare date ===\n");

        System.out.println("=== Inregistrare Clienti ===");
        Client c1 = new Client("Popescu", "Ion", "1900101123456", "Str. Libertatii 10 Bucuresti", "0721000001", "2024-01-15");
        Client c2 = new Client("Ionescu", "Maria", "2850203234567", "Bd. Unirii 5 Cluj", "0722000002", "2024-03-20");
        Client c3 = new Client("Andrei", "Gheorghe", "1780512345678", "Str. Mihai Viteazu 3 Iasi", "0733000003", "2025-01-10");
        service.registreazaClient(c1);
        service.registreazaClient(c2);
        service.registreazaClient(c3);

        System.out.println("\n=== Inregistrare Angajat ===");
        Angajat a1 = new Angajat("Dumitrescu", "Elena", "2900615456789", "Manager", "Sucursala Centrala");
        service.inregistreazaAngajat(a1);

        System.out.println("\n=== Deschidere Conturi ===");
        String iban1 = service.deschideCont(c1.getId(), "curent", "RON");
        String iban2 = service.deschideCont(c2.getId(), "economii", "RON");
        String iban3 = service.deschideCont(c3.getId(), "curent", "EUR");

        System.out.println("\n=== Depuneri Numerar ===");
        service.depuneNumerar(iban1, 5000);
        service.depuneNumerar(iban2, 10000);
        service.depuneNumerar(iban3, 2000);

        System.out.println("\n=== Interogare Solduri ===");
        service.interogheazaSold(iban1);
        service.interogheazaSold(iban2);

        System.out.println("\n=== Retragere Numerar ===");
        service.retrageNumerar(iban1, 1000);
        service.retrageNumerar(iban1, 9999);

        System.out.println("\n=== Transfer Bancar ===");
        service.transferBancar(iban1, iban2, 500);

        System.out.println("\n=== Emitere Card ===");
        Card card1 = service.emiteCard(iban1, "1234");
        service.emiteCard(iban2, "5678");

        System.out.println("\n=== Blocare Card ===");
        if (card1 != null) {
            service.blocheazaCard(card1.getNumarCard());
        }

        System.out.println("\n=== Istoric Tranzactii ===");
        service.istoricTranzactii(iban1, LocalDate.now().minusDays(1), LocalDate.now());

        System.out.println();
        service.raportClienti();

        System.out.println("\n>>> Datele au fost salvate in fisierele CSV din directorul 'data/'.");
        System.out.println(">>> Rulati din nou programul pentru a vedea datele incarcate din fisiere.");
    }

    private static void rulareUlterioara(BancarService service) {
        System.out.println("=== Rulare ulterioara: date incarcate din fisierele CSV ===\n");

        service.raportClienti();

        List<String> ibans = service.getConturiIbans();
        System.out.println("\nConturi existente in sistem: " + ibans);

        if (!ibans.isEmpty()) {
            String primaIban = ibans.get(0);
            System.out.println("\n=== Interogare sold pentru " + primaIban + " ===");
            service.interogheazaSold(primaIban);

            System.out.println("\n=== Depunere suplimentara pe " + primaIban + " ===");
            service.depuneNumerar(primaIban, 200);

            System.out.println("\n=== Istoric tranzactii (ultima saptamana) ===");
            service.istoricTranzactii(primaIban, LocalDate.now().minusDays(7), LocalDate.now());
        }
    }
}
