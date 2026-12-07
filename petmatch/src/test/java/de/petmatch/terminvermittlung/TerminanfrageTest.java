package de.petmatch.terminvermittlung;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TerminanfrageTest {

    // Ein Termin in der Zukunft, den wir in den Tests verwenden
    private static final LocalDateTime MORGEN = LocalDateTime.now().plusDays(1);


    // TEST 1: Eine gültige Terminanfrage wird erstellt.
    @Test
    void testTerminanfrageErstellen() {
        Terminanfrage anfrage = new Terminanfrage(1L, 5L, 20L, MORGEN);

        assertEquals(1L, anfrage.getId());
        assertEquals(5L, anfrage.getTierId());
        assertEquals(20L, anfrage.getNutzerId());
        assertEquals(MORGEN, anfrage.getWunschtermin());
    }


    // TEST 2: Eine neue Anfrage hat automatisch den Status ANGEFRAGT.
    @Test
    void testAnfangsstatus() {
        Terminanfrage anfrage = neueAnfrage();

        assertEquals(TerminStatus.ANGEFRAGT, anfrage.getStatus());
    }


    // TEST 3: Ohne Wunschtermin ist keine Anfrage möglich.
    @Test
    void testWunschterminNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new Terminanfrage(1L, 5L, 20L, null)
        );
    }


    // TEST 4: Ein Wunschtermin in der Vergangenheit ist nicht erlaubt.
    @Test
    void testWunschterminInVergangenheit() {
        LocalDateTime gestern = LocalDateTime.now().minusDays(1);

        assertThrows(IllegalArgumentException.class, () ->
                new Terminanfrage(1L, 5L, 20L, gestern)
        );
    }
    // TEST 5: Eine angefragte Anfrage kann bestätigt werden.
    @Test
    void testBestaetigen() {
        Terminanfrage anfrage = neueAnfrage();

        anfrage.bestaetigen();

        assertEquals(TerminStatus.BESTAETIGT, anfrage.getStatus());
    }


    // TEST 6: Eine angefragte Anfrage kann abgelehnt werden.
    @Test
    void testAblehnen() {
        Terminanfrage anfrage = neueAnfrage();

        anfrage.ablehnen();

        assertEquals(TerminStatus.ABGELEHNT, anfrage.getStatus());
    }


    // TEST 7: Eine angefragte Anfrage kann zurückgezogen werden.
    @Test
    void testZurueckziehen() {
        Terminanfrage anfrage = neueAnfrage();

        anfrage.zurueckziehen();

        assertEquals(TerminStatus.ZURUECKGEZOGEN, anfrage.getStatus());
    }


    // TEST 8: Eine bestätigte Anfrage kann nicht mehr zurückgezogen werden.
    @Test
    void testZurueckziehenNachBestaetigung() {
        Terminanfrage anfrage = neueAnfrage();
        anfrage.bestaetigen();

        assertThrows(IllegalStateException.class, anfrage::zurueckziehen);

        // Der Status bleibt unverändert.
        assertEquals(TerminStatus.BESTAETIGT, anfrage.getStatus());
    }


    // TEST 9: Eine abgelehnte Anfrage kann nicht mehr bestätigt werden.
    @Test
    void testBestaetigenNachAblehnung() {
        Terminanfrage anfrage = neueAnfrage();
        anfrage.ablehnen();

        assertThrows(IllegalStateException.class, anfrage::bestaetigen);

        assertEquals(TerminStatus.ABGELEHNT, anfrage.getStatus());
    }


    // TEST 10: Eine Anfrage kann nicht zweimal bestätigt werden.
    @Test
    void testDoppelteBestaetigung() {
        Terminanfrage anfrage = neueAnfrage();
        anfrage.bestaetigen();

        assertThrows(IllegalStateException.class, anfrage::bestaetigen);
    }

    // Hilfsmethode: Erstellt eine gültige Standard-Anfrage.
    private Terminanfrage neueAnfrage() {
        return new Terminanfrage(1L, 5L, 20L, MORGEN);
    }
}