package service;

import model.Branch;
import model.Laptop;
import model.LaptopCondition;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SerializationService {

    public void saveBranches(
            List<Branch> branches,
            String fileName
    ) throws IOException {
        List<BranchSnapshot> snapshots = new ArrayList<>();

        for (Branch branch : branches) {
            List<LaptopSnapshot> laptopSnapshots = new ArrayList<>();

            for (Laptop laptop : branch.getLaptops()) {
                laptopSnapshots.add(
                        new LaptopSnapshot(
                                laptop.getModel(),
                                laptop.getBrand(),
                                laptop.getCondition(),
                                laptop.getYear(),
                                laptop.getPrice(),
                                laptop.getSerialNumber(),
                                laptop.getProcessor(),
                                laptop.getGraphicsCard(),
                                laptop.getRam(),
                                laptop.isReserved()
                        )
                );
            }

            snapshots.add(
                    new BranchSnapshot(
                            branch.getBranchName(),
                            branch.getMaxCapacity(),
                            laptopSnapshots
                    )
            );
        }

        try (ObjectOutputStream output =
                     new ObjectOutputStream(
                             new FileOutputStream(fileName)
                     )) {
            output.writeObject(snapshots);
        }
    }

    public List<Branch> loadBranches(String fileName)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream input =
                     new ObjectInputStream(
                             new FileInputStream(fileName)
                     )) {

            Object object = input.readObject();

            if (!(object instanceof List<?> list)) {
                throw new IOException(
                        "Plik nie zawiera listy oddziałów."
                );
            }

            List<Branch> branches = new ArrayList<>();

            for (Object element : list) {
                if (!(element instanceof BranchSnapshot snapshot)) {
                    throw new IOException(
                            "Plik zawiera nieprawidłowe dane oddziału."
                    );
                }

                Branch branch = new Branch(
                        snapshot.branchName,
                        snapshot.maxCapacity
                );

                for (LaptopSnapshot laptopSnapshot : snapshot.laptops) {
                    Laptop laptop = laptopSnapshot.toLaptop();
                    branch.addLaptop(laptop);
                }

                branches.add(branch);
            }

            return branches;
        }
    }

    private static final class BranchSnapshot implements Serializable {
        private static final long serialVersionUID = 1L;

        private final String branchName;
        private final int maxCapacity;
        private final List<LaptopSnapshot> laptops;

        private BranchSnapshot(
                String branchName,
                int maxCapacity,
                List<LaptopSnapshot> laptops
        ) {
            this.branchName = branchName;
            this.maxCapacity = maxCapacity;
            this.laptops = laptops;
        }
    }

    private static final class LaptopSnapshot implements Serializable {
        private static final long serialVersionUID = 1L;

        private final String model;
        private final String brand;
        private final LaptopCondition condition;
        private final int year;
        private final double price;
        private final String serialNumber;
        private final String processor;
        private final String graphicsCard;
        private final int ram;
        private final boolean reserved;

        private LaptopSnapshot(
                String model,
                String brand,
                LaptopCondition condition,
                int year,
                double price,
                String serialNumber,
                String processor,
                String graphicsCard,
                int ram,
                boolean reserved
        ) {
            this.model = model;
            this.brand = brand;
            this.condition = condition;
            this.year = year;
            this.price = price;
            this.serialNumber = serialNumber;
            this.processor = processor;
            this.graphicsCard = graphicsCard;
            this.ram = ram;
            this.reserved = reserved;
        }

        private Laptop toLaptop() {
            Laptop laptop = new Laptop(
                    model,
                    brand,
                    condition,
                    year,
                    price,
                    serialNumber,
                    processor,
                    graphicsCard,
                    ram
            );

            laptop.setReserved(reserved);
            return laptop;
        }
    }
}