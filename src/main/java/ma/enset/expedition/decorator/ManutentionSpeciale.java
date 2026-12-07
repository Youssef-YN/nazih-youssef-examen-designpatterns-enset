package ma.enset.expedition.decorator;

import ma.enset.expedition.model.Troncon;

public class ManutentionSpeciale extends OptionTroncon {
    public ManutentionSpeciale(Troncon troncon) {
        super(troncon);
    }

    @Override
    public String getDescription() {
        return troncon.getDescription() + " + manutention spéciale";
    }

    @Override
    public double calculerCout(double poids) {
        return troncon.calculerCout(poids) + 7;
    }
}
