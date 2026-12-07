package ma.enset.expedition.etat;

import ma.enset.expedition.model.Expedition;

public class EnTransit implements EtatExpedition {
    @Override
    public void verifierModification() {
        throw new IllegalStateException("Modification impossible : le colis est en transit");
    }

    @Override
    public EtatExpedition expedier(Expedition expedition) {
        throw new IllegalStateException("Expédition impossible : le colis est déjà en transit");
    }

    @Override
    public EtatExpedition confirmerLivraison() {
        return new Livree();
    }

    @Override
    public String getNom() {
        return "En transit";
    }
}
