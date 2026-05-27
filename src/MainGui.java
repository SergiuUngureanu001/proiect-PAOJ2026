import ConturiBancare.ContBancar;
import Utilizatori.Client;

import javax.swing.*;
import java.awt.*;
import java.io.OutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class MainGui {
    private static BancarService service;
    private static JTextArea log;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainGui::start);
    }

    private static void start() {
        log = new JTextArea(12, 60);
        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        redirectStdOut();

        service = new BancarService();

        JFrame frame = new JFrame("Sistem Bancar");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 650);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Clienti", clientiTab());
        tabs.addTab("Operatiuni Conturi", conturiTab());
        tabs.addTab("Carduri", carduriTab());
        tabs.addTab("Statistici Sistem Bancar", statistici());

        frame.add(tabs, BorderLayout.CENTER);
        frame.add(new JScrollPane(log), BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    // ---------- Ecran 1: Clienti ----------
    private static JPanel clientiTab() {
        JTextField tfNume = new JTextField(15);
        JTextField tfPrenume = new JTextField(15);
        JTextField tfCnp = new JTextField(13);
        JTextField tfAdresa = new JTextField(20);
        JTextField tfTel = new JTextField(10);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        addRow(form, g, 0, "Nume:", tfNume);
        addRow(form, g, 1, "Prenume:", tfPrenume);
        addRow(form, g, 2, "CNP:", tfCnp);
        addRow(form, g, 3, "Adresa:", tfAdresa);
        addRow(form, g, 4, "Telefon:", tfTel);

        JButton btnAdd = new JButton("Inregistrare Client");
        JButton btnList = new JButton("Raport Clienti");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btns.add(btnAdd);
        btns.add(btnList);
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2;
        form.add(btns, g);

        btnAdd.addActionListener(e -> {
            String nume = tfNume.getText().trim();
            String prenume = tfPrenume.getText().trim();
            String cnp = tfCnp.getText().trim();
            if (nume.isEmpty() || prenume.isEmpty() || cnp.isEmpty()) {
                msg("Nume, Prenume si CNP sunt obligatorii.");
                return;
            }
            service.registreazaClient(new Client(
                    nume, prenume, cnp,
                    tfAdresa.getText().trim(), tfTel.getText().trim(),
                    LocalDate.now().toString()));
            tfNume.setText(""); tfPrenume.setText(""); tfCnp.setText("");
            tfAdresa.setText(""); tfTel.setText("");
        });
        btnList.addActionListener(e -> service.raportClienti());

        JPanel outer = new JPanel(new BorderLayout());
        outer.add(form, BorderLayout.CENTER);
        outer.add(sectiuneStergereClient(), BorderLayout.SOUTH);
        return outer;
    }

    private static JPanel sectiuneStergereClient() {
        JTextField tfId = new JTextField(5);
        JButton btn = new JButton("Sterge Client");
        JPanel p = sectiune("Sterge Client");
        p.add(new JLabel("Client ID:")); p.add(tfId);
        p.add(btn);
        btn.addActionListener(e -> {
            try {
                service.stergeClient(Integer.parseInt(tfId.getText().trim()));
                tfId.setText("");
            } catch (NumberFormatException ex) { msg("ID invalid"); }
        });
        return p;
    }

    // ---------- Ecran 2: Operatiuni Conturi ----------
    private static JPanel conturiTab() {
        JPanel p = new JPanel(new GridLayout(0, 1, 5, 5));
        p.add(sectiuneDeschidereCont());
        p.add(sectiuneIban("Depunere", "Depune",
                (iban, suma) -> service.depuneNumerar(iban, suma)));
        p.add(sectiuneIban("Retragere", "Retrage",
                (iban, suma) -> service.retrageNumerar(iban, suma)));
        p.add(sectiuneTransfer());
        p.add(sectiuneSold());
        p.add(sectiuneInchidereCont());
        return p;
    }

    private static JPanel sectiuneInchidereCont() {
        JTextField tfIban = new JTextField(20);
        JButton btn = new JButton("Inchide Cont");
        JPanel p = sectiune("Inchide Cont");
        p.add(new JLabel("IBAN:")); p.add(tfIban);
        p.add(btn);
        btn.addActionListener(e -> {
            service.inchideCont(tfIban.getText().trim());
            tfIban.setText("");
        });
        return p;
    }


    private static JPanel sectiuneDeschidereCont() {
        JTextField tfId = new JTextField(5);
        JComboBox<String> cbTip = new JComboBox<>(new String[]{"curent", "economii"});
        JButton btn = new JButton("Deschide");
        JPanel p = sectiune("Deschidere Cont");
        p.add(new JLabel("Client ID:")); p.add(tfId);
        p.add(new JLabel("Tip:")); p.add(cbTip);
        p.add(btn);
        btn.addActionListener(e -> {
            try {
                service.deschideCont(Integer.parseInt(tfId.getText().trim()),
                        (String) cbTip.getSelectedItem(), "RON");
            } catch (NumberFormatException ex) { msg("ID invalid"); }
        });
        return p;
    }

    private static JPanel sectiuneIban(String titlu, String labelBtn, IbanSumaAction action) {
        JTextField tfIban = new JTextField(20);
        JTextField tfSuma = new JTextField(8);
        JButton btn = new JButton(labelBtn);
        JPanel p = sectiune(titlu);
        p.add(new JLabel("IBAN:")); p.add(tfIban);
        p.add(new JLabel("Suma:")); p.add(tfSuma);
        p.add(btn);
        btn.addActionListener(e -> {
            try {
                action.run(tfIban.getText().trim(), Double.parseDouble(tfSuma.getText().trim()));
            } catch (NumberFormatException ex) { msg("Suma invalida"); }
        });
        return p;
    }

    private static JPanel sectiuneTransfer() {
        JTextField tfSursa = new JTextField(16);
        JTextField tfDest = new JTextField(16);
        JTextField tfSuma = new JTextField(8);
        JButton btn = new JButton("Transfera");
        JPanel p = sectiune("Transfer Bancar");
        p.add(new JLabel("Sursa:")); p.add(tfSursa);
        p.add(new JLabel("Dest:")); p.add(tfDest);
        p.add(new JLabel("Suma:")); p.add(tfSuma);
        p.add(btn);
        btn.addActionListener(e -> {
            try {
                service.transferBancar(tfSursa.getText().trim(), tfDest.getText().trim(),
                        Double.parseDouble(tfSuma.getText().trim()));
            } catch (NumberFormatException ex) { msg("Suma invalida"); }
        });
        return p;
    }

    private static JPanel sectiuneSold() {
        JTextField tfIban = new JTextField(20);
        JButton btn = new JButton("Vezi sold");
        JPanel p = sectiune("Interogare Sold");
        p.add(new JLabel("IBAN:")); p.add(tfIban);
        p.add(btn);
        btn.addActionListener(e -> service.interogheazaSold(tfIban.getText().trim()));
        return p;
    }

    // ---------- Ecran 3: Carduri ----------
    private static JPanel carduriTab() {
        JPanel p = new JPanel(new GridLayout(0, 1, 5, 5));
        p.add(sectiuneEmitereCard());
        p.add(sectiuneNumarCard("Blocare Card", "Blocheaza", numar -> service.blocheazaCard(numar)));
        p.add(sectiuneNumarCard("Sterge Card", "Sterge", numar -> service.stergeCard(numar)));
        return p;
    }

    private static JPanel sectiuneEmitereCard() {
        JTextField tfIban = new JTextField(20);
        JTextField tfPin = new JTextField(4);
        JButton btn = new JButton("Emite Card");
        JPanel p = sectiune("Emitere Card");
        p.add(new JLabel("IBAN:")); p.add(tfIban);
        p.add(new JLabel("PIN:")); p.add(tfPin);
        p.add(btn);
        btn.addActionListener(e -> {
            service.emiteCard(tfIban.getText().trim(), tfPin.getText().trim());
            tfIban.setText(""); tfPin.setText("");
        });
        return p;
    }

    private static JPanel sectiuneNumarCard(String titlu, String labelBtn, NumarCardAction action) {
        JTextField tfNumar = new JTextField(16);
        JButton btn = new JButton(labelBtn);
        JPanel p = sectiune(titlu);
        p.add(new JLabel("Numar card:")); p.add(tfNumar);
        p.add(btn);
        btn.addActionListener(e -> {
            action.run(tfNumar.getText().trim());
            tfNumar.setText("");
        });
        return p;
    }

    private static JPanel statistici() {
        JPanel p = new JPanel(new GridLayout(0, 1, 5, 5));
        p.add(sectiuneSortareConturiData());
        p.add(sectiuneSortareConturiSold());
        p.add(sectiuneSoldTotalPerClient());
        p.add(sectiuneCelMaiBogatClient());
        return p;
    }

    private static JPanel sectiuneSortareConturiData() {
        JComboBox<String> cbOrdine = new JComboBox<>(new String[]{"Crescator", "Descrescator"});
        JButton btn = new JButton("Sorteaza");
        JPanel p = sectiune("Sortare Conturi dupa Data Deschiderii");
        p.add(new JLabel("Ordine:"));
        p.add(cbOrdine);
        p.add(btn);
        btn.addActionListener(e -> {
            boolean asc = cbOrdine.getSelectedIndex() == 0;
            List<ContBancar> lista = service.conturiSortateDupaData(asc);
            System.out.println("=== Conturi sortate dupa data deschiderii (" + (asc ? "crescator" : "descrescator") + ") ===");
            if (lista.isEmpty()) {
                System.out.println("  Nu exista conturi inregistrate.");
            } else {
                lista.forEach(System.out::println);
            }
        });
        return p;
    }

    private static JPanel sectiuneSortareConturiSold() {
        JComboBox<String> cbOrdine = new JComboBox<>(new String[]{"Crescator", "Descrescator"});
        JButton btn = new JButton("Sorteaza");
        JPanel p = sectiune("Sortare Conturi dupa Sold");
        p.add(new JLabel("Ordine:"));
        p.add(cbOrdine);
        p.add(btn);
        btn.addActionListener(e -> {
            boolean asc = cbOrdine.getSelectedIndex() == 0;
            List<ContBancar> lista = service.conturiSortateDupaSold(asc);
            System.out.println("=== Conturi sortate dupa sold (" + (asc ? "crescator" : "descrescator") + ") ===");
            if (lista.isEmpty()) {
                System.out.println("  Nu exista conturi inregistrate.");
            } else {
                lista.forEach(System.out::println);
            }
        });
        return p;
    }

    private static JPanel sectiuneSoldTotalPerClient() {
        JButton btn = new JButton("Calculeaza");
        JPanel p = sectiune("Sold Total Cumulat per Client");
        p.add(btn);
        btn.addActionListener(e -> {
            Map<Client, Double> solduri = service.soldTotalPerClient();
            System.out.println("=== Sold total per client ===");
            if (solduri.isEmpty()) {
                System.out.println("  Nu exista clienti inregistrati.");
            } else {
                solduri.forEach((client, total) ->
                    System.out.printf("  %s %s (ID=%d) -> Total: %.2f%n",
                        client.getNume(), client.getPrenume(), client.getId(), total));
            }
        });
        return p;
    }

    private static JPanel sectiuneCelMaiBogatClient() {
        JButton btn = new JButton("Gaseste Cel Mai Bogat Client");
        JPanel p = sectiune("Cel Mai Bogat Client");
        p.add(btn);
        btn.addActionListener(e -> {
            Map.Entry<Client, Double> castigator = service.celMaiBogatClient();
            if (castigator == null) {
                System.out.println("Nu exista clienti cu conturi inregistrate.");
            } else {
                Client c = castigator.getKey();
                System.out.printf("=== Cel mai bogat client ===%n  %s %s (ID=%d, CNP=%s) | Sold total: %.2f%n",
                    c.getNume(), c.getPrenume(), c.getId(), c.getCnp(), castigator.getValue());
            }
        });
        return p;
    }

    // ---------- helpers ----------
    private static JPanel sectiune(String titlu) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBorder(BorderFactory.createTitledBorder(titlu));
        return p;
    }

    private static void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 1;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.gridy = row;
        p.add(field, g);
    }

    private static void msg(String text) {
        JOptionPane.showMessageDialog(null, text, "Eroare", JOptionPane.ERROR_MESSAGE);
    }

    private static void redirectStdOut() {
        PrintStream ps = new PrintStream(new OutputStream() {
            @Override
            public void write(int b) {
                SwingUtilities.invokeLater(() -> {
                    log.append(String.valueOf((char) b));
                    log.setCaretPosition(log.getDocument().getLength());
                });
            }
        }, true);
        System.setOut(ps);
        System.setErr(ps);
    }

    @FunctionalInterface
    private interface IbanSumaAction {
        void run(String iban, double suma);
    }

    @FunctionalInterface
    private interface NumarCardAction {
        void run(String numarCard);
    }
}
