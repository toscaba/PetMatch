
// STATUS_TEXT und terminFormatieren kommen aus auth.js

const datenFormular = document.getElementById("datenFormular");
const interessentFormular = document.getElementById("interessentFormular");
const vermittlerFormular = document.getElementById("vermittlerFormular");

const istTierheim = document.getElementById("istTierheim");
const tierheimFeld = document.getElementById("tierheimFeld");
const tierheimName = document.getElementById("tierheimName");

let speicherungLaeuft = false;
let terminAktionLaeuft = false;

// --- Meldungen ---

function meldungZeigen(id, text, typ = "fehler") {
    const element = document.getElementById(id);

    element.textContent = text;
    element.className = "formular-meldung";

    if (text) {
        element.classList.add(typ);
    }
}

async function fehlermeldungErmitteln(antwort, standardmeldung) {
    const text = await antwort.text();
    return text.trim() || standardmeldung;
}

function sitzungUngueltig(antwort) {
    if (antwort.status === 401) {
        anmeldungLoeschen();
        window.location.href = "anmelden.html";
        return true;
    }

    return false;
}

// --- Ladezustand der Formulare ---

function ladezustandSetzen(formular, aktiv) {
    speicherungLaeuft = aktiv;

    const formulare = [
        datenFormular,
        interessentFormular,
        vermittlerFormular
    ];

    for (const element of formulare) {
        const button = element.querySelector(
            'button[type="submit"]'
        );

        button.disabled = aktiv;
    }

    const button = formular.querySelector(
        'button[type="submit"]'
    );

    if (aktiv) {
        button.dataset.originalText = button.textContent.trim();
        button.textContent = "Wird gespeichert …";
    } else {
        button.textContent = button.dataset.originalText;
    }

    formular.setAttribute("aria-busy", String(aktiv));
}

// --- Profildaten speichern ---

async function speichern(url, daten, formular, meldungId) {
    if (speicherungLaeuft) return;

    meldungZeigen(meldungId, "");

    const token = holeToken();

    if (!token) {
        window.location.href = "anmelden.html";
        return;
    }

    ladezustandSetzen(formular, true);

    try {
        const antwort = await apiFetch(url, {
            method: "PUT",
            body: JSON.stringify(daten),
        });

        if (sitzungUngueltig(antwort)) return;

        if (!antwort.ok) {
            meldungZeigen(
                meldungId,
                await fehlermeldungErmitteln(
                    antwort,
                    "Die Änderungen konnten nicht gespeichert werden."
                )
            );

            return;
        }

        const nutzer = await antwort.json();

        // Zwischenzeitlich geänderte Sitzung nicht überschreiben
        if (holeToken() !== token) return;

        anmeldungSpeichern(token, nutzer);
        navigationAnzeigen();

        meldungZeigen(
            meldungId,
            "Deine Änderungen wurden erfolgreich gespeichert.",
            "erfolg"
        );

    } catch (fehler) {
        meldungZeigen(
            meldungId,
            "Die Änderungen konnten nicht gespeichert werden. "
            + "Bitte überprüfe deine Verbindung und versuche es erneut."
        );

    } finally {
        ladezustandSetzen(formular, false);
    }
}

// --- Profil laden ---

async function profilLaden() {
    meldungZeigen(
        "meldung",
        "Dein Profil wird geladen …",
        "info"
    );

    try {
        // Gemeinsame Sitzungsprüfung aus auth.js abwarten
        const nutzer = await sitzungsPruefung;

        if (!nutzer) {
            if (!holeToken()) {
                window.location.href = "anmelden.html";
            } else {
                meldungZeigen(
                    "meldung",
                    "Dein Profil konnte nicht geladen werden. "
                    + "Bitte lade die Seite erneut."
                );
            }

            return;
        }

        datenFormular.elements.namedItem("name").value =
            nutzer.name ?? "";

        datenFormular.elements.namedItem("email").value =
            nutzer.email ?? "";

        document.getElementById("datenBereich").hidden = false;

        if (nutzer.rolle === "INTERESSENT") {
            interessentAnzeigen(nutzer.interessentenprofil);

        } else if (nutzer.rolle === "VERMITTLER") {
            vermittlerAnzeigen(nutzer.vermittlerprofil);
        }

        meldungZeigen("meldung", "");

    } catch (fehler) {
        meldungZeigen(
            "meldung",
            "Dein Profil konnte nicht geladen werden. "
            + "Bitte versuche es erneut."
        );
    }
}

