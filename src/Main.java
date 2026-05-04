import Operatiuni.Card;
import Utilizatori.Angajat;
import Utilizatori.Client;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        BancarService service = new BancarService();

        // 1. Creare Clienti
        System.out.println("=== Inregistrare Clienti ===");
        Client c1 = new Client("Popescu", "Ion", "1900101123456", "Str. Libertatii 10, Bucuresti", "0721000001", "2024-01-15");
        Client c2 = new Client("Ionescu", "Maria", "2850203234567", "Bd. Unirii 5, Cluj", "0722000002", "2024-03-20");
        Client c3 = new Client("Andrei", "Gheorghe", "1780512345678", "Str. Mihai Viteazu 3, Iasi", "0733000003", "2025-01-10");
        service.registreazaClient(c1);
        service.registreazaClient(c2);
        service.registreazaClient(c3);

        Angajat a1 = new Angajat("Dumitrescu", "Elena", "2900615456789", "Manager", "Sucursala Centrala");
        System.out.println("Angajat: " + a1);

        // 2. Deschidere Conturi
        System.out.println("\n=== Deschidere Conturi ===");
        String iban1 = service.deschideCont(c1.getId(), "curent", "RON");
        String iban2 = service.deschideCont(c2.getId(), "economii", "RON");
        String iban3 = service.deschideCont(c3.getId(), "curent", "EUR");

        // 3. Depuneri Numerar
        System.out.println("\n=== Depuneri Numerar ===");
        service.depuneNumerar(iban1, 5000);
        service.depuneNumerar(iban2, 10000);
        service.depuneNumerar(iban3, 2000);

        // Interogare Solduri
        System.out.println("\n=== Interogare Solduri ===");
        service.interogheazaSold(iban1);
        service.interogheazaSold(iban2);

        // Retragere
        System.out.println("\n=== Retragere Numerar ===");
        service.retrageNumerar(iban1, 1000);
        service.retrageNumerar(iban1, 9999); // fonduri insuficiente

        // Transfer Bancar
        System.out.println("\n=== Transfer Bancar ===");
        service.transferBancar(iban1, iban2, 500);

        // Emitere si Blocare Card
        System.out.println("\n=== Emitere Card ===");
        Card card1 = service.emiteCard(iban1, "1234");
        service.emiteCard(iban2, "5678"); // eroare - ContEconomii

        System.out.println("\n=== Blocare Card ===");
        if (card1 != null) {
            service.blocheazaCard(card1.getNumarCard());
        }

        // Istoric Tranzactii
        System.out.println("\n=== Istoric Tranzactii ===");
        service.istoricTranzactii(iban1, LocalDate.now().minusDays(1), LocalDate.now());

        // Raport Clienti (ordonat alfabetic)
        System.out.println();
        service.raportClienti();
    }
}
