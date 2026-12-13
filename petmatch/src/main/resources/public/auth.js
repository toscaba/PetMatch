// Gemeinsame Hilfsfunktionen für Anmeldung, Navigation und Anzeige.
// Wird auf jeder Seite VOR dem seiteneigenen Skript eingebunden.

const TOKEN_SCHLUESSEL = "petmatchToken";
const NUTZER_SCHLUESSEL = "petmatchNutzer";

// --- Anmeldung im Browser merken ---

function anmeldungSpeichern(token, nutzer) {
    localStorage.setItem(TOKEN_SCHLUESSEL, token);
    localStorage.setItem(NUTZER_SCHLUESSEL, JSON.stringify(nutzer));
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
    return text ? JSON.parse(text) : null;
}

// --- Anfragen an den Server ---

// Wie fetch(), schickt aber das Token mit und setzt bei einem Body den JSON-Header
async function apiFetch(url, optionen = {}) {
    const headers = { ...(optionen.headers || {}) };

    const token = holeToken();
    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }
    if (optionen.body) {
        headers["Content-Type"] = "application/json";
    }

    const antwort = await fetch(url, { ...optionen, headers });

    // Token ungültig (z. B. Server neu gestartet): lokale Anmeldung verwerfen
    if (antwort.status === 401) {
        anmeldungLoeschen();
    }

    return antwort;
}

async function abmelden() {
    await apiFetch("/api/nutzer/abmelden", { method: "POST" });
    anmeldungLoeschen();
    window.location.href = "index.html";
}

// --- Navigation ---

function navigationAnzeigen() {
    const nav = document.getElementById("navigation");
    if (!nav) return;

    nav.innerHTML = "";
    const nutzer = holeNutzer();

    const links = [["index.html", "Startseite"]];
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

// Beim Laden prüfen, ob die gespeicherte Anmeldung noch gilt
async function anmeldungPruefen() {
    if (holeToken()) {
        const antwort = await apiFetch("/api/nutzer/me");
        if (antwort.ok) {
            // Aktuelle Daten übernehmen (z. B. nach Namensänderung)
            anmeldungSpeichern(holeToken(), await antwort.json());
        }
    }
    navigationAnzeigen();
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

anmeldungPruefen();