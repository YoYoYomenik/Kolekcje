package ui;
import java.util.HashMap;
import java.util.Map;

public class AuthenticationService {
    private final Map<String, UserAccount> accounts = new HashMap<>();

    public AuthenticationService() {
        accounts.put("admin", new UserAccount("admin", "admin123", UserRole.ADMIN));

        accounts.put("klient", new UserAccount("klient", "klient123", UserRole.CLIENT));
    }

    public UserAccount authenticate(String username, String password)
            throws InvalidCredentialsException {

        UserAccount account = accounts.get(username);

        if (account == null || !account.passwordMatches(password)) {
            throw new InvalidCredentialsException(
                    "Nieprawidłowy login lub hasło."
            );
        }

        return account;
    }
}
