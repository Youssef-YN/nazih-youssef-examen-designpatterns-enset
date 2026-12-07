package ma.enset.expedition.adapter;

import java.util.Objects;
import ma.enset.expedition.tarif.PolitiqueTarifaire;

public class AncienCalculateurAdapter implements PolitiqueTarifaire {
    private final AncienCalculateur ancienCalculateur;

    public AncienCalculateurAdapter(AncienCalculateur ancienCalculateur) {
        this.ancienCalculateur = Objects.requireNonNull(ancienCalculateur);
    }

    @Override
    public double calculerCout(double poids, double distance) {
        int poidsGrammes = (int) Math.round(poids * 1000);
        return ancienCalculateur.prixCentimes(poidsGrammes, distance) / 100.0;
    }
}
