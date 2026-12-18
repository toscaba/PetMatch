package de.petmatch.nutzerverwaltung;

import java.time.Instant;

public record NutzerAngemeldet(
        Long nutzerId,
        Instant zeitpunkt
) {
}