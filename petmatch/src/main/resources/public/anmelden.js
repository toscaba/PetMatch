
// Formulare und Buttons
const anmeldeFormular = document.getElementById("anmeldeFormular");
const registrierFormular = document.getElementById("registrierFormular");

const anmeldeButton = document.getElementById("anmeldeButton");
const registrierButton = document.getElementById("registrierButton");

let anfrageLaeuft = false;

// Fehler-, Erfolgs- und Informationsmeldungen anzeigen
function meldungZeigen(id, text, typ = "fehler") {
    const element = document.getElementById(id);

    element.textContent = text;
    element.className = "formular-meldung";

    if (text) {
        element.classList.add(typ);
    }
}

// Ladezustand setzen und mehrfaches Absenden verhindern
function ladezustandSetzen(aktiv, button, text) {
    anfrageLaeuft = aktiv;

    anmeldeButton.disabled = aktiv;
    registrierButton.disabled = aktiv;

    button.textContent = text;

    button.form.setAttribute("aria-busy", String(aktiv));
}

// Fehlermeldung des Backends auslesen
async function fehlermeldungErmitteln(antwort, standardmeldung) {
    const text = await antwort.text();
    return text.trim() || standardmeldung;
}

// Nutzer abhängig von seiner Rolle weiterleiten
function weiterleiten(nutzer) {
    window.location.href =
        nutzer.rolle === "VERMITTLER"
            ? "admin.html"
            : "index.html";
}

// Anmeldung über die REST-Schnittstelle
async function anmelden(email, passwort) {
    const antwort = await apiFetch("/api/nutzer/anmelden", {
        method: "POST",
        body: JSON.stringify({ email, passwort }),
    });

    if (!antwort.ok) {
        throw new Error(
            await fehlermeldungErmitteln(
                antwort,
                "Die Anmeldung ist fehlgeschlagen."
            )
        );
    }

    const { token, nutzer } = await antwort.json();

    anmeldungSpeichern(token, nutzer);

    return nutzer;
}

// --- Anmeldung ---

anmeldeFormular.addEventListener("submit", async (event) => {
    event.preventDefault();

    if (anfrageLaeuft) return;

    meldungZeigen("anmeldeMeldung", "");

    const daten = Object.fromEntries(
        new FormData(anmeldeFormular)
    );

    const email = daten.email.trim();
    const passwort = daten.passwort;

    if (!email || !passwort) {
        meldungZeigen(
            "anmeldeMeldung",
            "Bitte gib deine E-Mail-Adresse und dein Passwort ein."
        );
        return;
    }

    ladezustandSetzen(true, anmeldeButton, "Anmeldung läuft …");

    try {
        const nutzer = await anmelden(email, passwort);

        meldungZeigen(
            "anmeldeMeldung",
            "Anmeldung erfolgreich.",
            "erfolg"
        );

        weiterleiten(nutzer);

    } catch (fehler) {
        meldungZeigen(
            "anmeldeMeldung",
            fehler instanceof TypeError
                ? "Der Server ist momentan nicht erreichbar. Bitte versuche es erneut."
                : fehler.message
        );

    } finally {
        ladezustandSetzen(false, anmeldeButton, "Anmelden");
    }
});

// --- Registrierung ---

registrierFormular.addEventListener("submit", async (event) => {
    event.preventDefault();

    if (anfrageLaeuft) return;

    meldungZeigen("registrierMeldung", "");

    const daten = Object.fromEntries(
        new FormData(registrierFormular)
    );

    const name = daten.name.trim();
    const email = daten.email.trim();
    const passwort = daten.passwort;
    const passwortBestaetigung = daten.passwortBestaetigung;
    const rolle = daten.rolle;

    // Eingaben validieren
    if (!name) {
        meldungZeigen(
            "registrierMeldung",
            "Bitte gib einen gültigen Namen ein."
        );
        document.getElementById("registrierName").focus();
        return;
    }

    if (!email) {
        meldungZeigen(
            "registrierMeldung",
            "Bitte gib eine E-Mail-Adresse ein."
        );
        return;
    }

    if (passwort.length < 8) {
        meldungZeigen(
            "registrierMeldung",
            "Das Passwort muss mindestens 8 Zeichen enthalten."
        );
        return;
    }

    if (passwort !== passwortBestaetigung) {
        meldungZeigen(
            "registrierMeldung",
            "Die eingegebenen Passwörter stimmen nicht überein."
        );
        document.getElementById("passwortBestaetigung").focus();
        return;
    }

    if (!["INTERESSENT", "VERMITTLER"].includes(rolle)) {
        meldungZeigen(
            "registrierMeldung",
            "Bitte wähle eine gültige Rolle aus."
        );
        return;
    }

    ladezustandSetzen(
        true,
        registrierButton,
        "Registrierung läuft …"
    );

    let registrierungErfolgreich = false;

    try {
        // Nur die vom Backend benötigten Daten übermitteln
        const antwort = await apiFetch("/api/nutzer/registrieren", {
            method: "POST",
            body: JSON.stringify({
                name,
                email,
                passwort,
                rolle
            }),
        });

        if (!antwort.ok) {
            meldungZeigen(
                "registrierMeldung",
                await fehlermeldungErmitteln(
                    antwort,
                    "Die Registrierung ist fehlgeschlagen."
                )
            );
            return;
        }

        registrierungErfolgreich = true;

        meldungZeigen(
            "registrierMeldung",
            "Registrierung erfolgreich. Du wirst automatisch angemeldet.",
            "erfolg"
        );

        registrierFormular.reset();

        // Nach erfolgreicher Registrierung automatisch anmelden
        const nutzer = await anmelden(email, passwort);

        weiterleiten(nutzer);

    } catch (fehler) {
        if (registrierungErfolgreich) {
            meldungZeigen(
                "registrierMeldung",
                "Dein Konto wurde erstellt. Bitte melde dich manuell an.",
                "erfolg"
            );

            document.getElementById("anmeldeEmail").value = email;
            document.getElementById("anmeldePasswort").focus();

        } else {
            meldungZeigen(
                "registrierMeldung",
                fehler instanceof TypeError
                    ? "Der Server ist momentan nicht erreichbar. Bitte versuche es erneut."
                    : fehler.message
            );
        }

    } finally {
        ladezustandSetzen(
            false,
            registrierButton,
            "Registrieren"
        );
    }
});
