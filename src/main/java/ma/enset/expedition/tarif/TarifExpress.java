package ma.enset.expedition.tarif;

public class TarifExpress implements PolitiqueTarifaire {
    @Override
    public double calculerCout(double poids, double distance) {
        return 10 + 0.12 * distance + 2 * poids;
    }
}
