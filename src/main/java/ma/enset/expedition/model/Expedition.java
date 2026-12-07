package ma.enset.expedition.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Expedition {
    private final Colis colis;
    private final List<Troncon> itineraire = new ArrayList<>();

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis);
    }

    public void ajouterTroncon(Troncon troncon) {
        Objects.requireNonNull(troncon);
        if (!itineraire.isEmpty()) {
            Site arriveePrecedente = itineraire.getLast().getArrivee();
            if (!arriveePrecedente.getCode().equals(troncon.getDepart().getCode())) {
                throw new IllegalArgumentException("Le tronçon doit partir de " + arriveePrecedente.getNom());
            }
        }
        itineraire.add(troncon);
    }

    public void retirerTroncon() {
        if (itineraire.isEmpty()) {
            throw new IllegalStateException("L'itinéraire est vide");
        }
        itineraire.removeLast();
    }

    public boolean estValide() {
        return !itineraire.isEmpty();
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getItineraire() {
        return Collections.unmodifiableList(itineraire);
    }
}
