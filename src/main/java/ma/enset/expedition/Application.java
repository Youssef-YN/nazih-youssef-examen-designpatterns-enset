package ma.enset.expedition;

import java.util.Locale;
import ma.enset.expedition.aspects.SecurityContext;
import ma.enset.expedition.decorator.ManutentionSpeciale;
import ma.enset.expedition.decorator.SuiviRenforce;
import ma.enset.expedition.adapter.AncienCalculateur;
import ma.enset.expedition.adapter.AncienCalculateurAdapter;
import ma.enset.expedition.model.Colis;
import ma.enset.expedition.model.Expedition;
import ma.enset.expedition.model.Site;
import ma.enset.expedition.model.Troncon;
import ma.enset.expedition.model.TronconSimple;
import ma.enset.expedition.model.TypeSite;
import ma.enset.expedition.observer.ServiceInformationClient;
import ma.enset.expedition.observer.TableauDeBord;
import ma.enset.expedition.tarif.PolitiqueTarifaire;
import ma.enset.expedition.tarif.RegistrePolitiques;
import ma.enset.expedition.tarif.TarifExpress;

public class Application {
    public static void main(String[] args) {
        SecurityContext securite = SecurityContext.getInstance();
        securite.authenticate("agent", "1234");

        Site casablanca = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
        Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);

        Expedition expedition = new Expedition(new Colis("COL-001", 4.5));
        afficher(expedition);

