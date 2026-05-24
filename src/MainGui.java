import Utilizatori.Client;

import javax.swing.*;
import java.awt.*;
import java.io.OutputStream;
import java.io.PrintStream;
import java.time.LocalDate;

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

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        addRow(p, g, 0, "Nume:", tfNume);
        addRow(p, g, 1, "Prenume:", tfPrenume);
        addRow(p, g, 2, "CNP:", tfCnp);
        addRow(p, g, 3, "Adresa:", tfAdresa);
        addRow(p, g, 4, "Telefon:", tfTel);

        JButton btnAdd = new JButton("Inregistrare Client");
        JButton btnList = new JButton("Raport Clienti");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btns.add(btnAdd);
        btns.add(btnList);
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2;
        p.add(btns, g);

        btnAdd.addActionListener(e -> {
            service.registreazaClient(new Client(
                    tfNume.getText().trim(), tfPrenume.getText().trim(),
                    tfCnp.getText().trim(), tfAdresa.getText().trim(),
                    tfTel.getText().trim(), LocalDate.now().toString()));
            tfNume.setText(""); tfPrenume.setText(""); tfCnp.setText("");
            tfAdresa.setText(""); tfTel.setText("");
        });
        btnList.addActionListener(e -> service.raportClienti());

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
}
