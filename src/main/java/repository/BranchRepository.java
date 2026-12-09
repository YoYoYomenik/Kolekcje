package repository;
import persistence.JpaUtil;
import java.util.ArrayList;
import java.util.List;
import model.*;
import jakarta.persistence.*;

public class BranchRepository {
    public void add(Branch branch) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            em.persist(branch);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Branch> findAll() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT b FROM Branch b", Branch.class).getResultList();
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            Branch branch = em.find(Branch.class, id);
            if (branch != null) {
                em.remove(branch);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Branch> findAllWithLaptops() {
        try (EntityManager em = JpaUtil.createEntityManager()) {
            return em.createQuery(
                    "SELECT DISTINCT b FROM Branch b LEFT JOIN FETCH b.laptopList",
                    Branch.class
            ).getResultList();
        }
    }

    public Branch findByIdWithLaptops(Long id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT DISTINCT b FROM Branch b " +
                                    "LEFT JOIN FETCH b.laptopList WHERE b.id = :id",
                            Branch.class
                    )
                    .setParameter("id", id)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public void addWithLaptops(Branch branch) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            // Zapamiętujemy laptopy, bo najpierw zapisujemy sam oddział.
            List<Laptop> laptops = new ArrayList<>(branch.getLaptops());
            branch.getLaptops().clear();

            em.persist(branch);

            // Zapisujemy laptopy i ustawiamy relację laptop -> oddział.
            for (Laptop laptop : laptops) {
                laptop.setBranch(branch);
                em.persist(laptop);
                branch.getLaptops().add(laptop);
            }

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
}