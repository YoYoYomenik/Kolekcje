package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import model.Branch;
import model.Laptop;
import model.LaptopCondition;
import persistence.JpaUtil;

import java.util.List;
import java.util.Optional;

public class LaptopRepository {

    // Dodaje nowy laptop do wskazanego oddziału
    public void add(Laptop laptop, Long branchId) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Branch branch = em.find(Branch.class, branchId);

            if (branch == null) {
                throw new IllegalArgumentException("Nie znaleziono oddziału o id: " + branchId);
            }

            // Ustawia powiązanie laptopa z oddziałem
            branch.addLaptop(laptop);

            // Zapisuje laptop w bazie
            em.persist(laptop);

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

    // Pobiera wszystkie laptopy
    public List<Laptop> findAll() {
        EntityManager em = JpaUtil.createEntityManager();

        try {
            return em.createQuery("SELECT l FROM Laptop l", Laptop.class).getResultList();
        } finally {
            em.close();
        }
    }

    // Szuka laptopa po identyfikatorze
    public Optional<Laptop> findById(Long id) {
        EntityManager em = JpaUtil.createEntityManager();

        try {
            return Optional.ofNullable(em.find(Laptop.class, id));
        } finally {
            em.close();
        }
    }

    // Pobiera laptopy przypisane do konkretnego oddziału
    public List<Laptop> findByBranchId(Long branchId) {
        EntityManager em = JpaUtil.createEntityManager();

        try {
            return em.createQuery("SELECT l FROM Laptop l WHERE l.branch.id = :branchId", Laptop.class).setParameter("branchId", branchId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // Wyszukuje po fragmencie modelu lub marki
    public List<Laptop> search(String text) {
        EntityManager em = JpaUtil.createEntityManager();

        try {
            String phrase = "%" + text.toLowerCase() + "%";

            return em.createQuery(
                            """
                            SELECT l FROM Laptop l
                            WHERE LOWER(l.model) LIKE :phrase
                               OR LOWER(l.brand) LIKE :phrase
                            """,
                            Laptop.class
                    )
                    .setParameter("phrase", phrase)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // Zmienia stan laptopa i rok produkcji
    public boolean updateConditionAndYear(Long id, LaptopCondition condition, int year) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Laptop laptop = em.find(Laptop.class, id);

            if (laptop == null) {
                tx.rollback();
                return false;
            }

            laptop.setCondition(condition);
            laptop.setYear(year);

            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // Usuwa laptopa z bazy po identyfikatorze
    public boolean deleteById(Long id) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Laptop laptop = em.find(Laptop.class, id);

            if (laptop == null) {
                tx.rollback();
                return false;
            }

            Branch branch = laptop.getBranch();

            if (branch != null) {
                branch.getLaptops().remove(laptop);
            }

            em.remove(laptop);

            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public boolean updatePriceAndCondition(
            Long id, double price, LaptopCondition condition
    ) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Laptop laptop = em.find(Laptop.class, id);
            if (laptop == null) {
                tx.rollback();
                return false;
            }

            laptop.setPrice(price);
            laptop.setCondition(condition);

            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public boolean reserveById(Long id) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Laptop laptop = em.find(Laptop.class, id);

            if (laptop == null
                    || laptop.getCondition() != LaptopCondition.Sprawny
                    || laptop.isReserved()) {
                tx.rollback();
                return false;
            }

            laptop.setReserved(true);
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}