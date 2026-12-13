package de.petmatch.terminvermittlung;

import de.petmatch.tierverwaltung.Tier;
import de.petmatch.tierverwaltung.TierRepository;
import de.petmatch.tierverwaltung.TierStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TerminVerwaltungTest {

    private static final LocalDateTime MORGEN = LocalDateTime.now().plusDays(1);
    private static final Long ANNA = 20L;
    private static final Long BEN = 21L;

    private TerminanfrageRepository anfrageRepository;
    private TierRepository tierRepository;
    private TerminVerwaltung verwaltung;
    private Tier bello;


    // Wird vor jedem Test ausgeführt: frische Repositories und ein verfügbares Tier.
    @BeforeEach
    void vorbereiten() {
        anfrageRepository = new TerminanfrageRepository();
        tierRepository = new TierRepository();
        verwaltung = new TerminVerwaltung(anfrageRepository, tierRepository);

        bello = new Tier(5L, 1L, "Bello", "Hund", "Labrador", 3, "verspielt", null);
        tierRepository.speichern(bello);
    }


    // TEST 1: Eine Anfrage für ein verfügbares Tier kann gestellt werden.
    @Test
    void anfrageKannGestelltWerden() {
        Terminanfrage anfrage = verwaltung.anfrageStellen(5L, ANNA, MORGEN);

        assertEquals(TerminStatus.ANGEFRAGT, anfrage.getStatus());
        assertEquals(anfrage, anfrageRepository.finden(anfrage.getId()));
    }


    // TEST 2: Für ein unbekanntes Tier ist keine Anfrage möglich.
    @Test
    void anfrageFuerUnbekanntesTierWirdAbgelehnt() {
        assertThrows(IllegalArgumentException.class, () ->
                verwaltung.anfrageStellen(99L, ANNA, MORGEN)
        );
    }


    // TEST 3: Für ein reserviertes Tier ist keine Anfrage möglich.
    @Test
    void anfrageFuerReserviertesTierWirdAbgelehnt() {
        bello.reservieren();

        assertThrows(IllegalStateException.class, () ->
                verwaltung.anfrageStellen(5L, ANNA, MORGEN)
        );
    }


    // TEST 4: Pro Tier darf ein Nutzer nur eine offene Anfrage haben.
    @Test
    void zweiteOffeneAnfrageFuerDasselbeTierWirdAbgelehnt() {
        verwaltung.anfrageStellen(5L, ANNA, MORGEN);

        assertThrows(IllegalStateException.class, () ->
                verwaltung.anfrageStellen(5L, ANNA, MORGEN.plusDays(1))
        );
        assertEquals(1, anfrageRepository.alle().size());
    }


    // TEST 5: Für ein anderes Tier darf derselbe Nutzer gleichzeitig anfragen.
    @Test
    void anfrageFuerAnderesTierIstMoeglich() {
        Tier mimi = new Tier(6L, 1L, "Mimi", "Katze", null, 2, "ruhig", null);
        tierRepository.speichern(mimi);
        verwaltung.anfrageStellen(5L, ANNA, MORGEN);

        assertDoesNotThrow(() -> verwaltung.anfrageStellen(6L, ANNA, MORGEN));
        assertEquals(2, anfrageRepository.findenNachNutzer(ANNA).size());
    }


    // TEST 6: Nach einer Ablehnung darf der Nutzer erneut anfragen.
    @Test
    void nachAblehnungIstNeueAnfrageMoeglich() {
        Terminanfrage erste = verwaltung.anfrageStellen(5L, ANNA, MORGEN);
        erste.ablehnen();

        assertDoesNotThrow(() ->
                verwaltung.anfrageStellen(5L, ANNA, MORGEN.plusDays(1))
        );
    }


    // TEST 7: Die Bestätigung einer Anfrage reserviert das Tier.
    @Test
    void bestaetigungReserviertDasTier() {
        Terminanfrage anfrage = verwaltung.anfrageStellen(5L, ANNA, MORGEN);

        verwaltung.anfrageBestaetigen(anfrage.getId());

        assertEquals(TerminStatus.BESTAETIGT, anfrage.getStatus());
        assertEquals(TierStatus.RESERVIERT, bello.getStatus());
    }


    // TEST 8: Eine unbekannte Anfrage kann nicht bestätigt werden.
    @Test
    void unbekannteAnfrageKannNichtBestaetigtWerden() {
        assertThrows(IllegalArgumentException.class, () ->
                verwaltung.anfrageBestaetigen(99L)
        );
    }


    // TEST 9: Eine abgelehnte Anfrage reserviert das Tier nicht.
    @Test
    void abgelehnteAnfrageReserviertDasTierNicht() {
        Terminanfrage anfrage = verwaltung.anfrageStellen(5L, ANNA, MORGEN);
        anfrage.ablehnen();

        assertThrows(IllegalStateException.class, () ->
                verwaltung.anfrageBestaetigen(anfrage.getId())
        );
        assertEquals(TierStatus.ZU_VERMITTELN, bello.getStatus());
    }


    // TEST 10: Ist das Tier schon reserviert, kann keine zweite Anfrage bestätigt werden.
    @Test
    void zweiteAnfrageFuerReserviertesTierKannNichtBestaetigtWerden() {
        Terminanfrage vonAnna = verwaltung.anfrageStellen(5L, ANNA, MORGEN);
        Terminanfrage vonBen = verwaltung.anfrageStellen(5L, BEN, MORGEN);
        verwaltung.anfrageBestaetigen(vonAnna.getId());

        assertThrows(IllegalStateException.class, () ->
                verwaltung.anfrageBestaetigen(vonBen.getId())
        );
        assertEquals(TerminStatus.ANGEFRAGT, vonBen.getStatus());
    }
    // TEST 11: Ein Nutzer sieht nur seine eigenen Anfragen.
    @Test
    void meineAnfragenLiefertNurEigeneAnfragen() {
        Terminanfrage vonAnna = verwaltung.anfrageStellen(5L, ANNA, MORGEN);
        verwaltung.anfrageStellen(5L, BEN, MORGEN);

        assertEquals(List.of(vonAnna), verwaltung.meineAnfragen(ANNA));
    }


    // TEST 12: Eine eigene offene Anfrage kann zurückgezogen werden.
    @Test
    void eigeneAnfrageKannZurueckgezogenWerden() {
        Terminanfrage anfrage = verwaltung.anfrageStellen(5L, ANNA, MORGEN);

        verwaltung.anfrageZurueckziehen(anfrage.getId(), ANNA);

        assertEquals(TerminStatus.ZURUECKGEZOGEN, anfrage.getStatus());
    }


    // TEST 13: Eine fremde Anfrage kann nicht zurückgezogen werden.
    @Test
    void fremdeAnfrageKannNichtZurueckgezogenWerden() {
        Terminanfrage anfrage = verwaltung.anfrageStellen(5L, ANNA, MORGEN);

        assertThrows(SecurityException.class, () ->
                verwaltung.anfrageZurueckziehen(anfrage.getId(), BEN)
        );
        assertEquals(TerminStatus.ANGEFRAGT, anfrage.getStatus());
    }


    // TEST 14: Eine bestätigte Anfrage kann nicht mehr zurückgezogen werden.
    @Test
    void bestaetigteAnfrageKannNichtZurueckgezogenWerden() {
        Terminanfrage anfrage = verwaltung.anfrageStellen(5L, ANNA, MORGEN);
        verwaltung.anfrageBestaetigen(anfrage.getId());

        assertThrows(IllegalStateException.class, () ->
                verwaltung.anfrageZurueckziehen(anfrage.getId(), ANNA)
        );
    }
}