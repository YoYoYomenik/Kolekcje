package model;
import java.util.Comparator;

public class Laptop implements Comparable<Laptop>{
    private String model;
    private String brand;
    private LaptopCondition condition;
    private int year;
    private double price;
    private String ServiceTag;
    private String cpu;
    private String gpu;
    private int ramGB;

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
}
