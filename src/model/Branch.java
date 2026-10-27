package model;
import java.util.ArrayList;
import java.util.List;

public class Branch {
    private String branchName;
    private List<Laptop> laptopList;
    private int maxCapacity;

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


}
