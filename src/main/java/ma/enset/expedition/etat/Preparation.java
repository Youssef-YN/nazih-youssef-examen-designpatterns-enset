package ma.enset.expedition.etat;

import ma.enset.expedition.model.Expedition;

public class Preparation implements EtatExpedition {
    @Override
    public void verifierModification() {
    }

    @Override
    public EtatExpedition expedier(Expedition expedition) {
        if (!expedition.estValide()) {
            throw new IllegalStateException("Expédition impossible : itinéraire invalide");
        }
        return new EnTransit();
    }

    @Override
    public EtatExpedition confirmerLivraison() {
        throw new IllegalStateException("Livraison impossible : le colis n'est pas encore expédié");
    }

    @Override
    public String getNom() {
        return "Préparation";
    }
}
