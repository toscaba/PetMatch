package de.petmatch.nutzerverwaltung;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NutzerAnmeldungEventTest {

    private NutzerVerwaltung verwaltung;
    private Nutzer nutzer;
    private List<NutzerAngemeldet> events;

    @BeforeEach
    void setup() {

        NutzerRepository repository = new NutzerRepository();

        verwaltung = new NutzerVerwaltung(repository);
        events = new ArrayList<>();

        nutzer = verwaltung.registrieren(
                "Max Mustermann",
                "max@example.com",
                "Test1234!",
                Rolle.INTERESSENT
        );

        verwaltung.beiAnmeldung(events::add);
    }

    @Test
    void erfolgreicheAnmeldungErzeugtDomainEvent() {

        String token = verwaltung.anmelden(
                "max@example.com",
                "Test1234!"
        );

        assertNotNull(token);
        assertEquals(1, events.size());
        assertEquals(nutzer.getId(), events.get(0).nutzerId());
        assertNotNull(events.get(0).zeitpunkt());
    }

    @Test
    void falschesPasswortErzeugtKeinDomainEvent() {

        assertThrows(IllegalArgumentException.class, () ->
                verwaltung.anmelden(
                        "max@example.com",
                        "FalschesPasswort"
                )
        );

        assertTrue(events.isEmpty());
    }

    @Test
    void unbekannteEmailErzeugtKeinDomainEvent() {

        assertThrows(IllegalArgumentException.class, () ->
                verwaltung.anmelden(
                        "unbekannt@example.com",
                        "Test1234!"
                )
        );

        assertTrue(events.isEmpty());
    }

    @Test
    void mehrereAnmeldungenErzeugenEigeneDomainEvents() {

        verwaltung.anmelden(
                "max@example.com",
                "Test1234!"
        );

        verwaltung.anmelden(
                "max@example.com",
                "Test1234!"
        );

        assertEquals(2, events.size());

        assertEquals(nutzer.getId(), events.get(0).nutzerId());
        assertEquals(nutzer.getId(), events.get(1).nutzerId());

        assertNotSame(events.get(0), events.get(1));
    }
}