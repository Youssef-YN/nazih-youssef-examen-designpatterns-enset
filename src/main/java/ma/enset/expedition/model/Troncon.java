package ma.enset.expedition.model;

import java.util.Objects;
import ma.enset.expedition.tarif.PolitiqueTarifaire;
import ma.enset.expedition.tarif.TarifStandard;

public class Troncon {
    private final Site depart;
    private final Site arrivee;
    private final double distance;
    private PolitiqueTarifaire politiqueTarifaire = new TarifStandard();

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

    public PolitiqueTarifaire getPolitiqueTarifaire() {
        return politiqueTarifaire;
    }

    public void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        this.politiqueTarifaire = Objects.requireNonNull(politiqueTarifaire);
    }

    public double calculerCout(double poids) {
        return politiqueTarifaire.calculerCout(poids, distance);
    }
}
