package ma.enset.expedition.model;

import java.util.Objects;

public class Site {
    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {
        this.code = Objects.requireNonNull(code);
        this.nom = Objects.requireNonNull(nom);
        this.type = Objects.requireNonNull(type);
    }

    public String getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public TypeSite getType() {
        return type;
    }
}
