package ma.enset.expedition.tarif;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import ma.enset.expedition.adapter.AncienCalculateur;
import ma.enset.expedition.adapter.AncienCalculateurAdapter;

public final class RegistrePolitiques {
    private static final Map<String, PolitiqueTarifaire> POLITIQUES = new LinkedHashMap<>();

    static {
        POLITIQUES.put("Standard", new TarifStandard());
        POLITIQUES.put("Express", new TarifExpress());
        POLITIQUES.put("Ancien calculateur", new AncienCalculateurAdapter(new AncienCalculateur()));
    }

    private RegistrePolitiques() {
    }

    public static PolitiqueTarifaire get(String nom) {
        PolitiqueTarifaire politique = POLITIQUES.get(nom);
        if (politique == null) {
            throw new IllegalArgumentException("Politique inconnue : " + nom);
        }
        return politique;
    }

    public static Set<String> getNoms() {
        return Collections.unmodifiableSet(POLITIQUES.keySet());
    }
}
