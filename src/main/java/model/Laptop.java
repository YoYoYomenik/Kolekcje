package model;
import java.util.Comparator;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.*;

@Entity
@Table(name = "laptop")

public class Laptop implements Comparable<Laptop>{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private String model;
    @Enumerated(EnumType.STRING)
    private String brand;
    @Enumerated(EnumType.STRING)
    private LaptopCondition condition;

    private int year;
    private double price;
    @Enumerated(EnumType.STRING)
    private String ServiceTag;
    @Enumerated(EnumType.STRING)
    private String cpu;
    @Enumerated(EnumType.STRING)
    private String gpu;
    private int ramGB;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    public Laptop(String model, String brand, LaptopCondition condition, int year, double price, String ServiceTag, String cpu, String gpu, int ramGB) {
        this.model = model;
        this.brand=brand;
        this.condition=condition;
        this.year=year;
        this.price=price;
        this.ServiceTag=ServiceTag;
        this.cpu=cpu;
        this.gpu=gpu;
        this.ramGB=ramGB;
    }

    public void print() {
        System.out.printf("Nazwa laptopa: %s  %s%n", brand, model);
        System.out.printf("Service Tag: %s%n", ServiceTag);
        System.out.printf("Rok produkcji: %s%n", year);
        System.out.printf("Status: %s%n", condition);
        System.out.printf("Cena: %f%n", price);
        System.out.printf("Procesor: %s%n", cpu);
        System.out.printf("Grafika: %s%n", gpu);
        System.out.printf("RAM: %d%n", ramGB);
    }

    @Override
    public int compareTo(Laptop inny) {
        int wynik = this.model.compareToIgnoreCase(inny.model);

        if(wynik!=0) return wynik;

        wynik=this.brand.compareToIgnoreCase(inny.brand);
        if(wynik != 0) return wynik;

        return Integer.compare(this.year, inny.year);
    }

    public void setCondition(LaptopCondition condition){
        this.condition = condition;
    }

    public void setYear(int year){
        this.year = year;
    }

    public LaptopCondition getCondition() {
        return condition;
    }

    public String getModel(){
        return this.model;
    }

    public double getPrice(){
        return this.price;
    }

    public String getBrand(){
        return this.brand;
    }

    public void setPrice(double price1){
        this.price=price1;
    }

    public Branch getBranch(){
        return branch;
    }

    public void setBranch(Branch branch){
        this.branch = branch;
    }

}
