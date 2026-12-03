package service;

import model.Branch;
import model.Laptop;
import model.LaptopCondition;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvService {

    private static final String HEADER = "branch_name;capacity;model;brand;condition;year;price;" + "serial_number;processor;graphics_card;ram";

    public void exportBranch(Branch branch, String fileName)
            throws IOException {

        Path path = Path.of(fileName);

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {

            writer.write(HEADER);
            writer.newLine();

            List<Laptop> laptops = branch.getLaptops();

            // Nawet pusty oddział zapisujemy, aby jego nazwa i pojemność
            // również trafiły do pliku.
            if (laptops.isEmpty()) {
                writer.write(csvRow(branch.getBranchName(), String.valueOf(branch.getMaxCapacity()), "", "", "", "", "", "", "", "", ""));
                writer.newLine();
                return;
            }

            for (Laptop laptop : laptops) {
                writer.write(csvRow(
                        branch.getBranchName(),
                        String.valueOf(branch.getMaxCapacity()),
                        laptop.getModel(),
                        laptop.getBrand(),
                        laptop.getCondition().name(),
                        String.valueOf(laptop.getYear()),
                        String.valueOf(laptop.getPrice()),
                        laptop.getSerialNumber(),
                        laptop.getProcessor(),
                        laptop.getGraphicsCard(),
                        String.valueOf(laptop.getRam())
                ));
                writer.newLine();
            }
        }
    }

    public Branch importBranch(String fileName)
            throws IOException {

        Path path = Path.of(fileName);

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {

            String header = reader.readLine();

            if (header == null) {
                throw new IOException("Plik CSV jest pusty.");
            }

            String line = reader.readLine();

            if (line == null) {
                throw new IOException("Plik CSV nie zawiera danych oddziału.");
            }

            List<String> firstRow = parseCsvRow(line);

            if (firstRow.size() != 11) {
                throw new IOException("Nieprawidłowy format wiersza CSV. " + "Oczekiwano 11 kolumn, znaleziono: " + firstRow.size());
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

                if (row.size() != 11) {
                    throw new IOException("Nieprawidłowa liczba kolumn w wierszu: " + line);
                }

                if (!row.get(0).equals(branchName)) {
                    throw new IOException("Plik zawiera dane więcej niż jednego oddziału.");
                }

                addLaptopFromRow(branch, row);
            }

            return branch;
        } catch (NumberFormatException e) {
            throw new IOException("W pliku CSV jest nieprawidłowa liczba, np. rok, cena " + "albo pojemność.", e);
        } catch (IllegalArgumentException e) {
            throw new IOException("Nieprawidłowa wartość w pliku CSV, np. stan laptopa.", e);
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
                row.get(3),
                LaptopCondition.valueOf(row.get(4)),
                Integer.parseInt(row.get(5)),
                Double.parseDouble(row.get(6)),
                row.get(7),
                row.get(8),
                row.get(9),
                Integer.parseInt(row.get(10))
        );

        branch.addLaptop(laptop);
    }

    private String csvRow(String... values) {
        List<String> escapedValues = new ArrayList<>();

        for (String value : values) {
            escapedValues.add(escapeCsv(value == null ? "" : value));
        }

        return String.join(";", escapedValues);
    }

    private String escapeCsv(String value) {
        String escaped = value.replace("\"", "\"\"");

        if (escaped.contains(";") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r")) {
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
                if (insideQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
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
            throw new IOException("Niedomknięty cudzysłów w wierszu CSV.");
        }

        values.add(value.toString());
        return values;
    }
}