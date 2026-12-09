package ui;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import model.Branch;
import model.ContactRequestEntity;
import model.Laptop;
import persistence.JpaUtil;
import repository.LaptopRepository;

import java.util.ArrayList;
import java.util.List;

public class ClientRequestService {

    private final LaptopRepository laptopRepository =
            new LaptopRepository();

    public boolean reserve(Laptop laptop) {
        if (laptop == null || laptop.getId() == null) {
            return false;
        }

        boolean reserved =
                laptopRepository.reserveById(laptop.getId());

        if (reserved) {
            laptop.setReserved(true);
        }

        return reserved;
    }

    public boolean isReserved(Laptop laptop) {
        return laptop != null && laptop.isReserved();
    }

    public void requestContact(
            Branch branch,
            Laptop laptop,
            String contact
    ) throws InvalidContactException {
        if (branch == null || laptop == null) {
            throw new InvalidContactException(
                    "Wybierz oddział i laptop."
            );
        }

        if (contact == null || contact.trim().isEmpty()) {
            throw new InvalidContactException(
                    "Podaj adres e-mail lub numer telefonu."
            );
        }

        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Branch managedBranch =
                    em.find(Branch.class, branch.getId());
            Laptop managedLaptop =
                    em.find(Laptop.class, laptop.getId());

            if (managedBranch == null || managedLaptop == null) {
                tx.rollback();
                throw new InvalidContactException(
                        "Nie znaleziono oddziału lub laptopa w bazie."
                );
            }

            ContactRequestEntity request =
                    new ContactRequestEntity(
                            managedBranch,
                            managedLaptop,
                            contact.trim()
                    );

            em.persist(request);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<ContactRequest> getContactRequests() {
        EntityManager em = JpaUtil.createEntityManager();

        try {
            List<ContactRequestEntity> entities =
                    em.createQuery(
                            "SELECT r FROM ContactRequestEntity r " +
                                    "JOIN FETCH r.branch " +
                                    "JOIN FETCH r.laptop " +
                                    "ORDER BY r.requestedAt DESC",
                            ContactRequestEntity.class
                    ).getResultList();

            List<ContactRequest> result = new ArrayList<>();

            for (ContactRequestEntity entity : entities) {
                result.add(
                        new ContactRequest(
                                entity.getBranch(),
                                entity.getLaptop(),
                                entity.getContact()
                        )
                );
            }

            return result;
        } finally {
            em.close();
        }
    }

    public static class ContactRequest {
        private final Branch branch;
        private final Laptop laptop;
        private final String contact;

        public ContactRequest(
                Branch branch,
                Laptop laptop,
                String contact
        ) {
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