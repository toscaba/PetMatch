package de.petmatch.nutzerverwaltung;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class NutzerStatistik {

    private final AtomicLong registrierungen =
            new AtomicLong();

    private final AtomicLong anmeldungen =
            new AtomicLong();

    private final Map<Long, Instant> letzteAnmeldungen =
            new ConcurrentHashMap<>();

    public NutzerStatistik(NutzerVerwaltung verwaltung) {

        verwaltung.beiRegistrierung(
                this::registrierungVerarbeiten
        );

        verwaltung.beiAnmeldung(
                this::anmeldungVerarbeiten
        );
    }

    private void registrierungVerarbeiten(
            NutzerRegistriert event) {

        registrierungen.incrementAndGet();
    }

    private void anmeldungVerarbeiten(
            NutzerAngemeldet event) {

        anmeldungen.incrementAndGet();

        letzteAnmeldungen.merge(
                event.nutzerId(),
                event.zeitpunkt(),
                (bisher, neu) ->
                        bisher.isAfter(neu) ? bisher : neu
        );
    }

    public long getRegistrierungen() {
        return registrierungen.get();
    }

    public long getAnmeldungen() {
        return anmeldungen.get();
    }

    public Instant getLetzteAnmeldung(Long nutzerId) {
        return letzteAnmeldungen.get(nutzerId);
    }
}