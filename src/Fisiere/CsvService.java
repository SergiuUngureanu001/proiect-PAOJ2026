package Fisiere;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;

public class CsvService<T> {
    private final String caleFile;
    private final Function<T, String> serializer;
    private final Function<String, T> deserializer;

    public CsvService(String caleFile, Function<T, String> serializer, Function<String, T> deserializer) {
        this.caleFile = caleFile;
        this.serializer = serializer;
        this.deserializer = deserializer;
        try {
            Path parent = Paths.get(caleFile).getParent();
            if (parent != null) Files.createDirectories(parent);
        } catch (IOException e) {
            System.err.println("Eroare la creare director pentru " + caleFile + ": " + e.getMessage());
        }
    }

    public void scrieInFisier(Collection<T> obiecte) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(caleFile, false)))) {
            for (T obiect : obiecte) {
                writer.write(serializer.apply(obiect));
                writer.newLine();
            }
        }
    }

    public List<T> citesteDinFisier() throws IOException {
        List<T> rezultat = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(caleFile)))) {
            String linie;
            while ((linie = reader.readLine()) != null) {
                linie = linie.trim();
                if (!linie.isEmpty()) {
                    rezultat.add(deserializer.apply(linie));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Fisierul nu exista sau nu este accesibil");
        }
        return rezultat;
    }
}
