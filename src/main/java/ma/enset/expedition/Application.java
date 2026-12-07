package ma.enset.expedition;

import ma.enset.expedition.model.Colis;
import ma.enset.expedition.model.Expedition;
import ma.enset.expedition.model.Site;
import ma.enset.expedition.model.Troncon;
import ma.enset.expedition.model.TypeSite;

public class Application {
    public static void main(String[] args) {
        Site casablanca = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
        Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);

        Expedition expedition = new Expedition(new Colis("COL-001", 4.5));
        afficher(expedition);

        expedition.ajouterTroncon(new Troncon(casablanca, rabat, 90));
        expedition.ajouterTroncon(new Troncon(rabat, kenitra, 45));
        afficher(expedition);

        try {
            expedition.ajouterTroncon(new Troncon(rabat, casablanca, 90));
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        try {
            new Colis("COL-002", 0);
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        try {
            new Troncon(casablanca, rabat, -10);
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void afficher(Expedition expedition) {
        Colis colis = expedition.getColis();
        System.out.println("Colis " + colis.getReference() + " : " + colis.getPoids() + " kg");
        for (Troncon troncon : expedition.getItineraire()) {
            System.out.println("  " + troncon.getDepart().getNom() + " (" + troncon.getDepart().getType() + ") -> "
                    + troncon.getArrivee().getNom() + " (" + troncon.getArrivee().getType() + ") : "
                    + troncon.getDistance() + " km");
        }
        System.out.println("Itinéraire valide : " + expedition.estValide());
    }
}
