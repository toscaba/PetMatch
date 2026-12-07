package de.petmatch.terminvermittlung;

import java.time.LocalDateTime;

public class Terminanfrage {

    // Attribute entsprechend dem Domänenmodell
    private final Long id;
    private final Long tierId;
    private final Long nutzerId;
    private final LocalDateTime wunschtermin;

    private TerminStatus status;

    // Konstruktor: Erstellt eine neue Terminanfrage
    public Terminanfrage(Long id, Long tierId, Long nutzerId,
                         LocalDateTime wunschtermin) {

        pruefeWunschtermin(wunschtermin);

        this.id = id;
        this.tierId = tierId;
        this.nutzerId = nutzerId;
        this.wunschtermin = wunschtermin;

        // Jede neue Anfrage ist zunächst angefragt
        this.status = TerminStatus.ANGEFRAGT;
    }

    // Der Wunschtermin muss angegeben sein und in der Zukunft liegen
    private static void pruefeWunschtermin(LocalDateTime wunschtermin) {

        if (wunschtermin == null) {
            throw new IllegalArgumentException(
                    "Bitte einen Wunschtermin angeben."
            );
        }

        if (wunschtermin.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Der Wunschtermin darf nicht in der Vergangenheit liegen."
            );
        }
    }

    // Getter für die JUnit-Tests
    public Long getId() {
        return id;
    }

    public Long getTierId() {
        return tierId;
    }

    public Long getNutzerId() {
        return nutzerId;
    }

    public LocalDateTime getWunschtermin() {
        return wunschtermin;
    }

    public TerminStatus getStatus() {
        return status;
    }

    // Bestätigt eine Anfrage, wenn sie noch offen ist.
    public void bestaetigen() {

        if (status != TerminStatus.ANGEFRAGT) {
            throw new IllegalStateException(
                    "Nur offene Anfragen können bestätigt werden."
            );
        }

        status = TerminStatus.BESTAETIGT;
    }


    // Lehnt eine Anfrage ab, wenn sie noch offen ist.
    public void ablehnen() {

        if (status != TerminStatus.ANGEFRAGT) {
            throw new IllegalStateException(
                    "Nur offene Anfragen können abgelehnt werden."
            );
        }

        status = TerminStatus.ABGELEHNT;
    }


    // Der Interessent zieht seine Anfrage zurück.
    // Nach einer Bestätigung ist das nicht mehr möglich.
    public void zurueckziehen() {

        if (status != TerminStatus.ANGEFRAGT) {
            throw new IllegalStateException(
                    "Nur offene Anfragen können zurückgezogen werden."
            );
        }

        status = TerminStatus.ZURUECKGEZOGEN;
    }
}