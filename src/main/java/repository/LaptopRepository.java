package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;

import java.util.EnumMap;
import java.util.Map;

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

    public List<Laptop> searchByBranch(Long branchId, String text, LaptopCondition condition) {
        EntityManager em = JpaUtil.createEntityManager();

        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT l FROM Laptop l WHERE l.branch.id = :branchId"
            );

            if (text != null && !text.isBlank()) {
                jpql.append(
                        " AND (LOWER(l.model) LIKE :phrase " +
                                "OR LOWER(l.brand) LIKE :phrase)"
                );
            }

            if (condition != null) {
                jpql.append(" AND l.condition = :condition");
            }

            jpql.append(" ORDER BY LOWER(l.model)");

            var query = em.createQuery(jpql.toString(), Laptop.class)
                    .setParameter("branchId", branchId);

            if (text != null && !text.isBlank()) {
                query.setParameter(
                        "phrase",
                        "%" + text.trim().toLowerCase() + "%"
                );
            }

            if (condition != null) {
                query.setParameter("condition", condition);
            }

            return query.getResultList();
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

            if (laptop == null || laptop.isReserved() || laptop.getCondition() != LaptopCondition.Sprawny) {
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

    /**
     * Criteria API z GROUP BY:
     * zwraca liczbę laptopów każdego stanu w podanym oddziale.
     */
    public Map<LaptopCondition, Long> countByConditionForBranch(Long branchId) {
        EntityManager em = JpaUtil.createEntityManager();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Tuple> query = cb.createTupleQuery();
            Root<Laptop> laptop = query.from(Laptop.class);

            var condition = laptop.get("condition");
            Expression<Long> count = cb.count(laptop);

            query.multiselect(
                            condition.alias("condition"),
                            count.alias("count")
                    )
                    .where(cb.equal(laptop.get("branch").get("id"), branchId))
                    .groupBy(condition);

            Map<LaptopCondition, Long> result =
                    new EnumMap<>(LaptopCondition.class);

            for (Tuple row : em.createQuery(query).getResultList()) {
                result.put(
                        row.get("condition", LaptopCondition.class),
                        row.get("count", Long.class)
                );
            }

            return result;
        } finally {
            em.close();
        }
    }
}