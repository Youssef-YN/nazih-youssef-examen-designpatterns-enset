package ma.enset.expedition.model;

import java.util.Objects;

public class Colis {
    private final String reference;
    private final double poids;

    public Colis(String reference, double poids) {
        if (poids <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif");
        }
        this.reference = Objects.requireNonNull(reference);
        this.poids = poids;
    }

    public String getReference() {
        return reference;
    }

    public double getPoids() {
        return poids;
    }
}
