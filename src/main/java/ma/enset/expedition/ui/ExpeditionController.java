package ma.enset.expedition.ui;

import java.util.List;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import ma.enset.expedition.aspects.SecurityContext;
import ma.enset.expedition.decorator.ManutentionSpeciale;
import ma.enset.expedition.decorator.SuiviRenforce;
import ma.enset.expedition.model.Colis;
import ma.enset.expedition.model.Expedition;
import ma.enset.expedition.model.Site;
import ma.enset.expedition.model.Troncon;
import ma.enset.expedition.model.TronconSimple;
import ma.enset.expedition.model.TypeSite;
import ma.enset.expedition.observer.Observable;
import ma.enset.expedition.observer.Observer;
import ma.enset.expedition.observer.ServiceInformationClient;
import ma.enset.expedition.observer.TableauDeBord;
import ma.enset.expedition.tarif.RegistrePolitiques;

public class ExpeditionController implements Observer {
    private static final String SUIVI_RENFORCE = "Suivi renforcé (+3 DH)";
    private static final String MANUTENTION_SPECIALE = "Manutention spéciale (+7 DH)";

    @FXML
    private TextField referenceField;
    @FXML
    private TextField poidsField;
    @FXML
    private ComboBox<Site> departCombo;
    @FXML
    private ComboBox<Site> arriveeCombo;
    @FXML
    private TextField distanceField;
    @FXML
    private ComboBox<String> politiqueCombo;
    @FXML
    private ComboBox<String> optionCombo;
    @FXML
    private ComboBox<String> utilisateurCombo;
    @FXML
    private ListView<String> itineraireList;
    @FXML
    private ListView<String> journalList;
    @FXML
    private Label etatLabel;
    @FXML
    private Label coutLabel;
    @FXML
    private Label utilisateurLabel;

    private final SecurityContext securite = SecurityContext.getInstance();
    private final TableauDeBord tableauDeBord = new TableauDeBord();
    private final ServiceInformationClient serviceClient = new ServiceInformationClient();
    private Expedition expedition;

    @FXML
    public void initialize() {
        List<Site> sites = List.of(
                new Site("CAS", "Casablanca", TypeSite.DEPOT),
                new Site("RAB", "Rabat", TypeSite.CENTRE_TRI),
                new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS),
                new Site("FES", "Fès", TypeSite.CENTRE_TRI),
                new Site("TNG", "Tanger", TypeSite.POINT_RELAIS));
        StringConverter<Site> converter = new StringConverter<>() {
            @Override
            public String toString(Site site) {
                return site == null ? "" : site.getNom() + " (" + site.getType() + ")";
            }

            @Override
            public Site fromString(String texte) {
                return null;
            }
        };
        departCombo.setConverter(converter);
        arriveeCombo.setConverter(converter);
        departCombo.getItems().setAll(sites);
        arriveeCombo.getItems().setAll(sites);
        departCombo.setValue(sites.get(0));
        arriveeCombo.setValue(sites.get(1));
        distanceField.setText("90");
        referenceField.setText("COL-100");
        poidsField.setText("4.5");

