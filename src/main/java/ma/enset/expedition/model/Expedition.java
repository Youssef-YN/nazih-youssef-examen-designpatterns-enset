package ma.enset.expedition.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import ma.enset.expedition.aspects.SecuredByAspect;
import ma.enset.expedition.etat.EtatExpedition;
import ma.enset.expedition.etat.Preparation;
import ma.enset.expedition.observer.Observable;
import ma.enset.expedition.observer.Observer;

public class Expedition implements Observable {
    private final Colis colis;
    private final List<Troncon> itineraire = new ArrayList<>();
    private EtatExpedition etat = new Preparation();
    private final List<Observer> observers = new ArrayList<>();

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis);
    }

    public void ajouterTroncon(Troncon troncon) {
        etat.verifierModification();
        Objects.requireNonNull(troncon);
        if (!itineraire.isEmpty()) {
            verifierRaccordement(itineraire.getLast(), troncon);
        }
        itineraire.add(troncon);
    }

    public void remplacerTroncon(int index, Troncon troncon) {
        etat.verifierModification();
        Objects.requireNonNull(troncon);
        Objects.checkIndex(index, itineraire.size());
        if (index > 0) {
            verifierRaccordement(itineraire.get(index - 1), troncon);
        }
        if (index < itineraire.size() - 1) {
            verifierRaccordement(troncon, itineraire.get(index + 1));
        }
        itineraire.set(index, troncon);
    }

    private static void verifierRaccordement(Troncon precedent, Troncon suivant) {
        Site arrivee = precedent.getArrivee();
        Site depart = suivant.getDepart();
        if (!arrivee.getCode().equals(depart.getCode())) {
            throw new IllegalArgumentException("Itinéraire non raccordé : arrivée " + arrivee.getNom()
                    + ", départ " + depart.getNom());
        }
    }

    public void retirerTroncon() {
        etat.verifierModification();
        if (itineraire.isEmpty()) {
            throw new IllegalStateException("L'itinéraire est vide");
        }
        itineraire.removeLast();
    }

    @SecuredByAspect(roles = {"AGENT"})
    public void expedier() {
        changerEtat(etat.expedier(this));
    }

    @SecuredByAspect(roles = {"AGENT"})
    public void confirmerLivraison() {
        changerEtat(etat.confirmerLivraison());
    }

    private void changerEtat(EtatExpedition etat) {
        this.etat = etat;
        notifyObservers();
    }

    @Override
    public void subscribe(Observer observer) {
        observers.add(Objects.requireNonNull(observer));
    }

    @Override
    public void unsubscribe(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (Observer observer : observers) {
            observer.update(this);
        }
    }

    public boolean estValide() {
        return !itineraire.isEmpty();
    }

    public double estimerCout() {
        if (!estValide()) {
            throw new IllegalStateException("Estimation impossible : itinéraire invalide");
        }
        double total = 0;
        for (Troncon troncon : itineraire) {
            total += troncon.calculerCout(colis.getPoids());
        }
        return total;
    }

    public Colis getColis() {
        return colis;
    }

    public EtatExpedition getEtat() {
        return etat;
    }

    public List<Troncon> getItineraire() {
        return Collections.unmodifiableList(itineraire);
    }

    public static ExpeditionBuilder builder() {
        return new ExpeditionBuilder();
    }

    public static class ExpeditionBuilder {
        private Colis colis;
        private final List<Troncon> troncons = new ArrayList<>();

        public ExpeditionBuilder colis(Colis colis) {
            this.colis = colis;
            return this;
        }

        public ExpeditionBuilder troncon(Troncon troncon) {
            troncons.add(troncon);
            return this;
        }

        public Expedition build() {
            if (colis == null) {
                throw new IllegalStateException("Le colis est obligatoire");
            }
            Expedition expedition = new Expedition(colis);
            for (Troncon troncon : troncons) {
                expedition.ajouterTroncon(troncon);
            }
            return expedition;
        }
    }
}
