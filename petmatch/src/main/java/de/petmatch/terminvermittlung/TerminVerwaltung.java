package de.petmatch.terminvermittlung;

import de.petmatch.tierverwaltung.Tier;
import de.petmatch.tierverwaltung.TierRepository;
import de.petmatch.tierverwaltung.TierStatus;

import java.time.LocalDateTime;
import java.util.Objects;

// Steuert Terminanfragen und arbeitet dafür mit der Tierverwaltung zusammen.
public class TerminVerwaltung {

    private final TerminanfrageRepository anfrageRepository;
    private final TierRepository tierRepository;

    // Konstruktor: Übernimmt die beiden Aktenschränke
    public TerminVerwaltung(TerminanfrageRepository anfrageRepository,
                            TierRepository tierRepository) {
        this.anfrageRepository = anfrageRepository;
        this.tierRepository = tierRepository;
    }


    // Stellt eine neue Anfrage, wenn das Tier verfügbar ist
    // und der Nutzer für dieses Tier noch keine offene Anfrage hat.
    public Terminanfrage anfrageStellen(Long tierId, Long nutzerId,
                                        LocalDateTime wunschtermin) {

        Tier tier = findeTier(tierId);

        if (tier.getStatus() != TierStatus.ZU_VERMITTELN) {
            throw new IllegalStateException(
                    "Das Tier ist nicht mehr verfügbar."
            );
        }

        if (hatOffeneAnfrage(tierId, nutzerId)) {
            throw new IllegalStateException(
                    "Für dieses Tier gibt es bereits eine offene Anfrage."
            );
        }

        Terminanfrage anfrage = new Terminanfrage(
                anfrageRepository.naechsteId(), tierId, nutzerId, wunschtermin
        );
        anfrageRepository.speichern(anfrage);

        return anfrage;
    }


    // Bestätigt eine Anfrage und reserviert dabei das Tier.
    // Event Storming: "Termin bestätigt" -> "Tier reserviert"
    public void anfrageBestaetigen(long anfrageId) {

        Terminanfrage anfrage = anfrageRepository.finden(anfrageId);

        if (anfrage == null) {
            throw new IllegalArgumentException(
                    "Diese Terminanfrage gibt es nicht."
            );
        }

        if (anfrage.getStatus() != TerminStatus.ANGEFRAGT) {
            throw new IllegalStateException(
                    "Nur offene Anfragen können bestätigt werden."
            );
        }

        Tier tier = findeTier(anfrage.getTierId());

        // Erst das Tier reservieren: Ist es nicht mehr verfügbar,
        // bricht es hier ab und die Anfrage bleibt unverändert.
        tier.reservieren();
        anfrage.bestaetigen();

        tierRepository.speichern(tier);
        anfrageRepository.speichern(anfrage);
    }


    // Holt ein Tier aus dem Repository oder meldet, dass es fehlt.
    private Tier findeTier(Long tierId) {

        Tier tier = (tierId == null) ? null : tierRepository.finden(tierId);

        if (tier == null) {
            throw new IllegalArgumentException(
                    "Dieses Tier gibt es nicht."
            );
        }

        return tier;
    }


    // Prüft, ob der Nutzer für dieses Tier noch eine offene Anfrage hat.
    private boolean hatOffeneAnfrage(Long tierId, Long nutzerId) {

        return anfrageRepository.findenNachTier(tierId).stream()
                .anyMatch(anfrage ->
                        Objects.equals(anfrage.getNutzerId(), nutzerId)
                                && anfrage.getStatus() == TerminStatus.ANGEFRAGT
                );
    }
}