// --- Interessentenprofil anzeigen ---

function interessentAnzeigen(profil) {
    document.getElementById("interessentBereich").hidden = false;

    if (profil) {
        interessentFormular.elements.namedItem("ueberMich").value =
            profil.ueberMich ?? "";

        interessentFormular.elements.namedItem("wohnort").value =
            profil.wohnort ?? "";

        interessentFormular.elements.namedItem("wohnsituation").value =
            profil.wohnsituation ?? "";
    }

    anfragenLaden();
}

// --- Vermittlerprofil anzeigen ---

function vermittlerAnzeigen(profil) {
    document.getElementById("vermittlerBereich").hidden = false;

    if (profil) {
        istTierheim.checked = profil.tierheim;

        tierheimName.value = profil.tierheimName ?? "";
    }

    tierheimFeldAktualisieren();
}

// Tierheimname nur bei ausgewählter Checkbox anzeigen
function tierheimFeldAktualisieren() {
    const aktiv = istTierheim.checked;

    tierheimFeld.hidden = !aktiv;
    tierheimName.required = aktiv;
    tierheimName.disabled = !aktiv;
}

istTierheim.addEventListener(
    "change",
    tierheimFeldAktualisieren
);

// --- Tabellenmeldungen ---

function tabellenmeldungZeigen(text) {
    const liste = document.getElementById("anfragenListe");

    liste.innerHTML = "";

    const zeile = document.createElement("tr");
    const zelle = document.createElement("td");

    zelle.colSpan = 4;
    zelle.textContent = text;

    zeile.appendChild(zelle);
    liste.appendChild(zeile);
}

// --- Meine Terminanfragen ---

async function anfragenLaden() {
    const liste = document.getElementById("anfragenListe");

    tabellenmeldungZeigen("Terminanfragen werden geladen …");

    try {
        const antwort = await apiFetch("/api/termine/meine");

        if (sitzungUngueltig(antwort)) return;

        if (!antwort.ok) {
            tabellenmeldungZeigen(
                "Die Terminanfragen konnten nicht geladen werden."
            );

            return;
        }

        const anfragen = await antwort.json();

        liste.innerHTML = "";

        if (anfragen.length === 0) {
            tabellenmeldungZeigen(
                "Du hast noch keine Termine angefragt."
            );

            return;
        }

        for (const anfrage of anfragen) {
            const zeile = document.createElement("tr");

            // Tier und Wunschtermin
            for (const wert of [
                anfrage.tierName,
                terminFormatieren(anfrage.wunschtermin)
            ]) {
                const zelle = document.createElement("td");

                zelle.textContent = wert ?? "";

                zeile.appendChild(zelle);
            }

            // Status
            const statusZelle = document.createElement("td");
            const status = document.createElement("span");

            status.className = "termin-status";

            const bekannteStatus = [
                "ANGEFRAGT",
                "BESTAETIGT",
                "ABGELEHNT",
                "ZURUECKGEZOGEN"
            ];

            if (bekannteStatus.includes(anfrage.status)) {
                status.classList.add(
                    anfrage.status.toLowerCase()
                );
            }

            status.textContent =
                STATUS_TEXT[anfrage.status] ?? anfrage.status;

            statusZelle.appendChild(status);
            zeile.appendChild(statusZelle);

            // Aktion
            const aktion = document.createElement("td");

            if (anfrage.status === "ANGEFRAGT") {
                const button = document.createElement("button");

                button.textContent = "Zurückziehen";
                button.type = "button";
                button.disabled = terminAktionLaeuft;

                button.onclick = () =>
                    zurueckziehen(anfrage.id, button);

                aktion.appendChild(button);
            }

            zeile.appendChild(aktion);
            liste.appendChild(zeile);
        }

    } catch (fehler) {
        tabellenmeldungZeigen(
            "Die Terminanfragen konnten nicht geladen werden. "
            + "Bitte versuche es erneut."
        );
    }
}

