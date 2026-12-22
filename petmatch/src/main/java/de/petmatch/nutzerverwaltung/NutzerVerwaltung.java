package de.petmatch.nutzerverwaltung;

import de.petmatch.events.EventPublisher;

import java.time.Instant;
import java.util.function.Consumer;

public class NutzerVerwaltung {

    private final NutzerRepository repository;
    private final Sitzungsverwaltung sitzungsverwaltung;

    private final EventPublisher<NutzerRegistriert>
            registrierungsPublisher = new EventPublisher<>();

    private final EventPublisher<NutzerAngemeldet>
            anmeldungsPublisher = new EventPublisher<>();

    public NutzerVerwaltung(NutzerRepository repository) {
        this.repository = repository;
        this.sitzungsverwaltung = new Sitzungsverwaltung();
    }

    public void beiRegistrierung(
            Consumer<NutzerRegistriert> listener) {

        registrierungsPublisher.abonnieren(listener);
    }

    public void beiAnmeldung(
            Consumer<NutzerAngemeldet> listener) {

        anmeldungsPublisher.abonnieren(listener);
    }

    public Nutzer registrieren(
            String name,
            String email,
            String passwort,
            Rolle rolle) {

        Nutzer nutzer = new Nutzer(
                repository.naechsteId(),
                name,
                email,
                passwort,
                rolle
        );

        repository.speichern(nutzer);

        registrierungsPublisher.veroeffentlichen(
                new NutzerRegistriert(
                        nutzer.getId(),
                        Instant.now()
                )
        );

        return nutzer;
    }

    public String anmelden(String email, String passwort) {

        if (email == null || email.isBlank()
                || passwort == null || passwort.isEmpty()) {

            throw new IllegalArgumentException(
                    "E-Mail-Adresse oder Passwort ungueltig."
            );
        }

        Nutzer nutzer = repository.findenNachEmail(email)
                .filter(n -> n.passwortPruefen(passwort))
                .orElseThrow(() -> new IllegalArgumentException(
                        "E-Mail-Adresse oder Passwort ungueltig."
                ));

        String token = sitzungsverwaltung.sitzungErstellen(
                nutzer.getId()
        );

        anmeldungsPublisher.veroeffentlichen(
                new NutzerAngemeldet(
                        nutzer.getId(),
                        Instant.now()
                )
        );

        return token;
    }

    public void abmelden(String token) {
        sitzungsverwaltung.sitzungBeenden(token);
    }

    public Nutzer angemeldetenNutzerErmitteln(String token) {

        Long nutzerId = sitzungsverwaltung.nutzerErmitteln(token);

        if (nutzerId == null) {
            return null;
        }

        return repository.finden(nutzerId);
    }

    private Nutzer angemeldetenNutzerPruefen(String token) {

        Nutzer nutzer = angemeldetenNutzerErmitteln(token);

        if (nutzer == null) {
            throw new SecurityException(
                    "Anmeldung erforderlich."
            );
        }

        return nutzer;
    }

    public Nutzer datenAendern(
            String token,
            String name,
            String email) {

        Nutzer nutzer = angemeldetenNutzerPruefen(token);

        repository.datenAendern(
                nutzer.getId(),
                name,
                email
        );

        return nutzer;
    }

    public Nutzer interessentenprofilBearbeiten(
            String token,
            String ueberMich,
            String wohnort,
            String wohnsituation) {

        Nutzer nutzer = angemeldetenNutzerPruefen(token);

        nutzer.interessentenprofilBearbeiten(
                ueberMich,
                wohnort,
                wohnsituation
        );

        return nutzer;
    }

    public Nutzer vermittlerprofilBearbeiten(
            String token,
            boolean istTierheim,
            String tierheimName) {

        Nutzer nutzer = angemeldetenNutzerPruefen(token);

        nutzer.vermittlerprofilBearbeiten(
                istTierheim,
                tierheimName
        );

        return nutzer;
    }
}