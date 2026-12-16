package service;

import model.Branch;
import model.Laptop;
import model.LaptopCondition;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CsvService {

    public void exportBranch(Branch branch, String fileName)
            throws IOException {

        Path path = Path.of(fileName);

        try (BufferedWriter writer =
                     Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {

            List<Field> columns = getCsvFields();
            List<String> headers = new ArrayList<>();

            for (Field field : columns) {
                CsvColumn annotation = field.getAnnotation(CsvColumn.class);
                headers.add(escapeCsv(annotation.header()));
            }

            writer.write(String.join(";", headers));
            writer.newLine();

            List<Laptop> laptops = branch.getLaptops();

            // Pusty oddział też musi mieć wiersz w pliku,
            // żeby zachować jego nazwę i pojemność.
            if (laptops.isEmpty()) {
                writer.write(buildRow(columns, branch, null));
                writer.newLine();
                return;
            }

            for (Laptop laptop : laptops) {
                writer.write(buildRow(columns, branch, laptop));
                writer.newLine();
            }
        }
    }

    public String priceList(List<Branch> branches) {
        List<Field> columns = getCsvFields();
        List<String> headers = new ArrayList<>();
        for (Field field : columns) {
            headers.add(escapeCsv(field.getAnnotation(CsvColumn.class).header()));
        }
        StringBuilder csv = new StringBuilder(String.join(";", headers)).append("\r\n");
        try {
            for (Branch branch : branches) {
                if (branch.getLaptops().isEmpty()) {
                    csv.append(buildRow(columns, branch, null)).append("\r\n");
                }
                for (Laptop laptop : branch.getLaptops()) {
                    csv.append(buildRow(columns, branch, laptop)).append("\r\n");
                }
            }
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        return csv.toString();
    }
    public Branch importBranch(String fileName) throws IOException {
        Path path = Path.of(fileName);

        try (BufferedReader reader =
                     Files.newBufferedReader(path, StandardCharsets.UTF_8)) {

            String header = reader.readLine();

            if (header == null) {
                throw new IOException("Plik CSV jest pusty.");
            }

            String line = reader.readLine();

            if (line == null) {
                throw new IOException(
                        "Plik CSV nie zawiera danych oddziału."
                );
            }

            List<String> firstRow = parseCsvRow(line);

            if (firstRow.size() != 12) {
                throw new IOException(
                        "Nieprawidłowy format CSV. Oczekiwano 12 kolumn, znaleziono: "
                                + firstRow.size()
                );
            }

            String branchName = firstRow.get(0);
            int capacity = Integer.parseInt(firstRow.get(1));

            Branch branch = new Branch(branchName, capacity);
            addLaptopFromRow(branch, firstRow);

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                List<String> row = parseCsvRow(line);

                if (row.size() != 12) {
                    throw new IOException(
                            "Nieprawidłowa liczba kolumn w wierszu: " + line
                    );
                }

                if (!row.get(0).equals(branchName)) {
                    throw new IOException(
                            "Plik zawiera dane więcej niż jednego oddziału."
                    );
                }

                addLaptopFromRow(branch, row);
            }

            return branch;
        } catch (NumberFormatException e) {
            throw new IOException(
                    "W pliku CSV jest nieprawidłowa liczba, np. rok, cena "
                            + "albo pojemność.",
                    e
            );
        } catch (IllegalArgumentException e) {
            throw new IOException(
                    "Nieprawidłowa wartość w pliku CSV, np. stan laptopa.",
                    e
            );
        }
    }

    private void addLaptopFromRow(Branch branch, List<String> row) {
        String model = row.get(2);

        // Pusty model oznacza wiersz oddziału bez laptopa.
        if (model.isBlank()) {
            return;
        }

        Laptop laptop = new Laptop(
                model,
                row.get(3),                       // marka
                LaptopCondition.valueOf(row.get(4)),
                Integer.parseInt(row.get(5)),     // rok
                Double.parseDouble(row.get(6)),   // cena
                row.get(7),                       // numer serwisowy
                row.get(8),                       // procesor
                row.get(9),                       // karta graficzna
                Integer.parseInt(row.get(10))    // RAM
        );

        if (!row.get(11).isBlank()) {
            laptop.setReserved(Boolean.parseBoolean(row.get(11)));
        }

        branch.addLaptop(laptop);
    }

    private List<Field> getCsvFields() {
        List<Field> fields = new ArrayList<>();

        for (Field field : Branch.class.getDeclaredFields()) {
            if (field.isAnnotationPresent(CsvColumn.class)) {
                fields.add(field);
            }
        }

        for (Field field : Laptop.class.getDeclaredFields()) {
            if (field.isAnnotationPresent(CsvColumn.class)) {
                fields.add(field);
            }
        }

        fields.sort(Comparator.comparingInt(
                field -> field.getAnnotation(CsvColumn.class).order()
        ));

        return fields;
    }

    private String buildRow(
            List<Field> fields,
            Branch branch,
            Laptop laptop
    ) throws IOException {
        List<String> values = new ArrayList<>();

        try {
            for (Field field : fields) {
                field.setAccessible(true);

                Object value;

                if (field.getDeclaringClass() == Branch.class) {
                    value = field.get(branch);
                } else {
                    value = laptop == null ? "" : field.get(laptop);
                }

                values.add(
                        escapeCsv(value == null ? "" : value.toString())
                );
            }
        } catch (IllegalAccessException e) {
            throw new IOException(
                    "Nie udało się odczytać pola oznaczonego @CsvColumn.",
                    e
            );
        }

        return String.join(";", values);
    }

    private String escapeCsv(String value) {
        String escaped = value.replace("\"", "\"\"");

        if (escaped.contains(";")
                || escaped.contains("\"")
                || escaped.contains("\n")
                || escaped.contains("\r")) {
            return "\"" + escaped + "\"";
        }

        return escaped;
    }

    private List<String> parseCsvRow(String line) throws IOException {
        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);

            if (current == '"') {
                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (current == ';' && !insideQuotes) {
                values.add(value.toString());
                value.setLength(0);
            } else {
                value.append(current);
            }
        }

        if (insideQuotes) {
            throw new IOException(
                    "Niedomknięty cudzysłów w wierszu CSV."
            );
        }

        values.add(value.toString());
        return values;
    }
}
