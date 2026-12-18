package de.petmatch.aspects;

import de.petmatch.nutzerverwaltung.NutzerRepository;
import de.petmatch.nutzerverwaltung.NutzerVerwaltung;
import de.petmatch.nutzerverwaltung.Rolle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class LoggingAspectTest {

    private final Logger logger =
            Logger.getLogger(LoggingAspect.class.getName());

    private final List<LogRecord> logEintraege =
            new ArrayList<>();

    private Handler handler;
    private Level vorherigesLevel;
    private NutzerVerwaltung verwaltung;

    @BeforeEach
    void vorbereiten() {

        verwaltung = new NutzerVerwaltung(
                new NutzerRepository()
        );

        vorherigesLevel = logger.getLevel();

        handler = new Handler() {

            @Override
            public void publish(LogRecord record) {
                logEintraege.add(record);
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };

        handler.setLevel(Level.ALL);
        logger.setLevel(Level.ALL);
        logger.addHandler(handler);
    }

    @AfterEach
    void aufraeumen() {

        logger.removeHandler(handler);
        logger.setLevel(vorherigesLevel);
        handler.close();
    }

    @Test
    void methodenaufrufWirdProtokolliert() {

        verwaltung.registrieren(
                "Max Mustermann",
                "max@example.com",
                "Test1234!",
                Rolle.INTERESSENT
        );

        assertTrue(logEintraege.stream().anyMatch(
                eintrag ->
                        eintrag.getLevel() == Level.INFO
                        && eintrag.getMessage().contains(
                                "NutzerVerwaltung.registrieren"
                        )
        ));
    }

    @Test
    void exceptionWirdProtokolliert() {

        assertThrows(
                IllegalArgumentException.class,
                () -> verwaltung.anmelden(
                        "unbekannt@example.com",
                        "Test1234!"
                )
        );

        assertTrue(logEintraege.stream().anyMatch(
                eintrag ->
                        eintrag.getLevel() == Level.WARNING
                        && eintrag.getMessage().contains(
                                "NutzerVerwaltung.anmelden"
                        )
                        && eintrag.getMessage().contains(
                                "IllegalArgumentException"
                        )
        ));
    }

    @Test
    void exceptionWirdWeitergegeben() {

        IllegalArgumentException fehler = assertThrows(
                IllegalArgumentException.class,
                () -> verwaltung.anmelden(
                        "unbekannt@example.com",
                        "Test1234!"
                )
        );

        assertEquals(
                "E-Mail-Adresse oder Passwort ungueltig.",
                fehler.getMessage()
        );
    }

    @Test
    void sensibleDatenWerdenNichtProtokolliert() {

        String name = "Max Mustermann";
        String email = "max@example.com";
        String passwort = "Test1234!";

        verwaltung.registrieren(
                name,
                email,
                passwort,
                Rolle.INTERESSENT
        );

        String token = verwaltung.anmelden(
                email,
                passwort
        );

        verwaltung.abmelden(token);

        assertFalse(logEintraege.isEmpty());

        for (LogRecord eintrag : logEintraege) {

            String nachricht = eintrag.getMessage();

            assertFalse(nachricht.contains(name));
            assertFalse(nachricht.contains(email));
            assertFalse(nachricht.contains(passwort));
            assertFalse(nachricht.contains(token));

            assertNull(eintrag.getThrown());
            assertNull(eintrag.getParameters());
        }
    }

    @Test
    void erfolgreicheMethodeErzeugtKeineWarnung() {

        verwaltung.registrieren(
                "Max Mustermann",
                "max@example.com",
                "Test1234!",
                Rolle.INTERESSENT
        );

        assertFalse(logEintraege.isEmpty());

        assertFalse(logEintraege.stream().anyMatch(
                eintrag ->
                        eintrag.getLevel().intValue()
                        >= Level.WARNING.intValue()
        ));
    }
}