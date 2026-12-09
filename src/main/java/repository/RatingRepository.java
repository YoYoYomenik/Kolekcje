package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import model.Branch;
import model.Rating;
import persistence.JpaUtil;

import java.util.HashMap;
import java.util.Map;

public class RatingRepository {

    public void add(Long branchId, int score, String comment) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Branch branch = em.find(Branch.class, branchId);
            if (branch == null) {
                throw new IllegalArgumentException("Nie znaleziono oddziału.");
            }

            em.persist(new Rating(score, branch, null, comment));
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

    public Map<Long, RatingStats> findStatisticsByBranch() {
        EntityManager em = JpaUtil.createEntityManager();

        try {
            var rows = em.createQuery(
                    "SELECT r.branch.id, COUNT(r.id), AVG(r.score) " +
                            "FROM Rating r GROUP BY r.branch.id",
                    Object[].class
            ).getResultList();

            Map<Long, RatingStats> result = new HashMap<>();

            for (Object[] row : rows) {
                result.put(
                        (Long) row[0],
                        new RatingStats(
                                ((Number) row[1]).longValue(),
                                ((Number) row[2]).doubleValue()
                        )
                );
            }

            return result;
        } finally {
            em.close();
        }
    }

    public static final class RatingStats {
        private final long count;
        private final double average;

        public RatingStats(long count, double average) {
            this.count = count;
            this.average = average;
        }

        public long getCount() {
            return count;
        }

        public double getAverage() {
            return average;
        }
    }
}