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
}
