package ma.enset.expedition.etat;

import ma.enset.expedition.model.Expedition;

public interface EtatExpedition {
    void verifierModification();

    EtatExpedition expedier(Expedition expedition);

    EtatExpedition confirmerLivraison();

    String getNom();
}
