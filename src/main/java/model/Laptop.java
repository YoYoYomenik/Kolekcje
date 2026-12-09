package model;
import java.util.Comparator;
import service.CsvColumn;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "laptop")

public class Laptop implements Comparable<Laptop>, Serializable{
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CsvColumn(header = "model", order = 3)
    private String model;

    @CsvColumn(header = "brand", order = 4)
    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @CsvColumn(header = "condition", order = 5)
    private LaptopCondition condition;

    @Column(name = "production_year", nullable = false)
    @CsvColumn(header = "year", order = 6)
    private int year;

    @CsvColumn(header = "price", order = 7)
    private double price;

    @CsvColumn(header = "serial_number", order = 8)
    private String ServiceTag;

    @CsvColumn(header = "processor", order = 9)
    private String cpu;

    @CsvColumn(header = "graphics_card", order = 10)
    private String gpu;

    @CsvColumn(header = "ram", order = 11)
    private int ramGB;

    @CsvColumn(header = "reserved", order = 12)
    @Column(name = "is_reserved", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE NOT NULL")
    private boolean reserved = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;


    // Konstruktor wymagany przez JPA/Hibernate
    protected Laptop() {
    }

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

    public int getYear(){
        return year;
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

    public String getSerialNumber(){
        return ServiceTag;
    }

    public String getProcessor(){
        return cpu;
    }

    public String getGraphicsCard(){
        return gpu;
    }

    public int getRam(){
        return ramGB;
    }

    public Long getId() {
        return id;
    }

    public boolean isReserved() {
        return reserved;
    }

    public void setReserved(boolean reserved) {
        this.reserved = reserved;
    }

}
