package ma.enset.expedition.model;

import java.util.Objects;

public class Troncon {
    private final Site depart;
    private final Site arrivee;
    private final double distance;

    public Troncon(Site depart, Site arrivee, double distance) {
        if (distance <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive");
        }
        this.depart = Objects.requireNonNull(depart);
        this.arrivee = Objects.requireNonNull(arrivee);
        this.distance = distance;
    }

    public Site getDepart() {
        return depart;
    }

    public Site getArrivee() {
        return arrivee;
    }

    public double getDistance() {
        return distance;
    }
}
