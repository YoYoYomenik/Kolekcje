import model.Branch;
import model.Laptop;
import model.LaptopCondition;
import ui.InvalidContactException;
import ui.InvalidCredentialsException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public class ClientRequestService {
    private final Set<Laptop> reservedLaptops =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private final List<ContactRequest> contactRequests = new ArrayList<>();

    public boolean reserve(Laptop laptop) {
        if (laptop == null || laptop.getCondition() != LaptopCondition.Sprawny) {
            return false;
        }

        return reservedLaptops.add(laptop);
    }

    public boolean isReserved(Laptop laptop) {
        return reservedLaptops.contains(laptop);
    }

    public void requestContact(
            Branch branch, Laptop laptop, String contact
    ) throws InvalidContactException {
        if (branch == null || laptop == null) {
            throw new InvalidContactException("Wybierz oddział i laptop.");
        }

        if (contact == null || contact.trim().isEmpty()) {
            throw new InvalidContactException(
                    "Podaj adres e-mail lub numer telefonu."
            );
        }

        contactRequests.add(
                new ContactRequest(branch, laptop, contact.trim())
        );
    }

    public List<ContactRequest> getContactRequests() {
        return Collections.unmodifiableList(
                new ArrayList<>(contactRequests)
        );
    }

    public static class ContactRequest {
        private final Branch branch;
        private final Laptop laptop;
        private final String contact;

        public ContactRequest(Branch branch, Laptop laptop, String contact) {
            this.branch = branch;
            this.laptop = laptop;
            this.contact = contact;
        }

        public Branch getBranch() {
            return branch;
        }

        public Laptop getLaptop() {
            return laptop;
        }

        public String getContact() {
            return contact;
        }
    }
}