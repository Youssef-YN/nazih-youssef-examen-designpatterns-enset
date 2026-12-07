package ma.enset.expedition.decorator;

import ma.enset.expedition.model.Troncon;

public class SuiviRenforce extends OptionTroncon {
    public SuiviRenforce(Troncon troncon) {
        super(troncon);
    }

    @Override
    public String getDescription() {
        return troncon.getDescription() + " + suivi renforcé";
    }

    @Override
    public double calculerCout(double poids) {
        return troncon.calculerCout(poids) + 3;
    }
}
