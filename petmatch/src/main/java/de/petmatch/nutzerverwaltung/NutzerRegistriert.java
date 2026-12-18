package de.petmatch.nutzerverwaltung;

import java.time.Instant;

public record NutzerRegistriert(
        Long nutzerId,
        Instant zeitpunkt
) {
}