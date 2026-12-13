// Zeigt eine Fehlermeldung über den Formularen an
function meldungZeigen(text) {
    document.getElementById("meldung").textContent = text;
}

// Meldet mit E-Mail und Passwort an und leitet je nach Rolle weiter
async function anmelden(email, passwort) {
    const antwort = await apiFetch("/api/nutzer/anmelden", {
        method: "POST",
        body: JSON.stringify({ email, passwort }),
    });

    if (!antwort.ok) {
        meldungZeigen(await antwort.text());
        return;
    }

    const { token, nutzer } = await antwort.json();
    anmeldungSpeichern(token, nutzer);

    window.location.href =
        nutzer.rolle === "VERMITTLER" ? "admin.html" : "index.html";
}

document.getElementById("anmeldeFormular").onsubmit = async (event) => {
    event.preventDefault();
    const daten = Object.fromEntries(new FormData(event.target));
    await anmelden(daten.email, daten.passwort);
};

document.getElementById("registrierFormular").onsubmit = async (event) => {
    event.preventDefault();
    const daten = Object.fromEntries(new FormData(event.target));

    const antwort = await apiFetch("/api/nutzer/registrieren", {
        method: "POST",
        body: JSON.stringify(daten),
    });

    if (!antwort.ok) {
        meldungZeigen(await antwort.text());
        return;
    }

    // Registrierung liefert kein Token: direkt danach anmelden
    await anmelden(daten.email, daten.passwort);
};

// Wer schon angemeldet ist, braucht diese Seite nicht
if (holeNutzer()) {
    window.location.href = "index.html";
}