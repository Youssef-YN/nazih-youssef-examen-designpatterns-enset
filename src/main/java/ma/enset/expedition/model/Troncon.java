package ma.enset.expedition.model;

import ma.enset.expedition.tarif.PolitiqueTarifaire;

public abstract class Troncon {
    public abstract Site getDepart();

    public abstract Site getArrivee();

    public abstract double getDistance();

    public abstract PolitiqueTarifaire getPolitiqueTarifaire();

    public abstract void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire);

    public abstract double calculerCout(double poids);

    public abstract String getDescription();
}
