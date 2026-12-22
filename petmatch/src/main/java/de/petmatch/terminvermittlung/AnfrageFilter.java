package de.petmatch.terminvermittlung;

import java.util.Objects;

@FunctionalInterface
public interface AnfrageFilter {

    boolean passt(Terminanfrage anfrage);   // die eine abstrakte Methode

    default AnfrageFilter und(AnfrageFilter anderer) {
        return anfrage -> passt(anfrage) && anderer.passt(anfrage);
    }

    static AnfrageFilter fuerTier(Long tierId) {
        return anfrage -> Objects.equals(anfrage.getTierId(), tierId);
    }

    static AnfrageFilter vonNutzer(Long nutzerId) {
        return anfrage -> Objects.equals(anfrage.getNutzerId(), nutzerId);
    }

    static AnfrageFilter offen() {
        return anfrage -> anfrage.getStatus() == TerminStatus.ANGEFRAGT;
    }
}