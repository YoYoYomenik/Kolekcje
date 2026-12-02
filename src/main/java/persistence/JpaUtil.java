package persistence;
import jakarta.persistence.*;

public final class JpaUtil {
    private static final EntityManagerFactory FACTORY = Persistence.createEntityManagerFactory("KolekcjePU");

    private JpaUtil() {}

    public static EntityManager createEntityManager() {
        return FACTORY.createEntityManager();
    }

    public static void close() {
        FACTORY.close();
    }
}