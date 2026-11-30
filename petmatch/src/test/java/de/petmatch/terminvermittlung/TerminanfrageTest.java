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


    // Hilfsmethode: Erstellt eine gültige Standard-Anfrage.
    private Terminanfrage neueAnfrage() {
        return new Terminanfrage(1L, 5L, 20L, MORGEN);
    }
}