        try {
            expedition.estimerCout();
        } catch (IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        expedition.ajouterTroncon(new TronconSimple(casablanca, rabat, 90));
        expedition.ajouterTroncon(new TronconSimple(rabat, kenitra, 45));
        afficher(expedition);
        afficherCout(expedition);

        expedition.getItineraire().get(1).setPolitiqueTarifaire(new TarifExpress());
        afficherCout(expedition);

        PolitiqueTarifaire ancienTarif = new AncienCalculateurAdapter(new AncienCalculateur());
        expedition.getItineraire().get(0).setPolitiqueTarifaire(ancienTarif);
        afficherCout(expedition);
        System.out.printf(Locale.ROOT, "Ancien calculateur, 2.3456 kg sur 10 km : %.2f DH%n",
                ancienTarif.calculerCout(2.3456, 10));

        try {
            expedition.ajouterTroncon(new TronconSimple(rabat, casablanca, 90));
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        try {
            new Colis("COL-002", 0);
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        try {
            new TronconSimple(casablanca, rabat, -10);
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        System.out.println("--- Cycle de vie ---");
        Expedition vide = new Expedition(new Colis("COL-003", 1.2));
        essayer(vide::expedier);
        System.out.println("COL-003 : " + vide.getEtat().getNom());

        System.out.println("COL-001 : " + expedition.getEtat().getNom());
        essayer(expedition::confirmerLivraison);
        expedition.expedier();
        System.out.println("COL-001 : " + expedition.getEtat().getNom());
        essayer(() -> expedition.ajouterTroncon(new TronconSimple(kenitra, rabat, 45)));
        essayer(expedition::retirerTroncon);
        essayer(expedition::expedier);
        System.out.println("COL-001 : " + expedition.getEtat().getNom() + ", "
                + expedition.getItineraire().size() + " tronçons");
        expedition.confirmerLivraison();
        System.out.println("COL-001 : " + expedition.getEtat().getNom());
        essayer(expedition::confirmerLivraison);
        essayer(expedition::expedier);
        System.out.println("COL-001 : " + expedition.getEtat().getNom());

        System.out.println("--- Notifications ---");
        Expedition suivie = Expedition.builder()
                .colis(new Colis("COL-004", 2.0))
                .troncon(new TronconSimple(casablanca, rabat, 90))
                .build();
        TableauDeBord tableauDeBord = new TableauDeBord();
        ServiceInformationClient serviceClient = new ServiceInformationClient();
        suivie.subscribe(tableauDeBord);
        suivie.subscribe(serviceClient);
        suivie.expedier();
        essayer(suivie::expedier);
        suivie.unsubscribe(serviceClient);
        suivie.confirmerLivraison();

        System.out.println("--- Options ---");
        Expedition avecOptions = Expedition.builder()
                .colis(new Colis("COL-005", 4.5))
                .troncon(new TronconSimple(casablanca, rabat, 90))
                .troncon(new TronconSimple(rabat, kenitra, 45))
                .build();
        afficherOptions(avecOptions);

        avecOptions.remplacerTroncon(0, new SuiviRenforce(avecOptions.getItineraire().get(0)));
        avecOptions.remplacerTroncon(1, new ManutentionSpeciale(new SuiviRenforce(avecOptions.getItineraire().get(1))));
        afficherOptions(avecOptions);

        avecOptions.getItineraire().get(1).setPolitiqueTarifaire(new TarifExpress());
        afficherOptions(avecOptions);

        essayer(() -> avecOptions.remplacerTroncon(1, new TronconSimple(casablanca, kenitra, 130)));
        avecOptions.expedier();
        essayer(() -> avecOptions.remplacerTroncon(0, new SuiviRenforce(avecOptions.getItineraire().get(0))));
        afficherOptions(avecOptions);

        System.out.println("--- Contrôle d'accès ---");
        Expedition protegee = Expedition.builder()
                .colis(new Colis("COL-006", 3.0))
                .troncon(new TronconSimple(rabat, kenitra, 45))
                .build();
        protegee.subscribe(new TableauDeBord());
        securite.logout();
        essayer(protegee::expedier);
        System.out.println("COL-006 : " + protegee.getEtat().getNom());
        securite.authenticate("client", "1234");
        essayer(protegee::expedier);
        System.out.println("COL-006 : " + protegee.getEtat().getNom());
        securite.authenticate("agent", "1234");
        protegee.expedier();
        securite.authenticate("client", "1234");
        essayer(protegee::confirmerLivraison);
        System.out.println("COL-006 : " + protegee.getEtat().getNom());
        securite.authenticate("agent", "1234");
        protegee.confirmerLivraison();
        essayer(() -> securite.authenticate("agent", "0000"));

        System.out.println("--- Builder ---");
        Expedition construite = Expedition.builder()
                .colis(new Colis("COL-007", 6.0))
                .troncon(new SuiviRenforce(new TronconSimple(casablanca, rabat, 90)))
                .troncon(new TronconSimple(rabat, kenitra, 45))
                .build();
        afficherOptions(construite);
        essayer(() -> Expedition.builder()
                .colis(new Colis("COL-008", 1.0))
                .troncon(new TronconSimple(casablanca, rabat, 90))
                .troncon(new TronconSimple(casablanca, kenitra, 130))
                .build());
        essayer(() -> Expedition.builder()
                .troncon(new TronconSimple(casablanca, rabat, 90))
                .build());

        System.out.println("--- Registre ---");
        System.out.println("Politiques : " + RegistrePolitiques.getNoms());
        for (String nom : RegistrePolitiques.getNoms()) {
            construite.getItineraire().get(1).setPolitiqueTarifaire(RegistrePolitiques.get(nom));
            System.out.printf(Locale.ROOT, "  %s : %.2f DH%n", nom, construite.estimerCout());
        }
        essayer(() -> RegistrePolitiques.get("Premium"));
    }

    private static void afficherOptions(Expedition expedition) {
        double poids = expedition.getColis().getPoids();
        for (Troncon troncon : expedition.getItineraire()) {
            System.out.printf(Locale.ROOT, "  %s | %s | %.2f DH%n", troncon.getDescription(),
                    troncon.getPolitiqueTarifaire().getClass().getSimpleName(), troncon.calculerCout(poids));
        }
        System.out.printf(Locale.ROOT, "Coût estimé : %.2f DH%n", expedition.estimerCout());
    }

    private static void essayer(Runnable operation) {
        try {
            operation.run();
        } catch (IllegalStateException | IllegalArgumentException | SecurityException e) {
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

    private static void afficherCout(Expedition expedition) {
        double poids = expedition.getColis().getPoids();
        for (Troncon troncon : expedition.getItineraire()) {
            System.out.printf(Locale.ROOT, "  %s -> %s | %s | %.2f DH%n",
                    troncon.getDepart().getNom(), troncon.getArrivee().getNom(),
                    troncon.getPolitiqueTarifaire().getClass().getSimpleName(), troncon.calculerCout(poids));
        }
        System.out.printf(Locale.ROOT, "Coût estimé : %.2f DH%n", expedition.estimerCout());
    }
}
