package ma.enset.expedition.adapter;

public class AncienCalculateur {
    public long prixCentimes(int poidsGrammes, double distanceKm) {
        return Math.round(600 + 10 * distanceKm + 0.12 * poidsGrammes);
    }
}
