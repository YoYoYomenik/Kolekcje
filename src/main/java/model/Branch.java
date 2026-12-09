package model;
import service.CsvColumn;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.Locale;
import java.util.Collections;
import java.io.Serializable;


import jakarta.persistence.*;

@Entity
@Table(name = "branch")

public class Branch implements Serializable{
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CsvColumn(header = "branch_name", order = 1)
    private String branchName;

    @OneToMany(mappedBy = "branch")
    private List<Laptop> laptopList;

    @CsvColumn(header = "capacity", order = 2)
    private int maxCapacity;

    protected Branch() {
        // Konstruktor wymagany przez Hibernate/JPA
    }

    public Branch(String branchName, int maxCapacity)
    {
        this.branchName=branchName;
        this.laptopList=new ArrayList<>();
        this.maxCapacity=maxCapacity;
    }

    public void addLaptop(Laptop laptop){

        for(int i=0; i<this.laptopList.size(); i++){

            if(laptop.compareTo(laptopList.get(i))==0){
                System.out.println("Taki laptop już istnieje!");
                return;
            }
        }

        if(laptopList.size()>=maxCapacity){
            System.err.println("Przekroczono maksymalną pojemność!");
            return;
        }

        laptopList.add(laptop);
        laptop.setBranch(this);
        System.out.println("Laptop został dodany pomyślnie!");
    }

    public void removeLaptop(Laptop laptop){
        if(laptopList.contains(laptop)) {
            this.laptopList.remove(laptop);
            System.out.println("Komputer usunięty poprawnie");
        }
    }

    public void sellLaptop(Laptop laptop){
        if(laptopList.contains(laptop)) {
            this.laptopList.remove(laptop);
            System.out.println("Komputer usunięty poprawnie");
        }
    }

    public void changeCondition(Laptop laptop, LaptopCondition condition){
        laptop.setCondition(condition);
        System.out.println("Stan zmieniono poprawnie");
    }

    public void changeYear(Laptop laptop, int year){
        laptop.setYear(year);
        System.out.println("Rok produkcji zmieniono poprawnie");
    }

    public int countByCondition(LaptopCondition condition2){
        int licznik=0;

        for(Laptop laptop : laptopList){
            if(laptop.getCondition() == condition2)
                licznik++;
        }
        return licznik;
    }

    public List<Laptop> sortByName(){

        List<Laptop> sortedList = new ArrayList<>(laptopList);

        sortedList.sort((l1, l2) -> l1.getModel().compareToIgnoreCase(l2.getModel()));
        return sortedList;
    }

    public List<Laptop> sortByPrice(){

        List<Laptop> sortedList = new ArrayList<>(laptopList);
        sortedList.sort(Comparator.comparingDouble(Laptop::getPrice)); //ewentualnie dodac .reversed()
        return sortedList;
    }

    public List<Laptop> search(String model){

        List<Laptop> searchedList = new ArrayList<>();
        Comparator<String> comparator = String.CASE_INSENSITIVE_ORDER;

        for(Laptop laptop : laptopList){

            if(comparator.compare(laptop.getModel(), model) == 0){
                searchedList.add(laptop);
            }
        }

        return searchedList;
    }

    public List<Laptop> searchPartial(String text){

        List<Laptop> searchedList = new ArrayList<>();

        for(Laptop laptop : laptopList){

            if(laptop.getModel().toLowerCase().contains(text.toLowerCase()) || laptop.getBrand().toLowerCase().contains(text.toLowerCase())) {
                searchedList.add(laptop);
            }
        }

        return searchedList;
    }

    public Laptop max(){

        List<Double> ceny = new ArrayList<>();

        for(Laptop laptop : laptopList){
            ceny.add(laptop.getPrice());
        }

        double max=Collections.max(ceny);

        for(Laptop laptop : laptopList) {
            if(laptop.getPrice()==max)
                return laptop;
        }

        return null;
    }

    public void summary(){

        for(Laptop laptop : laptopList){
            laptop.print();
            System.out.printf("---------------------------------------%n");
        }
    }

    public boolean isEmpty() {
        return laptopList.isEmpty();
    }

    public double getCapacity(){
        double cap = ((double)laptopList.size()/(double)maxCapacity)*100;
        return cap;
    }

    public int totalLaptopValue(){
        int laptopy=0;

        for(Laptop laptop : laptopList){
            laptopy++;
        }

        return laptopy;
    }

    public void zajecia2(){
        double maks=0;
        for(Laptop laptop : laptopList){
            if(laptop.getPrice()>=maks) {
                maks = laptop.getPrice();
            }
        }

        for(Laptop laptop : laptopList){
            if(laptop.getPrice()==maks){
                laptop.setCondition(LaptopCondition.W_trakcie_testow);
            }
        }
    }

    public String getBranchName() {
        return branchName;
    }

    public List<Laptop> getLaptops(){
        return laptopList;
    }

    public long getId(){
        return id;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

}
