package ma.enset.expedition.etat;

import ma.enset.expedition.model.Expedition;

public class Livree implements EtatExpedition {
    @Override
    public void verifierModification() {
        throw new IllegalStateException("Modification impossible : le colis est livré");
    }

    @Override
    public EtatExpedition expedier(Expedition expedition) {
        throw new IllegalStateException("Expédition impossible : le colis est livré");
    }

    @Override
    public EtatExpedition confirmerLivraison() {
        throw new IllegalStateException("Livraison impossible : le colis est déjà livré");
    }

    @Override
    public String getNom() {
        return "Livrée";
    }
}
