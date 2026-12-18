
// Gemeinsame Hilfsfunktionen für Anmeldung, Navigation und Anzeige.
// Wird auf jeder Seite VOR dem seiteneigenen Skript eingebunden.

const TOKEN_SCHLUESSEL = "petmatchToken";
const NUTZER_SCHLUESSEL = "petmatchNutzer";

// --- Anmeldung im Browser merken ---

function anmeldungSpeichern(token, nutzer) {
    localStorage.setItem(TOKEN_SCHLUESSEL, token);
    localStorage.setItem(
        NUTZER_SCHLUESSEL,
        JSON.stringify(nutzer)
    );
}

function anmeldungLoeschen() {
    localStorage.removeItem(TOKEN_SCHLUESSEL);
    localStorage.removeItem(NUTZER_SCHLUESSEL);
}

function holeToken() {
    return localStorage.getItem(TOKEN_SCHLUESSEL);
}

// Liefert den angemeldeten Nutzer oder null
function holeNutzer() {
    const text = localStorage.getItem(NUTZER_SCHLUESSEL);

    if (!text || !holeToken()) {
        return null;
    }

    try {
        return JSON.parse(text);

    } catch (fehler) {
        anmeldungLoeschen();
        return null;
    }
}

// --- Anfragen an den Server ---

// Ergänzt das Sitzungstoken und den JSON-Header
async function apiFetch(url, optionen = {}) {
    const headers = { ...(optionen.headers || {}) };

    const token = holeToken();

    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    if (optionen.body) {
        headers["Content-Type"] = "application/json";
    }

    const antwort = await fetch(url, {
        ...optionen,
        headers
    });

    // Ungültige Sitzung verwerfen
    if (antwort.status === 401 && holeToken() === token) {
        anmeldungLoeschen();
        navigationAnzeigen();
    }

    return antwort;
}

// --- Abmeldung ---

async function abmelden() {
    try {
        const antwort = await apiFetch("/api/nutzer/abmelden", {
            method: "POST"
        });

        if (!antwort.ok && antwort.status !== 401) {
            console.warn(
                "Die serverseitige Abmeldung war nicht erfolgreich."
            );
        }

    } catch (fehler) {
        console.warn(
            "Der Server war bei der Abmeldung nicht erreichbar."
        );

    } finally {
        // Lokale Anmeldung unabhängig von der Serverantwort entfernen
        anmeldungLoeschen();
        window.location.href = "index.html";
    }
}

// --- Navigation ---

function navigationAnzeigen() {
    const nav = document.getElementById("navigation");

    if (!nav) return;

    nav.innerHTML = "";
    nav.setAttribute("aria-label", "Hauptnavigation");

    const nutzer = holeNutzer();

    const aktuelleSeite =
        window.location.pathname.split("/").pop() || "index.html";

    const links = [
        ["index.html", "Startseite"]
    ];

    if (nutzer && nutzer.rolle === "VERMITTLER") {
        links.push(["admin.html", "Verwaltung"]);
    }

    if (nutzer) {
        links.push(["profil.html", "Profil"]);
    } else {
        links.push(["anmelden.html", "Anmelden"]);
    }

    for (const [ziel, text] of links) {
        const link = document.createElement("a");

        link.href = ziel;
        link.textContent = text;

        // Aktuell geöffnete Seite kennzeichnen
        if (ziel === aktuelleSeite) {
            link.classList.add("aktiv");
            link.setAttribute("aria-current", "page");
        }

        nav.appendChild(link);
    }

    if (nutzer) {
        const gruss = document.createElement("span");
        gruss.textContent = `Hallo ${nutzer.name}`;

        nav.appendChild(gruss);

        const abmeldeLink = document.createElement("a");

        abmeldeLink.href = "#";
        abmeldeLink.textContent = "Abmelden";

        abmeldeLink.onclick = (event) => {
            event.preventDefault();
            abmelden();
        };

        nav.appendChild(abmeldeLink);
    }
}

// --- Sitzung beim Laden überprüfen ---

async function anmeldungPruefen() {
    const token = holeToken();

    if (!token) {
        anmeldungLoeschen();
        navigationAnzeigen();
        return null;
    }

    try {
        const antwort = await apiFetch("/api/nutzer/me");

        // Zwischenzeitlich geänderte Sitzung nicht überschreiben
        if (holeToken() !== token) {
            navigationAnzeigen();
            return null;
        }

        if (antwort.ok) {
            const nutzer = await antwort.json();

            if (holeToken() !== token) {
                navigationAnzeigen();
                return null;
            }

            anmeldungSpeichern(token, nutzer);
            navigationAnzeigen();

            // Bereits angemeldete Nutzer rollenabhängig weiterleiten
            const aktuelleSeite =
                window.location.pathname.split("/").pop();

            if (aktuelleSeite === "anmelden.html") {
                window.location.href =
                    nutzer.rolle === "VERMITTLER"
                        ? "admin.html"
                        : "index.html";
            }

            return nutzer;
        }

        if (antwort.status === 401 || antwort.status === 403) {
            anmeldungLoeschen();
        } else {
            console.warn(
                "Die Sitzung konnte nicht überprüft werden."
            );
        }

    } catch (fehler) {
        // Bei Netzwerkproblemen die Sitzung nicht sofort verwerfen
        console.warn(
            "Der Server ist momentan nicht erreichbar."
        );
    }

    navigationAnzeigen();
    return null;
}

// --- Gemeinsame Anzeige-Hilfen (Profil und Verwaltung) ---

// Lesbare Texte für die Status aus dem Backend
const STATUS_TEXT = {
    ANGEFRAGT: "Angefragt",
    BESTAETIGT: "Bestätigt",
    ABGELEHNT: "Abgelehnt",
    ZURUECKGEZOGEN: "Zurückgezogen",
};

// "2026-12-20T14:00" -> "20.12.2026, 14:00"
function terminFormatieren(text) {
    return new Date(text).toLocaleString("de-DE", {
        dateStyle: "medium",
        timeStyle: "short",
    });
}

// Navigation initial anzeigen und Sitzung überprüfen
navigationAnzeigen();

const sitzungsPruefung = anmeldungPruefen();
