
package de.petmatch.tierverwaltung;

import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class TierVerwaltung {

    // Liste aller verwalteten Tiere
    private final List<Tier> tiere;

    // Konstruktor: Übernimmt die Tierprofile
    public TierVerwaltung(List<Tier> tiere) {
        this.tiere = List.copyOf(tiere);
    }

    // Gibt ausschließlich verfügbare Tiere zurück.
    public List<Tier> getVerfuegbareTiere() {

        return tiere.stream()
            .filter(tier ->
                tier.getStatus() == TierStatus.ZU_VERMITTELN
            )
            .toList();
    }

    // Gruppierung: Namen der verfügbaren Tiere je Tierart.
    public Map<String, List<String>> verfuegbareNamenNachTierart() {

        return getVerfuegbareTiere().stream()
                .collect(Collectors.groupingBy(
                        Tier::getTierart,
                        TreeMap::new,
                        Collectors.mapping(Tier::getName, Collectors.toList())
                ));
    }

    // Aggregation: Durchschnittsalter der verfügbaren Tiere.
    // Leer, wenn es keine verfügbaren Tiere gibt.
    public OptionalDouble durchschnittsalterVerfuegbarerTiere() {

        return getVerfuegbareTiere().stream()
                .mapToInt(Tier::getAlter)
                .average();
    }
}
