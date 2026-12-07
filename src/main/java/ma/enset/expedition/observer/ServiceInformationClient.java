package ma.enset.expedition.observer;

import ma.enset.expedition.model.Expedition;

public class ServiceInformationClient implements Observer {
    @Override
    public void update(Observable source) {
        if (source instanceof Expedition expedition) {
            System.out.println("Service client : le colis " + expedition.getColis().getReference()
                    + " est maintenant " + expedition.getEtat().getNom());
        }
    }
}
