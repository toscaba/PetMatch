package de.petmatch.terminvermittlung;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

// Speichert Terminanfragen im Arbeitsspeicher.
public class TerminanfrageRepository {

    private final Map<Long, Terminanfrage> anfragen = new LinkedHashMap<>();
    private long naechsteId = 1;

    public long naechsteId() {
        return naechsteId++;
    }

    // Speichert eine neue oder geänderte Anfrage.
    public void speichern(Terminanfrage anfrage) {

        if (anfrage == null) {
            throw new IllegalArgumentException(
                    "Die Terminanfrage darf nicht fehlen."
            );
        }

        if (anfrage.getId() == null) {
            throw new IllegalArgumentException(
                    "Die Terminanfrage braucht eine ID."
            );
        }

        anfragen.put(anfrage.getId(), anfrage);
    }

    // Gibt null zurück, wenn es keine Anfrage mit dieser ID gibt.
    public Terminanfrage finden(long id) {
        return anfragen.get(id);
    }

    public List<Terminanfrage> alle() {
        return new ArrayList<>(anfragen.values());
    }

    // Alle Anfragen zu einem Tier, z. B. für die Übersicht des Vermittlers.
    public List<Terminanfrage> findenNachTier(Long tierId) {
        List<Terminanfrage> ergebnis = new ArrayList<>();

        for (Terminanfrage anfrage : anfragen.values()) {
            if (Objects.equals(anfrage.getTierId(), tierId)) {
                ergebnis.add(anfrage);
            }
        }

        return ergebnis;
    }

    // Alle Anfragen eines Nutzers, z. B. für die Übersicht des Interessenten.
    public List<Terminanfrage> findenNachNutzer(Long nutzerId) {
        List<Terminanfrage> ergebnis = new ArrayList<>();

        for (Terminanfrage anfrage : anfragen.values()) {
            if (Objects.equals(anfrage.getNutzerId(), nutzerId)) {
                ergebnis.add(anfrage);
            }
        }

        return ergebnis;
    }
}