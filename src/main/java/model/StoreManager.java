package model;

import repository.*;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;


public class StoreManager {
    //private Map<String, Branch> branches;
    private final BranchRepository branchRepository;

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
        return branchRepository.findAll();
    }
}
