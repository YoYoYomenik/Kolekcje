package model;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;


public class StoreManager {
    private Map<String, Branch> branches;

    public StoreManager(){
        this.branches=new HashMap<>();
    }

    public Branch addBranch(String name, int capacity){
        Branch branch = new Branch(name, capacity);
        branches.put(name, branch);
        return branch;
    }

    public void removeBranch(String name){
        branches.remove(name);
    }

    public List<Branch> findEmpty() {

        List<Branch> lista = new ArrayList<>();

        for (Branch branch : branches.values()) {

            if (branch.isEmpty()) {
                lista.add(branch);
            }
        }

        return lista;
    }

    public void summary(){
        for(Map.Entry<String, Branch> entry : branches.entrySet()) {

            String name = entry.getKey();
            Branch branch = entry.getValue();
            double cap=branch.getCapacity();

            System.out.printf("Nazwa oddziału: %s%n", name);
            System.out.printf("Procentowe zapełnienie: %f%% %n", cap);
            System.out.println("-----------------------------------------------------");
        }
    }

    public List<Branch> getBranches() {
        return new ArrayList<>(branches.values());
    }
}
