package api;

import jakarta.persistence.*;
import model.*;
import service.CsvService;
import java.util.List;
import java.util.function.Function;

public class StoreService {
    record NewBranch(String branchName, Integer maxCapacity) {}
    record NewLaptop(Long branchId, String model, String brand, LaptopCondition condition,
                     Integer year, Double price, String serialNumber, String processor,
                     String graphicsCard, Integer ram) {}
    record NewRating(Long branchId, Integer score, String comment) {}

    record BranchInfo(long id, String branchName, int maxCapacity, int count) {
        BranchInfo(Branch b) {
            this(b.getId(), b.getBranchName(), b.getMaxCapacity(), b.getLaptops().size());
        }
    }

    record LaptopInfo(long id, long branchId, String model, String brand, LaptopCondition condition,
                      int year, double price, String serialNumber, String processor,
                      String graphicsCard, int ram, boolean reserved) {
        LaptopInfo(Laptop l) {
            this(l.getId(), l.getBranch().getId(), l.getModel(), l.getBrand(), l.getCondition(),
                 l.getYear(), l.getPrice(), l.getSerialNumber(), l.getProcessor(),
                 l.getGraphicsCard(), l.getRam(), l.isReserved());
        }
    }

    record RatingInfo(long id, long branchId, int score, String comment, String ratedAt) {
        RatingInfo(Rating r) {
            this(r.getId(), r.getBranch().getId(), r.getScore(), r.getComment(), r.getRatedAt().toString());
        }
    }

    static class Problem extends RuntimeException {
        final int status;
        Problem(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    private final EntityManagerFactory factory;

    StoreService(EntityManagerFactory factory) {
        this.factory = factory;
    }

    private <T> T transaction(Function<EntityManager, T> operation) {
        try (EntityManager em = factory.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                T result = operation.apply(em);
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    private static void require(boolean valid, String message) {
        if (!valid) throw new Problem(400, message);
    }

    private static String text(String value, String field) {
        require(value != null && !value.isBlank() && value.length() <= 255,
                field + " musi zawierać od 1 do 255 znaków.");
        return value.strip();
    }

    private static Branch findBranch(EntityManager em, Long id) {
        require(id != null && id > 0, "Wymagane dodatnie branchId.");
        Branch branch = em.find(Branch.class, id);
        if (branch == null) throw new Problem(404, "Nie znaleziono oddziału " + id);
        return branch;
    }

    private static Laptop findLaptop(EntityManager em, long id) {
        Laptop laptop = em.find(Laptop.class, id);
        if (laptop == null) throw new Problem(404, "Nie znaleziono laptopa " + id);
        return laptop;
    }

    private List<Branch> all(EntityManager em) {
        return em.createQuery("select b from Branch b left join fetch b.laptopList order by b.id", Branch.class)
                .getResultList();
    }

    List<BranchInfo> branches() {
        return transaction(em -> all(em).stream().map(BranchInfo::new).toList());
    }

    BranchInfo branch(long id) {
        return transaction(em -> new BranchInfo(findBranch(em, id)));
    }

    double fill(long id) {
        return transaction(em -> {
            Branch b = findBranch(em, id);
            if (b.getMaxCapacity() <= 0) throw new Problem(409, "Oddział ma niepoprawną pojemność.");
            return b.getCapacity();
        });
    }

    String csv(Long id) {
        return transaction(em -> new CsvService().priceList(id == null ? all(em) : List.of(findBranch(em, id))));
    }

    BranchInfo addBranch(NewBranch data) {
        String name = text(data.branchName(), "branchName");
        require(data.maxCapacity() != null && data.maxCapacity() > 0, "Pojemność musi być dodatnia.");
        return transaction(em -> {
            if (!em.createQuery("from Branch where lower(branchName) = lower(:name)", Branch.class)
                    .setParameter("name", name).getResultList().isEmpty())
                throw new Problem(409, "Oddział o tej nazwie już istnieje.");
            Branch b = new Branch(name, data.maxCapacity());
            em.persist(b);
            return new BranchInfo(b);
        });
    }

    List<LaptopInfo> laptops(long id) {
        return transaction(em -> findBranch(em, id).getLaptops().stream().map(LaptopInfo::new).toList());
    }

    LaptopInfo laptop(long id) {
        return transaction(em -> new LaptopInfo(findLaptop(em, id)));
    }

    LaptopInfo addLaptop(NewLaptop data) {
        require(data.price() != null && Double.isFinite(data.price()) && data.price() >= 0,
                "Cena musi być nieujemną liczbą.");
        require(data.condition() != null, "Podaj stan laptopa.");
        require(data.year() != null && data.year() > 0 && data.year() <= java.time.Year.now().getValue(),
                "Niepoprawny rok produkcji.");
        require(data.ram() != null && data.ram() > 0, "RAM musi być dodatni.");
        Laptop l = new Laptop(text(data.model(), "model"), text(data.brand(), "brand"), data.condition(),
                data.year(), data.price(), text(data.serialNumber(), "serialNumber"),
                text(data.processor(), "processor"), text(data.graphicsCard(), "graphicsCard"), data.ram());
        return transaction(em -> {
            Branch b = findBranch(em, data.branchId());
            em.lock(b, LockModeType.PESSIMISTIC_WRITE);
            if (b.getLaptops().size() >= b.getMaxCapacity()) throw new Problem(409, "Oddział jest pełny.");
            if (b.getLaptops().stream().anyMatch(x -> x.compareTo(l) == 0))
                throw new Problem(409, "Ten model, marka i rocznik są już w oddziale.");
            b.addLaptop(l);
            em.persist(l);
            return new LaptopInfo(l);
        });
    }

    RatingInfo addRating(NewRating data) {
        require(data.score() != null && data.score() >= 0 && data.score() <= 5, "Ocena musi być w zakresie 0–5.");
        require(data.comment() == null || data.comment().length() <= 1000, "Komentarz przekracza 1000 znaków.");
        return transaction(em -> {
            Rating r = new Rating(data.score(), findBranch(em, data.branchId()), null, data.comment());
            em.persist(r);
            return new RatingInfo(r);
        });
    }

    List<RatingInfo> ratings(long id) {
        return transaction(em -> em.createQuery("from Rating where branch = :branch order by id", Rating.class)
                .setParameter("branch", findBranch(em, id)).getResultList().stream().map(RatingInfo::new).toList());
    }

    void deleteLaptop(long id) {
        transaction(em -> {
            Laptop laptop = findLaptop(em, id);
            em.createQuery("delete from ContactRequestEntity where laptop = :laptop")
                    .setParameter("laptop", laptop).executeUpdate();
            em.remove(laptop);
            return null;
        });
    }

    void deleteBranch(long id) {
        transaction(em -> {
            Branch branch = findBranch(em, id);
            for (String entity : List.of("ContactRequestEntity", "Rating", "Laptop")) {
                em.createQuery("delete from " + entity + " where branch = :branch")
                        .setParameter("branch", branch).executeUpdate();
            }
            em.remove(branch);
            return null;
        });
    }
}
