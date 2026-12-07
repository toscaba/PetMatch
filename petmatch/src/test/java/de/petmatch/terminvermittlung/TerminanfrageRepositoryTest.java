package de.petmatch.terminvermittlung;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TerminanfrageRepositoryTest {

    private static final LocalDateTime MORGEN = LocalDateTime.now().plusDays(1);


    // TEST 1: Eine Anfrage kann gespeichert und wiedergefunden werden.
    @Test
    void anfrageKannGespeichertWerden() {
        TerminanfrageRepository repository = new TerminanfrageRepository();
        Terminanfrage anfrage = anfrage(1L, 5L, 20L);

        repository.speichern(anfrage);

        assertEquals(anfrage, repository.finden(1L));
    }


    // TEST 2: Eine unbekannte ID liefert null.
    @Test
    void unbekannteIdLiefertNull() {
        TerminanfrageRepository repository = new TerminanfrageRepository();

        assertNull(repository.finden(99L));
    }


    // TEST 3: Ein neues Repository ist leer.
    @Test
    void neuesRepositoryIstLeer() {
        TerminanfrageRepository repository = new TerminanfrageRepository();

        assertTrue(repository.alle().isEmpty());
    }


    // TEST 4: IDs werden fortlaufend vergeben.
    @Test
    void idsWerdenFortlaufendVergeben() {
        TerminanfrageRepository repository = new TerminanfrageRepository();

        assertEquals(1L, repository.naechsteId());
        assertEquals(2L, repository.naechsteId());
        assertEquals(3L, repository.naechsteId());
    }


    // TEST 5: Alle gespeicherten Anfragen können abgerufen werden.
    @Test
    void alleAnfragenKoennenAbgerufenWerden() {
        TerminanfrageRepository repository = new TerminanfrageRepository();
        Terminanfrage anfrage1 = anfrage(1L, 5L, 20L);
        Terminanfrage anfrage2 = anfrage(2L, 6L, 21L);

        repository.speichern(anfrage1);
        repository.speichern(anfrage2);

        assertEquals(2, repository.alle().size());
        assertTrue(repository.alle().contains(anfrage1));
        assertTrue(repository.alle().contains(anfrage2));
    }


    // TEST 6: Der Vermittler sieht nur die Anfragen zu seinem Tier.
    @Test
    void anfragenKoennenNachTierGefundenWerden() {
        TerminanfrageRepository repository = new TerminanfrageRepository();
        Terminanfrage fuerBello1 = anfrage(1L, 5L, 20L);
        Terminanfrage fuerBello2 = anfrage(2L, 5L, 21L);
        Terminanfrage fuerMimi = anfrage(3L, 6L, 20L);

        repository.speichern(fuerBello1);
        repository.speichern(fuerBello2);
        repository.speichern(fuerMimi);

        assertEquals(2, repository.findenNachTier(5L).size());
        assertFalse(repository.findenNachTier(5L).contains(fuerMimi));
    }


    // TEST 7: Der Interessent sieht nur seine eigenen Anfragen.
    @Test
    void anfragenKoennenNachNutzerGefundenWerden() {
        TerminanfrageRepository repository = new TerminanfrageRepository();
        Terminanfrage vonAnna = anfrage(1L, 5L, 20L);
        Terminanfrage vonBen = anfrage(2L, 5L, 21L);

        repository.speichern(vonAnna);
        repository.speichern(vonBen);

        assertEquals(1, repository.findenNachNutzer(20L).size());
        assertTrue(repository.findenNachNutzer(20L).contains(vonAnna));
    }


    // TEST 8: Eine fehlende Anfrage wird abgelehnt.
    @Test
    void fehlendeAnfrageWirdAbgelehnt() {
        TerminanfrageRepository repository = new TerminanfrageRepository();

        assertThrows(IllegalArgumentException.class, () ->
                repository.speichern(null)
        );
    }


    // TEST 9: Eine Anfrage ohne ID wird abgelehnt.
    @Test
    void anfrageOhneIdWirdAbgelehnt() {
        TerminanfrageRepository repository = new TerminanfrageRepository();
        Terminanfrage ohneId = anfrage(null, 5L, 20L);

        assertThrows(IllegalArgumentException.class, () ->
                repository.speichern(ohneId)
        );
        assertTrue(repository.alle().isEmpty());
    }


    // TEST 10: Die zurückgegebene Liste verändert das Repository nicht.
    @Test
    void zurueckgegebeneListeVeraendertRepositoryNicht() {
        TerminanfrageRepository repository = new TerminanfrageRepository();
        repository.speichern(anfrage(1L, 5L, 20L));

        repository.alle().clear();

        assertEquals(1, repository.alle().size());
    }


    // Hilfsmethode: Erstellt eine Anfrage mit den angegebenen IDs.
    private Terminanfrage anfrage(Long id, Long tierId, Long nutzerId) {
        return new Terminanfrage(id, tierId, nutzerId, MORGEN);
    }
}