package ma.enset.expedition.tarif;

public class TarifStandard implements PolitiqueTarifaire {
    @Override
    public double calculerCout(double poids, double distance) {
        return 5 + 0.08 * distance + 1.50 * poids;
    }
}
