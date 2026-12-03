package service;

import model.Branch;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class SerializationService {

    public void saveBranches(List<Branch> branches, String fileName)
            throws IOException {

        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(fileName))) {

            output.writeObject(new ArrayList<>(branches));
        }
    }

    public List<Branch> loadBranches(String fileName)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(fileName))) {

            Object object = input.readObject();

            if (!(object instanceof List<?> list)) {
                throw new IOException("Plik nie zawiera listy oddziałów.");
            }

            List<Branch> branches = new ArrayList<>();

            for (Object element : list) {
                if (!(element instanceof Branch branch)) {
                    throw new IOException("Plik zawiera obiekt, który nie jest oddziałem.");
                }

                branches.add(branch);
            }

            return branches;
        }
    }
}