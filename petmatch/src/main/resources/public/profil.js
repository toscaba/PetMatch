// STATUS_TEXT und terminFormatieren kommen aus auth.js

function meldungZeigen(text) {
    document.getElementById("meldung").textContent = text;
}

// Schickt ein Formular per PUT und übernimmt den aktualisierten Nutzer
async function speichern(url, daten) {
    const antwort = await apiFetch(url, {
        method: "PUT",
        body: JSON.stringify(daten),
    });

    if (!antwort.ok) {
        meldungZeigen(await antwort.text());
        return;
    }

    const nutzer = await antwort.json();
    anmeldungSpeichern(holeToken(), nutzer);
    navigationAnzeigen(); // z. B. neuer Name in "Hallo …"
    meldungZeigen("Gespeichert.");
}

// --- Seite aufbauen ---

async function profilLaden() {
    const antwort = await apiFetch("/api/nutzer/me");

    if (!antwort.ok) {
        // Nicht (mehr) angemeldet
        window.location.href = "anmelden.html";
        return;
    }

    const nutzer = await antwort.json();

    const datenFormular = document.getElementById("datenFormular");
    datenFormular.name.value = nutzer.name;
    datenFormular.email.value = nutzer.email;

    if (nutzer.rolle === "INTERESSENT") {
        interessentAnzeigen(nutzer.interessentenprofil);
    } else {
        vermittlerAnzeigen(nutzer.vermittlerprofil);
    }
}

function interessentAnzeigen(profil) {
    document.getElementById("interessentBereich").hidden = false;

    // Profil kann noch null sein, wenn es nie ausgefüllt wurde
    if (profil) {
        const formular = document.getElementById("interessentFormular");
        formular.ueberMich.value = profil.ueberMich ?? "";
        formular.wohnort.value = profil.wohnort;
        formular.wohnsituation.value = profil.wohnsituation;
    }

    anfragenLaden();
}

function vermittlerAnzeigen(profil) {
    document.getElementById("vermittlerBereich").hidden = false;

    if (profil) {
        const formular = document.getElementById("vermittlerFormular");
        formular.istTierheim.checked = profil.tierheim; // Antwort heißt "tierheim"
        formular.tierheimName.value = profil.tierheimName ?? "";
    }
}

// --- Meine Anfragen ---

async function anfragenLaden() {
    const antwort = await apiFetch("/api/termine/meine");
    const anfragen = await antwort.json();
    const liste = document.getElementById("anfragenListe");
    liste.innerHTML = "";

    if (anfragen.length === 0) {
        const zeile = document.createElement("tr");
        const zelle = document.createElement("td");
        zelle.colSpan = 4;
        zelle.textContent = "Du hast noch keine Termine angefragt.";
        zeile.appendChild(zelle);
        liste.appendChild(zeile);
        return;
    }

    for (const anfrage of anfragen) {
        const zeile = document.createElement("tr");

        for (const wert of [
            anfrage.tierName,
            terminFormatieren(anfrage.wunschtermin),
            STATUS_TEXT[anfrage.status],
        ]) {
            const zelle = document.createElement("td");
            zelle.textContent = wert ?? "";
            zeile.appendChild(zelle);
        }

        const aktion = document.createElement("td");
        if (anfrage.status === "ANGEFRAGT") {
            const button = document.createElement("button");
            button.textContent = "Zurückziehen";
            button.onclick = () => zurueckziehen(anfrage.id);
            aktion.appendChild(button);
        }
        zeile.appendChild(aktion);

        liste.appendChild(zeile);
    }
}

async function zurueckziehen(id) {
    const antwort = await apiFetch(`/api/termine/${id}/zurueckziehen`, {
        method: "POST",
    });
    if (!antwort.ok) {
        meldungZeigen(await antwort.text());
    }
    anfragenLaden();
}

// --- Formulare ---

document.getElementById("datenFormular").onsubmit = (event) => {
    event.preventDefault();
    const daten = Object.fromEntries(new FormData(event.target));
    speichern("/api/nutzer/me", daten);
};

document.getElementById("interessentFormular").onsubmit = (event) => {
    event.preventDefault();
    const daten = Object.fromEntries(new FormData(event.target));
    speichern("/api/nutzer/me/interessentenprofil", daten);
};

document.getElementById("vermittlerFormular").onsubmit = (event) => {
    event.preventDefault();
    const formular = event.target;
    // Checkbox liefert in FormData "on" oder fehlt ganz: deshalb von Hand
    speichern("/api/nutzer/me/vermittlerprofil", {
        istTierheim: formular.istTierheim.checked,
        tierheimName: formular.tierheimName.value,
    });
};

profilLaden();