package ma.enset.expedition.observer;

import java.util.Locale;
import ma.enset.expedition.model.Expedition;

public class TableauDeBord implements Observer {
    @Override
    public void update(Observable source) {
        if (source instanceof Expedition expedition) {
            System.out.printf(Locale.ROOT, "Tableau de bord : %s | %s | %.2f DH%n",
                    expedition.getColis().getReference(), expedition.getEtat().getNom(), expedition.estimerCout());
        }
    }
}
