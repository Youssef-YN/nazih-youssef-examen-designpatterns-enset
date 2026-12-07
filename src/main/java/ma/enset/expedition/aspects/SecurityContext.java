package ma.enset.expedition.aspects;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class SecurityContext {
    private static final SecurityContext INSTANCE = new SecurityContext();
    private static final Map<String, String> PASSWORDS = Map.of("agent", "1234", "client", "1234");
    private static final Map<String, List<String>> ROLES = Map.of(
            "agent", List.of("AGENT"),
            "client", List.of("CLIENT"));

    private String username = "anonyme";
    private List<String> roles = List.of();

    private SecurityContext() {
    }

    public static SecurityContext getInstance() {
        return INSTANCE;
    }

    public void authenticate(String username, String password) {
        logout();
        if (!Objects.equals(PASSWORDS.get(username), password)) {
            throw new SecurityException("Identifiants invalides");
        }
        this.username = username;
        this.roles = ROLES.get(username);
    }

    public void logout() {
        username = "anonyme";
        roles = List.of();
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    public String getUsername() {
        return username;
    }
}
