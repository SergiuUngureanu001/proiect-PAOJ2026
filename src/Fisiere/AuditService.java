package Fisiere;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditService {
    private static final String FILE_PATH = "data/audit.csv";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static AuditService instance;

    private AuditService() {
        try {
            Files.createDirectories(Paths.get(FILE_PATH).getParent());
        } catch (IOException e) {
            System.err.println("Eroare la initializare fisier audit: " + e.getMessage());
        }
    }

    public static AuditService getInstance() {
        if (instance == null) {
            instance = new AuditService();
        }
        return instance;
    }

    public void logActiune(String numeActiune) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(FILE_PATH, true)))) {
            writer.write(numeActiune + ","
                    + LocalDateTime.now().format(FORMATTER) + ","
                    + Thread.currentThread().getName());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Eroare scriere audit: " + e.getMessage());
        }
    }
}
