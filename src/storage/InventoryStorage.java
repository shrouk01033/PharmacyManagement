package storage;

import model.Medicine;
import model.SaleRecord;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class InventoryStorage {
    private final Path medicinesFile = Paths.get("medicines.csv");
    private final Path salesFile = Paths.get("sales.csv");

    public boolean hasSavedData() {
        return Files.exists(medicinesFile);
    }

    private List<String> readLines(Path file) {
        List<String> result = new ArrayList<>();
        if (!Files.exists(file)) {
            return result;
        }
        try {
            for (String line : Files.readAllLines(file)) {
                if (!line.isBlank()) {
                    result.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + file + ": " + e.getMessage());
        }
        return result;
    }

    public List<Medicine> loadMedicines() {
        List<Medicine> result = new ArrayList<>();
        for (String line : readLines(medicinesFile)) {
            try {
                result.add(Medicine.fromCsvLine(line));
            } catch (RuntimeException e) {
                System.out.println("Skipping bad line in " + medicinesFile + ": " + line);
            }
        }
        return result;
    }

    public List<SaleRecord> loadSales() {
        List<SaleRecord> result = new ArrayList<>();
        for (String line : readLines(salesFile)) {
            try {
                result.add(SaleRecord.fromCsvLine(line));
            } catch (RuntimeException e) {
                System.out.println("Skipping bad line in " + salesFile + ": " + line);
            }
        }
        return result;
    }

    private CompletableFuture<Void> writeAsync(Path file, List<String> lines) {
        return CompletableFuture.runAsync(() -> {
            try {
                Files.write(file, lines);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public CompletableFuture<Void> saveAsync(List<String> medicineLines, List<String> saleLines) {
        CompletableFuture<Void> medicinesSaved = writeAsync(medicinesFile, medicineLines);
        CompletableFuture<Void> salesSaved = writeAsync(salesFile, saleLines);
        return CompletableFuture.allOf(medicinesSaved, salesSaved);
    }
}