// --- Terminanfrage zurückziehen ---

async function zurueckziehen(id, button) {
    if (terminAktionLaeuft) return;

    const bestaetigt = window.confirm(
        "Möchtest du diese Terminanfrage wirklich zurückziehen?"
    );

    if (!bestaetigt) return;

    terminAktionLaeuft = true;

    const buttons = document.querySelectorAll(
        "#anfragenListe button"
    );

    buttons.forEach(element => {
        element.disabled = true;
    });

    button.textContent = "Wird zurückgezogen …";

    meldungZeigen("terminMeldung", "");

    try {
        const antwort = await apiFetch(
            `/api/termine/${id}/zurueckziehen`,
            {
                method: "POST",
            }
        );

        if (sitzungUngueltig(antwort)) return;

        if (!antwort.ok) {
            meldungZeigen(
                "terminMeldung",
                await fehlermeldungErmitteln(
                    antwort,
                    "Die Terminanfrage konnte nicht zurückgezogen werden."
                )
            );

            return;
        }

        meldungZeigen(
            "terminMeldung",
            "Die Terminanfrage wurde erfolgreich zurückgezogen.",
            "erfolg"
        );

    } catch (fehler) {
        meldungZeigen(
            "terminMeldung",
            "Die Anfrage konnte nicht abgeschlossen werden. "
            + "Bitte überprüfe deine Verbindung."
        );

    } finally {
        terminAktionLaeuft = false;

        // Aktuellen Status vom Backend übernehmen
        await anfragenLaden();
    }
}

// --- Persönliche Daten speichern ---

datenFormular.addEventListener("submit", (event) => {
    event.preventDefault();

    if (speicherungLaeuft) return;

    const daten = Object.fromEntries(
        new FormData(datenFormular)
    );

    const name = daten.name.trim();
    const email = daten.email.trim();

    if (!name) {
        meldungZeigen(
            "datenMeldung",
            "Bitte gib einen gültigen Namen ein."
        );

        document.getElementById("profilName").focus();
        return;
    }

    if (!email) {
        meldungZeigen(
            "datenMeldung",
            "Bitte gib eine E-Mail-Adresse ein."
        );

        document.getElementById("profilEmail").focus();
        return;
    }

    speichern(
        "/api/nutzer/me",
        { name, email },
        datenFormular,
        "datenMeldung"
    );
});

// --- Interessentenprofil speichern ---

interessentFormular.addEventListener("submit", (event) => {
    event.preventDefault();

    if (speicherungLaeuft) return;

    const daten = Object.fromEntries(
        new FormData(interessentFormular)
    );

    const ueberMich = daten.ueberMich.trim();
    const wohnort = daten.wohnort.trim();
    const wohnsituation = daten.wohnsituation.trim();

    if (!wohnort) {
        meldungZeigen(
            "interessentMeldung",
            "Bitte gib deinen Wohnort ein."
        );

        document.getElementById("wohnort").focus();
        return;
    }

    if (!wohnsituation) {
        meldungZeigen(
            "interessentMeldung",
            "Bitte beschreibe deine Wohnsituation."
        );

        document.getElementById("wohnsituation").focus();
        return;
    }

    speichern(
        "/api/nutzer/me/interessentenprofil",
        {
            ueberMich,
            wohnort,
            wohnsituation
        },
        interessentFormular,
        "interessentMeldung"
    );
});

// --- Vermittlerprofil speichern ---

vermittlerFormular.addEventListener("submit", (event) => {
    event.preventDefault();

    if (speicherungLaeuft) return;

    const tierheim = istTierheim.checked;

    const name = tierheim
        ? tierheimName.value.trim()
        : "";

    if (tierheim && !name) {
        meldungZeigen(
            "vermittlerMeldung",
            "Bitte gib den Namen deines Tierheims ein."
        );

        tierheimName.focus();
        return;
    }

    speichern(
        "/api/nutzer/me/vermittlerprofil",
        {
            istTierheim: tierheim,
            tierheimName: name
        },
        vermittlerFormular,
        "vermittlerMeldung"
    );
});

// --- Seite initialisieren ---

profilLaden();
