package ma.enset.expedition.decorator;

import java.util.Objects;
import ma.enset.expedition.model.Site;
import ma.enset.expedition.model.Troncon;
import ma.enset.expedition.tarif.PolitiqueTarifaire;

public abstract class OptionTroncon extends Troncon {
    protected final Troncon troncon;

    protected OptionTroncon(Troncon troncon) {
        this.troncon = Objects.requireNonNull(troncon);
    }

    @Override
    public Site getDepart() {
        return troncon.getDepart();
    }

    @Override
    public Site getArrivee() {
        return troncon.getArrivee();
    }

    @Override
    public double getDistance() {
        return troncon.getDistance();
    }

    @Override
    public PolitiqueTarifaire getPolitiqueTarifaire() {
        return troncon.getPolitiqueTarifaire();
    }

    @Override
    public void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        troncon.setPolitiqueTarifaire(politiqueTarifaire);
    }

    @Override
    public abstract String getDescription();
}
