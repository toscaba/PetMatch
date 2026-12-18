package de.petmatch.nutzerverwaltung;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NutzerEventTest {

    @Test
    void erfolgreicheRegistrierungErzeugtDomainEvent() {

        NutzerRepository repository = new NutzerRepository();
        List<NutzerRegistriert> events = new ArrayList<>();

        NutzerVerwaltung verwaltung =
                new NutzerVerwaltung(repository);

        verwaltung.beiRegistrierung(events::add);

        Nutzer nutzer = verwaltung.registrieren(
                "Max Mustermann",
                "max@example.com",
                "Test1234!",
                Rolle.INTERESSENT
        );

        assertEquals(1, events.size());
        assertEquals(nutzer.getId(), events.get(0).nutzerId());
        assertNotNull(events.get(0).zeitpunkt());
    }

    @Test
    void ungueltigeRegistrierungErzeugtKeinDomainEvent() {

        NutzerRepository repository = new NutzerRepository();
        List<NutzerRegistriert> events = new ArrayList<>();

        NutzerVerwaltung verwaltung =
                new NutzerVerwaltung(repository);

        verwaltung.beiRegistrierung(events::add);

        assertThrows(IllegalArgumentException.class, () ->
                verwaltung.registrieren(
                        "Max Mustermann",
                        "ungueltige-email",
                        "Test1234!",
                        Rolle.INTERESSENT
                )
        );

        assertTrue(events.isEmpty());
    }

    @Test
    void doppelteRegistrierungErzeugtKeinWeiteresDomainEvent() {

        NutzerRepository repository = new NutzerRepository();
        List<NutzerRegistriert> events = new ArrayList<>();

        NutzerVerwaltung verwaltung =
                new NutzerVerwaltung(repository);

        verwaltung.beiRegistrierung(events::add);

        verwaltung.registrieren(
                "Max Mustermann",
                "max@example.com",
                "Test1234!",
                Rolle.INTERESSENT
        );

        assertThrows(IllegalStateException.class, () ->
                verwaltung.registrieren(
                        "Max Mustermann",
                        "max@example.com",
                        "Test1234!",
                        Rolle.INTERESSENT
                )
        );

        assertEquals(1, events.size());
    }
}
