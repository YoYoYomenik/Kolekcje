package model;

import repository.*;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import service.SerializationService;
import java.io.IOException;
import service.CsvService;
import java.io.IOException;
import service.CsvService;
import service.SerializationService;
import java.io.IOException;


public class StoreManager {
    //private Map<String, Branch> branches;
    private final BranchRepository branchRepository;

    private final SerializationService serializationService = new SerializationService();
    private final CsvService csvService = new CsvService();

    public StoreManager(){
        this.branchRepository = new BranchRepository();
    }

    public Branch addBranch(String name, int capacity){
        Branch branch = new Branch(name, capacity);
        branchRepository.add(branch);
        return branch;
    }

    public void removeBranch(String name) {
        for (Branch branch : branchRepository.findAll()) {
            if (branch.getBranchName().equalsIgnoreCase(name)) {
                branchRepository.delete(branch.getId());
                return;
            }
        }

        System.out.println("Nie znaleziono oddziału: " + name);
    }

    public List<Branch> findEmpty() {
        List<Branch> emptyBranches = new ArrayList<>();

        for (Branch branch : branchRepository.findAllWithLaptops()) {
            if (branch.isEmpty()) {
                emptyBranches.add(branch);
            }
        }

        return emptyBranches;
    }

    public void summary() {
        for (Branch branch : branchRepository.findAll()) {
            System.out.printf("Nazwa oddziału: %s%n", branch.getBranchName());
            System.out.printf(
                    "Procentowe zapełnienie: %.2f%%%n",
                    branch.getCapacity()
            );
            System.out.println("-----------------------------------------");
        }
    }

    public List<Branch> getBranches() {
        return branchRepository.findAllWithLaptops();
    }

    public void saveToBinaryFile(String fileName) throws IOException {
        List<Branch> branches = branchRepository.findAllWithLaptops();
        serializationService.saveBranches(branches, fileName);
    }

    public List<Branch> readFromBinaryFile(String fileName)
            throws IOException, ClassNotFoundException {
        return serializationService.loadBranches(fileName);
    }

    public void exportBranchToCsv(Long branchId, String fileName)
            throws IOException {
        // Metoda repozytorium pobiera oddział razem z laptopami z bazy.
        Branch branch = branchRepository.findByIdWithLaptops(branchId);
        csvService.exportBranch(branch, fileName);
    }

    public Branch importBranchFromCsv(String fileName)
            throws IOException {
        Branch branch = csvService.importBranch(fileName);
        branchRepository.addWithLaptops(branch);
        return branch;
    }
}
