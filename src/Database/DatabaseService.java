package Database;

import ConturiBancare.ContBancar;
import ConturiBancare.ContCurent;
import ConturiBancare.ContEconomii;
import Operatiuni.Card;
import Operatiuni.Tranzactie;
import Utilizatori.Angajat;
import Utilizatori.Client;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseService {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public void initSchema() {
        String[] ddls = {
            "CREATE TABLE IF NOT EXISTS clienti (id INT PRIMARY KEY, nume VARCHAR(100), prenume VARCHAR(100), cnp VARCHAR(13) UNIQUE, adresa VARCHAR(255), numar_telefon VARCHAR(20), data_inregistrare DATE)",
            "CREATE TABLE IF NOT EXISTS angajati (id INT PRIMARY KEY, nume VARCHAR(100), prenume VARCHAR(100), cnp VARCHAR(13) UNIQUE, functie VARCHAR(100), sucursala VARCHAR(100))",
            "CREATE TABLE IF NOT EXISTS conturi (iban VARCHAR(34) PRIMARY KEY, tip VARCHAR(20), sold DOUBLE DEFAULT 0, moneda VARCHAR(10), data_deschiderii DATE, taxa_administrare DOUBLE DEFAULT 0, limita_overdraft DOUBLE DEFAULT 0, rata_dobanzii DOUBLE DEFAULT 0, client_id INT DEFAULT -1)",
            "CREATE TABLE IF NOT EXISTS carduri (numar_card VARCHAR(20) PRIMARY KEY, data_expirare DATE, pin VARCHAR(10), status VARCHAR(10), iban_cont VARCHAR(34), FOREIGN KEY (iban_cont) REFERENCES conturi(iban))",
            "CREATE TABLE IF NOT EXISTS tranzactii (id_tranzactie INT PRIMARY KEY, iban_sursa VARCHAR(34), iban_destinatie VARCHAR(34), suma DOUBLE, data DATE)",
            "CREATE TABLE IF NOT EXISTS audit (id INT AUTO_INCREMENT PRIMARY KEY, nume_actiune VARCHAR(100), timestamp DATETIME)"
        };
        try (Statement stmt = getConn().createStatement()) {
            for (String ddl : ddls) {
                stmt.execute(ddl);
            }
        } catch (SQLException e) {
            System.err.println("Eroare initializare schema: " + e.getMessage());
        }
        // migrare: adauga client_id daca nu exista deja in tabelul conturi
        try (Statement stmt = getConn().createStatement()) {
            stmt.execute("ALTER TABLE conturi ADD COLUMN client_id INT DEFAULT -1");
        } catch (SQLException ignored) {}
    }

    // -------------------------------------------------------------------------
    // Client
    // -------------------------------------------------------------------------

    public void salveazaClient(Client c) throws SQLException {
        String sql = "INSERT INTO clienti (id, nume, prenume, cnp, adresa, numar_telefon, data_inregistrare) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE adresa=VALUES(adresa), numar_telefon=VALUES(numar_telefon)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, c.getId());
            ps.setString(2, c.getNume());
            ps.setString(3, c.getPrenume());
            ps.setString(4, c.getCnp());
            ps.setString(5, c.getAdresa());
            ps.setString(6, c.getNumarTelefon());
            ps.setDate(7, Date.valueOf(c.getDataInregistrare()));
            ps.executeUpdate();
        }
    }

    public boolean stergeClient(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement(
                "DELETE FROM clienti WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Client> incarcaClienti() throws SQLException {
        List<Client> lista = new ArrayList<>();
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM clienti")) {
            while (rs.next()) {
                lista.add(new Client(
                    rs.getInt("id"),
                    rs.getString("nume"),
                    rs.getString("prenume"),
                    rs.getString("cnp"),
                    rs.getString("adresa"),
                    rs.getString("numar_telefon"),
                    rs.getString("data_inregistrare")
                ));
            }
        }
        return lista;
    }

    // -------------------------------------------------------------------------
    // Angajat
    // -------------------------------------------------------------------------

    public void salveazaAngajat(Angajat a) throws SQLException {
        String sql = "INSERT INTO angajati (id, nume, prenume, cnp, functie, sucursala) " +
                     "VALUES (?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE functie=VALUES(functie), sucursala=VALUES(sucursala)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, a.getId());
            ps.setString(2, a.getNume());
            ps.setString(3, a.getPrenume());
            ps.setString(4, a.getCnp());
            ps.setString(5, a.getFunctie());
            ps.setString(6, a.getSucursala());
            ps.executeUpdate();
        }
    }

    public boolean stergeAngajat(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement(
                "DELETE FROM angajati WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Angajat> incarcaAngajati() throws SQLException {
        List<Angajat> lista = new ArrayList<>();
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM angajati")) {
            while (rs.next()) {
                lista.add(new Angajat(
                    rs.getInt("id"),
                    rs.getString("nume"),
                    rs.getString("prenume"),
                    rs.getString("cnp"),
                    rs.getString("functie"),
                    rs.getString("sucursala")
                ));
            }
        }
        return lista;
    }

    // -------------------------------------------------------------------------
    // ContBancar
    // -------------------------------------------------------------------------

    public void salveazaCont(ContBancar cont) throws SQLException {
        String sql = "INSERT INTO conturi (iban, tip, sold, moneda, data_deschiderii, taxa_administrare, limita_overdraft, rata_dobanzii, client_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE sold=VALUES(sold), client_id=VALUES(client_id)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, cont.getIban());
            ps.setString(2, cont.getTip());
            ps.setDouble(3, cont.getSold());
            ps.setString(4, cont.getMoneda());
            ps.setDate(5, Date.valueOf(cont.getDataDeschiderii()));
            if (cont instanceof ContCurent cc) {
                ps.setDouble(6, cc.getTaxaAdministrare());
                ps.setDouble(7, cc.getLimitaOverdraft());
                ps.setDouble(8, 0);
            } else if (cont instanceof ContEconomii ce) {
                ps.setDouble(6, 0);
                ps.setDouble(7, 0);
                ps.setDouble(8, ce.getRataDobanzii());
            }
            ps.setInt(9, cont.getClientId());
            ps.executeUpdate();
        }
    }

    public void actualizeazaSold(String iban, double sold) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement(
                "UPDATE conturi SET sold=? WHERE iban=?")) {
            ps.setDouble(1, sold);
            ps.setString(2, iban);
            ps.executeUpdate();
        }
    }

    public boolean stergeCont(String iban) throws SQLException {
        Connection conn = getConn();
        boolean autoCommitInitial = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement psCard = conn.prepareStatement(
                    "DELETE FROM carduri WHERE iban_cont=?")) {
                psCard.setString(1, iban);
                psCard.executeUpdate();
            }
            int afectate;
            try (PreparedStatement psCont = conn.prepareStatement(
                    "DELETE FROM conturi WHERE iban=?")) {
                psCont.setString(1, iban);
                afectate = psCont.executeUpdate();
            }
            conn.commit();
            return afectate > 0;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommitInitial);
        }
    }

    public List<ContBancar> incarcaConturi() throws SQLException {
        List<ContBancar> lista = new ArrayList<>();
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM conturi")) {
            while (rs.next()) {
                String tip   = rs.getString("tip");
                String iban  = rs.getString("iban");
                double sold  = rs.getDouble("sold");
                String moneda = rs.getString("moneda");
                LocalDate data = rs.getDate("data_deschiderii").toLocalDate();
                ContBancar cont;
                if ("ContCurent".equals(tip)) {
                    cont = new ContCurent(iban, sold, moneda, data,
                        rs.getDouble("taxa_administrare"),
                        rs.getDouble("limita_overdraft"));
                } else {
                    cont = new ContEconomii(iban, sold, moneda, data,
                        rs.getDouble("rata_dobanzii"));
                }
                cont.setClientId(rs.getInt("client_id"));
                lista.add(cont);
            }
        }
        return lista;
    }

    // -------------------------------------------------------------------------
    // Card
    // -------------------------------------------------------------------------

    public void salveazaCard(Card card) throws SQLException {
        String sql = "INSERT INTO carduri (numar_card, data_expirare, pin, status, iban_cont) " +
                     "VALUES (?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE status=VALUES(status), pin=VALUES(pin)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, card.getNumarCard());
            ps.setDate(2, Date.valueOf(card.getDataExpirare()));
            ps.setString(3, card.getPin());
            ps.setString(4, card.getStatus().name());
            ps.setString(5, card.getIbanCont());
            ps.executeUpdate();
        }
    }

    public void actualizeazaStatusCard(String numarCard, Card.Status status) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement(
                "UPDATE carduri SET status=? WHERE numar_card=?")) {
            ps.setString(1, status.name());
            ps.setString(2, numarCard);
            ps.executeUpdate();
        }
    }

    public boolean stergeCard(String numarCard) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement(
                "DELETE FROM carduri WHERE numar_card=?")) {
            ps.setString(1, numarCard);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Card> incarcaCarduri() throws SQLException {
        List<Card> lista = new ArrayList<>();
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM carduri")) {
            while (rs.next()) {
                lista.add(new Card(
                    rs.getString("numar_card"),
                    rs.getDate("data_expirare").toLocalDate(),
                    rs.getString("pin"),
                    Card.Status.valueOf(rs.getString("status")),
                    rs.getString("iban_cont")
                ));
            }
        }
        return lista;
    }

    // -------------------------------------------------------------------------
    // Tranzactie
    // -------------------------------------------------------------------------

    public void salveazaTranzactie(Tranzactie t) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement(
                "INSERT INTO tranzactii (id_tranzactie, iban_sursa, iban_destinatie, suma, data) VALUES (?, ?, ?, ?, ?)")) {
            ps.setInt(1, t.getIdTranzactie());
            ps.setString(2, t.getIbanSursa());
            ps.setString(3, t.getIbanDestinatie());
            ps.setDouble(4, t.getSuma());
            ps.setDate(5, Date.valueOf(t.getData()));
            ps.executeUpdate();
        }
    }

    public boolean stergeTranzactie(int idTranzactie) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement(
                "DELETE FROM tranzactii WHERE id_tranzactie=?")) {
            ps.setInt(1, idTranzactie);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Tranzactie> incarcaTranzactii() throws SQLException {
        List<Tranzactie> lista = new ArrayList<>();
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM tranzactii")) {
            while (rs.next()) {
                lista.add(new Tranzactie(
                    rs.getInt("id_tranzactie"),
                    rs.getString("iban_sursa"),
                    rs.getString("iban_destinatie"),
                    rs.getDouble("suma"),
                    rs.getDate("data").toLocalDate()
                ));
            }
        }
        return lista;
    }

    // -------------------------------------------------------------------------
    // Audit
    // -------------------------------------------------------------------------

    public void logActiune(String numeActiune) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement(
                "INSERT INTO audit (nume_actiune, timestamp) VALUES (?, ?)")) {
            ps.setString(1, numeActiune);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
    }

    // -------------------------------------------------------------------------
    // Interogari pentru restaurarea contoarelor dupa restart
    // -------------------------------------------------------------------------

    public int getMaxUtilizatorId() throws SQLException {
        int maxClient = -1, maxAngajat = -1;
        try (Statement stmt = getConn().createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT COALESCE(MAX(id), -1) FROM clienti");
            if (rs.next()) maxClient = rs.getInt(1);
            rs = stmt.executeQuery("SELECT COALESCE(MAX(id), -1) FROM angajati");
            if (rs.next()) maxAngajat = rs.getInt(1);
        }
        return Math.max(maxClient, maxAngajat);
    }

    // IBAN format: RO49BANK + 16 cifre -> SUBSTRING(iban, 9) in MySQL (1-based)
    public int getMaxIbanNum() throws SQLException {
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(iban, 9) AS UNSIGNED)), 0) FROM conturi")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Numar card: 4000000000 + 6 cifre -> SUBSTRING(numar_card, 11)
    public int getMaxCardNum() throws SQLException {
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(numar_card, 11) AS UNSIGNED)), 0) FROM carduri")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int getMaxTranzactieId() throws SQLException {
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(
                "SELECT COALESCE(MAX(id_tranzactie), -1) FROM tranzactii")) {
            return rs.next() ? rs.getInt(1) : -1;
        }
    }
}