        politiqueCombo.getItems().setAll(RegistrePolitiques.getNoms());
        politiqueCombo.getSelectionModel().selectFirst();
        optionCombo.getItems().setAll(SUIVI_RENFORCE, MANUTENTION_SPECIALE);
        optionCombo.getSelectionModel().selectFirst();
        utilisateurCombo.getItems().setAll("anonyme", "agent", "client");
        utilisateurCombo.getSelectionModel().selectFirst();
        securite.logout();
        rafraichir();
    }

    @FXML
    private void nouvelleExpedition() {
        executer(() -> {
            Colis colis = new Colis(referenceField.getText().trim(), lireNombre(poidsField, "Poids"));
            if (expedition != null) {
                expedition.unsubscribe(this);
                expedition.unsubscribe(tableauDeBord);
                expedition.unsubscribe(serviceClient);
            }
            expedition = Expedition.builder().colis(colis).build();
            expedition.subscribe(this);
            expedition.subscribe(tableauDeBord);
            expedition.subscribe(serviceClient);
            journaliser("Nouvelle expédition : " + colis.getReference());
        });
    }

    @FXML
    private void ajouterTroncon() {
        executer(() -> {
            Expedition courante = expeditionCourante();
            if (departCombo.getValue() == null || arriveeCombo.getValue() == null) {
                throw new IllegalArgumentException("Choisir le départ et l'arrivée");
            }
            Troncon troncon = new TronconSimple(departCombo.getValue(), arriveeCombo.getValue(),
                    lireNombre(distanceField, "Distance"));
            troncon.setPolitiqueTarifaire(RegistrePolitiques.get(politiqueCombo.getValue()));
            courante.ajouterTroncon(troncon);
            departCombo.setValue(arriveeCombo.getValue());
            journaliser("Tronçon ajouté : " + troncon.getDescription());
        });
    }

    @FXML
    private void retirerTroncon() {
        executer(() -> {
            expeditionCourante().retirerTroncon();
            journaliser("Dernier tronçon retiré");
        });
    }

    @FXML
    private void ajouterOption() {
        executer(() -> {
            Expedition courante = expeditionCourante();
            int index = indexSelectionne();
            Troncon troncon = courante.getItineraire().get(index);
            Troncon avecOption = SUIVI_RENFORCE.equals(optionCombo.getValue())
                    ? new SuiviRenforce(troncon)
                    : new ManutentionSpeciale(troncon);
            courante.remplacerTroncon(index, avecOption);
            journaliser("Option ajoutée : " + avecOption.getDescription());
        });
    }

    @FXML
    private void changerPolitique() {
        executer(() -> {
            Troncon troncon = expeditionCourante().getItineraire().get(indexSelectionne());
            troncon.setPolitiqueTarifaire(RegistrePolitiques.get(politiqueCombo.getValue()));
            journaliser("Politique " + politiqueCombo.getValue() + " : " + troncon.getDescription());
        });
    }

    @FXML
    private void expedier() {
        executer(() -> expeditionCourante().expedier());
    }

    @FXML
    private void confirmerLivraison() {
        executer(() -> expeditionCourante().confirmerLivraison());
    }

    @FXML
    private void changerUtilisateur() {
        executer(() -> {
            String utilisateur = utilisateurCombo.getValue();
            if (utilisateur == null || utilisateur.equals("anonyme")) {
                securite.logout();
            } else {
                securite.authenticate(utilisateur, "1234");
            }
            journaliser("Utilisateur : " + securite.getUsername());
        });
    }

    @Override
    public void update(Observable source) {
        if (source instanceof Expedition courante) {
            journaliser("Notification : " + courante.getColis().getReference() + " est " + courante.getEtat().getNom());
        }
    }

    private void executer(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            journaliser("Erreur : " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        } finally {
            rafraichir();
        }
    }

    private void rafraichir() {
        utilisateurLabel.setText("Utilisateur : " + securite.getUsername());
        int selection = itineraireList.getSelectionModel().getSelectedIndex();
        if (expedition == null) {
            itineraireList.getItems().clear();
            etatLabel.setText("État : -");
            coutLabel.setText("Coût estimé : -");
            return;
        }
        double poids = expedition.getColis().getPoids();
        List<Troncon> itineraire = expedition.getItineraire();
        itineraireList.getItems().clear();
        for (int i = 0; i < itineraire.size(); i++) {
            Troncon troncon = itineraire.get(i);
            itineraireList.getItems().add(String.format(Locale.ROOT, "%d. %s | %.0f km | %s | %.2f DH", i + 1,
                    troncon.getDescription(), troncon.getDistance(),
                    troncon.getPolitiqueTarifaire().getClass().getSimpleName(), troncon.calculerCout(poids)));
        }
        if (selection >= 0 && selection < itineraire.size()) {
            itineraireList.getSelectionModel().select(selection);
        }
        etatLabel.setText(expedition.getColis().getReference() + " : " + expedition.getEtat().getNom());
        coutLabel.setText(expedition.estValide()
                ? String.format(Locale.ROOT, "Coût estimé : %.2f DH", expedition.estimerCout())
                : "Coût estimé : -");
    }

    private Expedition expeditionCourante() {
        if (expedition == null) {
            throw new IllegalStateException("Créer d'abord une expédition");
        }
        return expedition;
    }

    private int indexSelectionne() {
        int index = itineraireList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            throw new IllegalStateException("Sélectionner un tronçon dans l'itinéraire");
        }
        return index;
    }

    private double lireNombre(TextField champ, String nom) {
        try {
            return Double.parseDouble(champ.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nom + " invalide");
        }
    }

    private void journaliser(String message) {
        journalList.getItems().add(message);
        journalList.scrollTo(journalList.getItems().size() - 1);
    }
}
