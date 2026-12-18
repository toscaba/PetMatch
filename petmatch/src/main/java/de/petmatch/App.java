package de.petmatch;

import de.petmatch.tierverwaltung.Tier;
import de.petmatch.tierverwaltung.TierRepository;
import de.petmatch.tierverwaltung.TierVerwaltung;

import de.petmatch.nutzerverwaltung.Nutzer;
import de.petmatch.nutzerverwaltung.NutzerRepository;
import de.petmatch.nutzerverwaltung.NutzerVerwaltung;
import de.petmatch.nutzerverwaltung.NutzerStatistik;
import de.petmatch.nutzerverwaltung.Rolle;

import de.petmatch.terminvermittlung.Terminanfrage;
import de.petmatch.terminvermittlung.TerminanfrageRepository;
import de.petmatch.terminvermittlung.TerminStatus;
import de.petmatch.terminvermittlung.TerminVerwaltung;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.ForbiddenResponse;
import io.javalin.http.NotFoundResponse;
import io.javalin.http.staticfiles.Location;

import java.util.function.Consumer;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class App {

    // Daten aus dem Formular für ein neues Tier
    record TierDaten(
        String name,
        String tierart,
        String rasse,
        int alter,
        String charakter
    ) {}

    // Daten für die Registrierung
    record RegistrierungsDaten(
        String name,
        String email,
        String passwort,
        Rolle rolle
    ) {}

    // Daten für die Anmeldung
    record AnmeldeDaten(
        String email,
        String passwort
    ) {}

    // Daten für die Bearbeitung eines Nutzers
    record NutzerDaten(
        String name,
        String email
    ) {}

    // Daten für das Interessentenprofil
    record InteressentenprofilDaten(
        String ueberMich,
        String wohnort,
        String wohnsituation
    ) {}

    // Daten für das Vermittlerprofil
    record VermittlerprofilDaten(
        boolean istTierheim,
        String tierheimName
    ) {}

    // Antwortobjekt ohne Passwort oder Passwort-Hash
    record NutzerAntwort(
        Long id,
        String name,
        String email,
        Rolle rolle,
        de.petmatch.nutzerverwaltung.Interessentenprofil interessentenprofil,
        de.petmatch.nutzerverwaltung.Vermittlerprofil vermittlerprofil
    ) {}

    // Daten aus dem Formular für eine Terminanfrage
    record TerminDaten(
            Long tierId,
            String wunschtermin
    ) {}

    // Antwortobjekt für eine Terminanfrage
    record TerminAntwort(
            Long id,
            Long tierId,
            String tierName,
            Long nutzerId,
            String interessentName,
            de.petmatch.nutzerverwaltung.Interessentenprofil interessentenprofil,
            String wunschtermin,
            TerminStatus status
    ) {}

    // Repositories und Nutzerverwaltung
    private static final TierRepository repository =
        new TierRepository();

    private static final NutzerRepository nutzerRepository =
        new NutzerRepository();

    private static final NutzerVerwaltung nutzerVerwaltung =
        new NutzerVerwaltung(nutzerRepository);

    private static final NutzerStatistik nutzerStatistik =
        new NutzerStatistik(nutzerVerwaltung);

    // Terminvermittlung: nutzt dasselbe TierRepository wie die Tierverwaltung
    private static final TerminanfrageRepository terminanfrageRepository =
            new TerminanfrageRepository();

    private static final TerminVerwaltung terminVerwaltung =
            new TerminVerwaltung(terminanfrageRepository, repository);

    public static void main(String[] args) {

        beispieldatenAnlegen();

        Javalin app = Javalin.create(config ->
            config.staticFiles.add("/public", Location.CLASSPATH)
        );

        tierRoutenRegistrieren(app);
        nutzerRoutenRegistrieren(app);
        terminRoutenRegistrieren(app);

        // Fehlerbehandlung
        app.exception(IllegalArgumentException.class,
            (e, ctx) -> ctx.status(400).result(e.getMessage()));

        app.exception(IllegalStateException.class,
            (e, ctx) -> ctx.status(409).result(e.getMessage()));

        app.exception(SecurityException.class,
            (e, ctx) -> ctx.status(401).result(e.getMessage()));

        app.start(7070);
    }

    // ==========================================
    // TIERVERWALTUNG
    // ==========================================

    private static void tierRoutenRegistrieren(Javalin app) {

        // Vermittler sieht in der Verwaltung nur seine eigenen Tiere
        app.get("/api/tiere", ctx -> {

            Nutzer vermittler = rollePruefen(ctx, Rolle.VERMITTLER);

            ctx.json(
                    repository.alle().stream()
                            .filter(tier -> tier.gehoertZu(vermittler.getId()))
                            .toList()
            );
        });

        // Nur Tiere, die noch zu vermitteln sind
        app.get("/api/tiere/verfuegbar", ctx ->
            ctx.json(
                new TierVerwaltung(
                    repository.alle()
                ).getVerfuegbareTiere()
            )
        );

        app.post("/api/tiere", ctx -> {

            Nutzer vermittler = rollePruefen(ctx, Rolle.VERMITTLER);

            TierDaten d = ctx.bodyAsClass(TierDaten.class);

            Tier tier = new Tier(
                    repository.naechsteId(),
                    vermittler.getId(),
                d.name(),
                d.tierart(),
                d.rasse(),
                d.alter(),
                d.charakter(),
                null
            );

            repository.speichern(tier);

            ctx.status(201).json(tier);
        });

        app.post("/api/tiere/{id}/reservieren",
            ctx -> aktion(ctx, Tier::reservieren));

        app.post("/api/tiere/{id}/freigeben",
            ctx -> aktion(ctx, Tier::freigeben));

        app.post("/api/tiere/{id}/adoptieren",
            ctx -> aktion(ctx, Tier::adoptieren));

        app.post("/api/tiere/{id}/loeschen",
            ctx -> aktion(ctx, Tier::loeschen));
    }

    // ==========================================
    // NUTZERVERWALTUNG
    // ==========================================

    private static void nutzerRoutenRegistrieren(Javalin app) {

        // Registrierung
        app.post("/api/nutzer/registrieren", ctx -> {

            RegistrierungsDaten d =
                ctx.bodyAsClass(RegistrierungsDaten.class);

            Nutzer nutzer = nutzerVerwaltung.registrieren(
                d.name(),
                d.email(),
                d.passwort(),
                d.rolle()
            );

            ctx.status(201).json(nutzerAntwort(nutzer));
        });

        // Anmeldung
        app.post("/api/nutzer/anmelden", ctx -> {

            AnmeldeDaten d =
                ctx.bodyAsClass(AnmeldeDaten.class);

            String token;

            try {
                token = nutzerVerwaltung.anmelden(
                    d.email(),
                    d.passwort()
                );
            } catch (IllegalArgumentException e) {
                ctx.status(401).result(e.getMessage());
                return;
            }

            Nutzer nutzer =
                nutzerVerwaltung.angemeldetenNutzerErmitteln(token);

            ctx.json(Map.of(
                "token", token,
                "nutzer", nutzerAntwort(nutzer)
            ));
        });

        // Abmeldung
        app.post("/api/nutzer/abmelden", ctx -> {

            nutzerVerwaltung.abmelden(tokenErmitteln(ctx));

            ctx.status(204);
        });

        // Eigene Nutzerdaten abrufen
        app.get("/api/nutzer/me", ctx -> {

            Nutzer nutzer = angemeldetenNutzerPruefen(ctx);

            ctx.json(nutzerAntwort(nutzer));
        });

        // Eigene Nutzerdaten bearbeiten
        app.put("/api/nutzer/me", ctx -> {

            NutzerDaten d =
                ctx.bodyAsClass(NutzerDaten.class);

            Nutzer nutzer = nutzerVerwaltung.datenAendern(
                tokenErmitteln(ctx),
                d.name(),
                d.email()
            );

            ctx.json(nutzerAntwort(nutzer));
        });

        // Interessentenprofil bearbeiten
        app.put("/api/nutzer/me/interessentenprofil", ctx -> {

            Nutzer nutzer = angemeldetenNutzerPruefen(ctx);

            if (nutzer.getRolle() != Rolle.INTERESSENT) {
                ctx.status(403).result(
                    "Nur Interessenten duerfen dieses Profil bearbeiten."
                );
                return;
            }

            InteressentenprofilDaten d =
                ctx.bodyAsClass(InteressentenprofilDaten.class);

            Nutzer aktualisierterNutzer =
                nutzerVerwaltung.interessentenprofilBearbeiten(
                    tokenErmitteln(ctx),
                    d.ueberMich(),
                    d.wohnort(),
                    d.wohnsituation()
                );

            ctx.json(nutzerAntwort(aktualisierterNutzer));
        });

        // Vermittlerprofil bearbeiten
        app.put("/api/nutzer/me/vermittlerprofil", ctx -> {

            Nutzer nutzer = angemeldetenNutzerPruefen(ctx);

            if (nutzer.getRolle() != Rolle.VERMITTLER) {
                ctx.status(403).result(
                    "Nur Vermittler duerfen dieses Profil bearbeiten."
                );
                return;
            }

            VermittlerprofilDaten d =
                ctx.bodyAsClass(VermittlerprofilDaten.class);

            Nutzer aktualisierterNutzer =
                nutzerVerwaltung.vermittlerprofilBearbeiten(
                    tokenErmitteln(ctx),
                    d.istTierheim(),
                    d.tierheimName()
                );

            ctx.json(nutzerAntwort(aktualisierterNutzer));
        });
    }

    // ==========================================
    // TERMINVERMITTLUNG
    // ==========================================

    private static void terminRoutenRegistrieren(Javalin app) {

        // Interessent stellt eine Terminanfrage
        app.post("/api/termine", ctx -> {

            Nutzer nutzer = rollePruefen(ctx, Rolle.INTERESSENT);

            TerminDaten d = ctx.bodyAsClass(TerminDaten.class);

            Terminanfrage anfrage = terminVerwaltung.anfrageStellen(
                    d.tierId(),
                    nutzer.getId(),
                    wunschterminLesen(d.wunschtermin())
            );

            ctx.status(201).json(terminAntwort(anfrage));
        });

        // Interessent sieht seine eigenen Anfragen
        app.get("/api/termine/meine", ctx -> {

            Nutzer nutzer = rollePruefen(ctx, Rolle.INTERESSENT);

            ctx.json(
                    terminVerwaltung.meineAnfragen(nutzer.getId()).stream()
                            .map(App::terminAntwort)
                            .toList()
            );
        });

        // Interessent zieht seine eigene Anfrage zurück
        app.post("/api/termine/{id}/zurueckziehen", ctx -> {

            Nutzer nutzer = rollePruefen(ctx, Rolle.INTERESSENT);

            long anfrageId = Long.parseLong(ctx.pathParam("id"));

            Terminanfrage anfrage;

            try {
                anfrage = terminVerwaltung.anfrageZurueckziehen(
                        anfrageId, nutzer.getId()
                );
            } catch (SecurityException e) {
                // Angemeldet, aber fremde Anfrage: 403 statt 401
                throw new ForbiddenResponse(e.getMessage());
            }

            ctx.json(terminAntwort(anfrage));
        });

        // Vermittler sieht alle Anfragen zu einem Tier
        app.get("/api/tiere/{id}/termine", ctx -> {

            Nutzer vermittler = rollePruefen(ctx, Rolle.VERMITTLER);

            long tierId = Long.parseLong(ctx.pathParam("id"));

            eigenesTierFinden(vermittler, tierId);

            ctx.json(
                    terminanfrageRepository.findenNachTier(tierId).stream()
                            .map(App::terminAntwort)
                            .toList()
            );
        });

        // Vermittler bestätigt eine Anfrage, das Tier wird reserviert
        app.post("/api/termine/{id}/bestaetigen", ctx -> {

            Nutzer vermittler = rollePruefen(ctx, Rolle.VERMITTLER);

            Terminanfrage anfrage = terminanfrageFinden(ctx);

            eigenesTierFinden(vermittler, anfrage.getTierId());

            terminVerwaltung.anfrageBestaetigen(anfrage.getId());

            ctx.json(terminAntwort(anfrage));
        });

        // Vermittler lehnt eine Anfrage ab
        app.post("/api/termine/{id}/ablehnen", ctx -> {

            Nutzer vermittler = rollePruefen(ctx, Rolle.VERMITTLER);

            Terminanfrage anfrage = terminanfrageFinden(ctx);

            eigenesTierFinden(vermittler, anfrage.getTierId());

            anfrage.ablehnen();
            terminanfrageRepository.speichern(anfrage);

            ctx.json(terminAntwort(anfrage));
        });
    }

    // ==========================================
    // HILFSMETHODEN
    // ==========================================

    // Sitzungstoken aus dem HTTP-Header auslesen
    private static String tokenErmitteln(Context ctx) {

        String authorization = ctx.header("Authorization");

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {
            return null;
        }

        return authorization.substring(7).trim();
    }

    // Prüfen, ob ein Nutzer angemeldet ist
    private static Nutzer angemeldetenNutzerPruefen(Context ctx) {

        Nutzer nutzer =
            nutzerVerwaltung.angemeldetenNutzerErmitteln(
                tokenErmitteln(ctx)
            );

        if (nutzer == null) {
            throw new SecurityException(
                "Anmeldung erforderlich."
            );
        }

        return nutzer;
    }

    // Nur freigegebene Nutzerdaten an das Frontend senden
    private static NutzerAntwort nutzerAntwort(Nutzer nutzer) {

        return new NutzerAntwort(
            nutzer.getId(),
            nutzer.getName(),
            nutzer.getEmail(),
            nutzer.getRolle(),
            nutzer.getInteressentenprofil(),
            nutzer.getVermittlerprofil()
        );
    }
    // Sucht das Tier und prüft, ob es dem angemeldeten Vermittler gehört
    private static Tier eigenesTierFinden(Nutzer vermittler, long tierId) {

        Tier tier = repository.finden(tierId);

        if (tier == null) {
            throw new NotFoundResponse("Tier nicht gefunden.");
        }

        if (!tier.gehoertZu(vermittler.getId())) {
            throw new ForbiddenResponse("Das ist nicht dein Tier.");
        }

        return tier;
    }

    // Prüft Rolle und Besitzer, dann führt die Aktion am Tier aus
    private static void aktion(
            Context ctx,
            Consumer<Tier> aktion
    ) {

        Nutzer vermittler = rollePruefen(ctx, Rolle.VERMITTLER);

        long id = Long.parseLong(ctx.pathParam("id"));

        Tier tier = eigenesTierFinden(vermittler, id);

        aktion.accept(tier);

        ctx.json(tier);
    }

    // Prüft, ob ein angemeldeter Nutzer die passende Rolle hat
    private static Nutzer rollePruefen(Context ctx, Rolle rolle) {

        Nutzer nutzer = angemeldetenNutzerPruefen(ctx);

        if (nutzer.getRolle() != rolle) {
            throw new ForbiddenResponse(
                    "Diese Aktion ist für deine Rolle nicht erlaubt."
            );
        }

        return nutzer;
    }

    // Sucht die Terminanfrage zur ID aus dem Pfad
    private static Terminanfrage terminanfrageFinden(Context ctx) {

        long id = Long.parseLong(ctx.pathParam("id"));

        Terminanfrage anfrage = terminanfrageRepository.finden(id);

        if (anfrage == null) {
            throw new NotFoundResponse("Terminanfrage nicht gefunden.");
        }

        return anfrage;
    }

    // Wandelt den Text aus dem Formular (z. B. "2026-12-10T14:00") in ein Datum um
    private static LocalDateTime wunschterminLesen(String text) {

        if (text == null || text.isBlank()) {
            return null; // Die Terminanfrage meldet dann den Fehler
        }

        try {
            return LocalDateTime.parse(text);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Der Wunschtermin hat kein gültiges Format."
            );
        }
    }

    // Nur die nötigen Daten der Anfrage an das Frontend senden
    private static TerminAntwort terminAntwort(Terminanfrage anfrage) {

        Tier tier = repository.finden(anfrage.getTierId());
        Nutzer interessent = nutzerRepository.finden(anfrage.getNutzerId());
        return new TerminAntwort(
                anfrage.getId(),
                anfrage.getTierId(),
                tier == null ? null : tier.getName(),
                anfrage.getNutzerId(),
                interessent == null ? null : interessent.getName(),
                interessent == null ? null : interessent.getInteressentenprofil(),
                anfrage.getWunschtermin().toString(),
                anfrage.getStatus()
        );
    }

    // Beispieldaten für die Tierverwaltung
    private static void beispieldatenAnlegen() {

        // Demo-Vermittler zuerst anlegen: bekommt die ID 1,
        // der die Beispieltiere unten gehören
        Nutzer vermittler = nutzerVerwaltung.registrieren(
                "Tierheim Sonnenschein",
                "vermittler@petmatch.test",
                "demo1234",
                Rolle.VERMITTLER
        );
        vermittler.vermittlerprofilErstellen(true, "Tierheim Sonnenschein");

        // Demo-Interessent mit ausgefülltem Profil
        Nutzer interessent = nutzerVerwaltung.registrieren(
                "Anna Beispiel",
                "interessent@petmatch.test",
                "demo1234",
                Rolle.INTERESSENT
        );
        interessent.interessentenprofilErstellen(
                "Ich habe Erfahrung mit Hunden und Katzen.",
                "Hamburg",
                "Haus mit Garten"
        );

        repository.speichern(
            new Tier(
                repository.naechsteId(),
                1L,
                "Bello",
                "Hund",
                "Labrador",
                3,
                "Freundlich",
                null
            )
        );

        repository.speichern(
            new Tier(
                repository.naechsteId(),
                1L,
                "Mimi",
                "Katze",
                "Europäisch Kurzhaar",
                2,
                "Ruhig",
                null
            )
        );
    }
}