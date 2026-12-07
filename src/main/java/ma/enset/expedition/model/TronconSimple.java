package ma.enset.expedition.model;

import java.util.Objects;
import ma.enset.expedition.tarif.PolitiqueTarifaire;
import ma.enset.expedition.tarif.TarifStandard;

public class TronconSimple extends Troncon {
    private final Site depart;
    private final Site arrivee;
    private final double distance;
    private PolitiqueTarifaire politiqueTarifaire = new TarifStandard();

    public TronconSimple(Site depart, Site arrivee, double distance) {
        if (distance <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive");
        }
        this.depart = Objects.requireNonNull(depart);
        this.arrivee = Objects.requireNonNull(arrivee);
        this.distance = distance;
    }

    @Override
    public Site getDepart() {
        return depart;
    }

    @Override
    public Site getArrivee() {
        return arrivee;
    }

    @Override
    public double getDistance() {
        return distance;
    }

    @Override
    public PolitiqueTarifaire getPolitiqueTarifaire() {
        return politiqueTarifaire;
    }

    @Override
    public void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        this.politiqueTarifaire = Objects.requireNonNull(politiqueTarifaire);
    }

    @Override
    public double calculerCout(double poids) {
        return politiqueTarifaire.calculerCout(poids, distance);
    }

    @Override
    public String getDescription() {
        return depart.getNom() + " -> " + arrivee.getNom();
    }
}
