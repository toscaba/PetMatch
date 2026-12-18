package de.petmatch.nutzerverwaltung;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NutzerStatistikTest {

    private NutzerVerwaltung verwaltung;
    private NutzerStatistik statistik;

    @BeforeEach
    void setup() {

        verwaltung = new NutzerVerwaltung(
                new NutzerRepository()
        );

        statistik = new NutzerStatistik(verwaltung);
    }

    @Test
    void statistikIstAnfangsLeer() {

        assertEquals(0, statistik.getRegistrierungen());
        assertEquals(0, statistik.getAnmeldungen());
    }

    @Test
    void erfolgreicheRegistrierungWirdGezaehlt() {

        verwaltung.registrieren(
                "Max Mustermann",
                "max@example.com",
                "Test1234!",
                Rolle.INTERESSENT
        );

        assertEquals(1, statistik.getRegistrierungen());
    }

    @Test
    void fehlgeschlageneRegistrierungWirdNichtGezaehlt() {

        assertThrows(IllegalArgumentException.class, () ->
                verwaltung.registrieren(
                        "Max Mustermann",
                        "ungueltige-email",
                        "Test1234!",
                        Rolle.INTERESSENT
                )
        );

        assertEquals(0, statistik.getRegistrierungen());
    }

    @Test
    void erfolgreicheAnmeldungWirdGezaehlt() {

        Nutzer nutzer = verwaltung.registrieren(
                "Max Mustermann",
                "max@example.com",
                "Test1234!",
                Rolle.INTERESSENT
        );

        verwaltung.anmelden(
                "max@example.com",
                "Test1234!"
        );

        assertEquals(1, statistik.getAnmeldungen());

        assertNotNull(
                statistik.getLetzteAnmeldung(nutzer.getId())
        );
    }

    @Test
    void fehlgeschlageneAnmeldungWirdNichtGezaehlt() {

        Nutzer nutzer = verwaltung.registrieren(
                "Max Mustermann",
                "max@example.com",
                "Test1234!",
                Rolle.INTERESSENT
        );

        assertThrows(IllegalArgumentException.class, () ->
                verwaltung.anmelden(
                        "max@example.com",
                        "FalschesPasswort"
                )
        );

        assertEquals(0, statistik.getAnmeldungen());

        assertNull(
                statistik.getLetzteAnmeldung(nutzer.getId())
        );
    }

    @Test
    void mehrereAnmeldungenWerdenGezaehlt() {

        verwaltung.registrieren(
                "Max Mustermann",
                "max@example.com",
                "Test1234!",
                Rolle.INTERESSENT
        );

        verwaltung.anmelden(
                "max@example.com",
                "Test1234!"
        );

        verwaltung.anmelden(
                "max@example.com",
                "Test1234!"
        );

        assertEquals(2, statistik.getAnmeldungen());
    }
}