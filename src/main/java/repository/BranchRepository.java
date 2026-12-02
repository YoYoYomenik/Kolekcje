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
        EntityManager em = JpaUtil.createEntityManager();

        try {
            return em.createQuery(
                    "SELECT DISTINCT b FROM Branch b LEFT JOIN FETCH b.laptops",
                    Branch.class
            ).getResultList();
        } finally {
            em.close();
        }
    }
}