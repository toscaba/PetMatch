
package de.petmatch.tierverwaltung;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TierVerwaltungTest {

    // TEST 1: Nur verfügbare Tiere werden zurückgegeben.
    @Test
    void testVerfuegbareTiereFiltern() {

        // Drei Tierprofile erstellen.
        Tier hund = new Tier(
            1L, 10L, "Bello", "Hund",
            "Labrador", 3, "Freundlich", "bello.jpg"
        );

        Tier katze = new Tier(
            2L, 10L, "Mimi", "Katze",
            "Europäisch Kurzhaar", 2, "Ruhig", "mimi.jpg"
        );

        Tier kaninchen = new Tier(
            3L, 10L, "Hoppel", "Kaninchen",
            "Zwergkaninchen", 1, "Verspielt", "hoppel.jpg"
        );

        // Die Katze wird reserviert.
        katze.reservieren();

        // Tierverwaltung mit drei Tieren erstellen.
        TierVerwaltung verwaltung = new TierVerwaltung(
            List.of(hund, katze, kaninchen)
        );

        // Nur verfügbare Tiere abrufen.
        List<Tier> verfuegbareTiere =
            verwaltung.getVerfuegbareTiere();

        // Es müssen genau zwei Tiere verfügbar sein.
        assertEquals(2, verfuegbareTiere.size());

        // Hund und Kaninchen müssen enthalten sein.
        assertTrue(verfuegbareTiere.contains(hund));
        assertTrue(verfuegbareTiere.contains(kaninchen));

        // Die reservierte Katze darf nicht enthalten sein.
        assertFalse(verfuegbareTiere.contains(katze));
    }


    // TEST 2: Eine leere Tierverwaltung gibt
    // eine leere Liste zurück.
    @Test
    void testLeereTierverwaltung() {

        TierVerwaltung verwaltung =
            new TierVerwaltung(List.of());

        List<Tier> verfuegbareTiere =
            verwaltung.getVerfuegbareTiere();

        assertTrue(verfuegbareTiere.isEmpty());
    }

    // TEST 3: Wenn alle Tiere reserviert sind,
    // dürfen keine verfügbaren Tiere angezeigt werden.
    @Test
    void testAlleTiereReserviert() {

        Tier hund = new Tier(
            1L, 10L, "Bello", "Hund",
            "Labrador", 3, "Freundlich", "bello.jpg"
        );

        Tier katze = new Tier(
            2L, 10L, "Mimi", "Katze",
            "Europäisch Kurzhaar", 2, "Ruhig", "mimi.jpg"
        );

        // Beide Tiere reservieren.
        hund.reservieren();
        katze.reservieren();

        TierVerwaltung verwaltung =
            new TierVerwaltung(List.of(hund, katze));

        // Es darf kein verfügbares Tier geben.
        assertTrue(
            verwaltung.getVerfuegbareTiere().isEmpty()
        );
    }

    // TEST 4: Vermittelte und gelöschte Tiere
    // sind nicht verfügbar.
    @Test
    void testVermittelteUndGeloeschteTiere() {

        Tier hund = new Tier(
            1L, 10L, "Bello", "Hund",
            "Labrador", 3, "Freundlich", "bello.jpg"
        );

        Tier katze = new Tier(
            2L, 10L, "Mimi", "Katze",
            "Europäisch Kurzhaar", 2, "Ruhig", "mimi.jpg"
        );

        Tier kaninchen = new Tier(
            3L, 10L, "Hoppel", "Kaninchen",
            "Zwergkaninchen", 1, "Verspielt", "hoppel.jpg"
        );

        // Der Hund wird vermittelt, die Katze gelöscht.
        hund.reservieren();
        hund.adoptieren();
        katze.loeschen();

        TierVerwaltung verwaltung = new TierVerwaltung(
            List.of(hund, katze, kaninchen)
        );

        // Nur das Kaninchen ist noch verfügbar.
        assertEquals(
            List.of(kaninchen),
            verwaltung.getVerfuegbareTiere()
        );
    }
    // Hilfsmethode: Erstellt ein Tier mit den für die Auswertungen nötigen Daten.
    private Tier tier(Long id, String name, String tierart, int alter) {
        return new Tier(id, 10L, name, tierart, "Mischling", alter, "Ruhig", null);
    }

    // TEST 5: Verfügbare Tiere werden nach Tierart gruppiert.
    @Test
    void testNamenNachTierartGruppieren() {

        Tier reserviert = tier(4L, "Rex", "Hund", 5);
        reserviert.reservieren();

        TierVerwaltung verwaltung = new TierVerwaltung(List.of(
                tier(1L, "Bello", "Hund", 3),
                tier(2L, "Mimi", "Katze", 2),
                tier(3L, "Luna", "Hund", 7),
                reserviert
        ));

        assertEquals(
                Map.of(
                        "Hund", List.of("Bello", "Luna"),
                        "Katze", List.of("Mimi")
                ),
                verwaltung.verfuegbareNamenNachTierart()
        );
    }

    // TEST 6: Das Durchschnittsalter wird berechnet.
    @Test
    void testDurchschnittsalter() {

        TierVerwaltung verwaltung = new TierVerwaltung(List.of(
                tier(1L, "Bello", "Hund", 3),
                tier(2L, "Mimi", "Katze", 2)
        ));

        assertEquals(
                2.5,
                verwaltung.durchschnittsalterVerfuegbarerTiere().orElseThrow()
        );
    }

    // TEST 7: Ohne Tiere gibt es kein Durchschnittsalter.
    @Test
    void testDurchschnittsalterOhneTiere() {

        TierVerwaltung verwaltung = new TierVerwaltung(List.of());

        assertTrue(
                verwaltung.durchschnittsalterVerfuegbarerTiere().isEmpty()
        );
    }

}
