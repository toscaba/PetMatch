
package de.petmatch.tierverwaltung;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Speichert Tiere im Arbeitsspeicher (keine Datenbank).
public class TierRepository {

    private final Map<Long, Tier> tiere = new LinkedHashMap<>();
    private long naechsteId = 1;

    public long naechsteId() {
        return naechsteId++;
    }

    public void speichern(Tier tier) {
        tiere.put(tier.getId(), tier);
    }

    // Liefert ein leeres Optional, wenn es kein Tier mit dieser ID gibt.
    public Optional<Tier> finden(Long id) {
        return Optional.ofNullable(id).map(tiere::get);
    }

    public List<Tier> alle() {
        return new ArrayList<>(tiere.values());
    }
}
