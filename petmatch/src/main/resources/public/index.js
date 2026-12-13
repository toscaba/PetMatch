// Hier merken wir uns alle Tiere, damit wir nicht bei jedem Tastendruck neu laden müssen.
let alleTiere = [];

// 1. Tiere einmal vom Server holen
async function ladeTiere() {
  const antwort = await fetch("/api/tiere/verfuegbar");
  alleTiere = await antwort.json();
  fuelleTierartAuswahl();
  filtern();
}

// Baut die Auswahl "Hund, Katze, ..." aus den vorhandenen Tieren
function fuelleTierartAuswahl() {
  const auswahl = document.getElementById("tierartFilter");
  const tierarten = [...new Set(alleTiere.map((tier) => tier.tierart))].sort();

  for (const art of tierarten) {
    const option = document.createElement("option");
    option.value = art;
    option.textContent = art;
    auswahl.appendChild(option);
  }
}

// 2. Das "Sieb": nur Tiere behalten, die zur Suche passen
function filtern() {
  const suchtext = document.getElementById("suchfeld").value.toLowerCase();
  const tierart = document.getElementById("tierartFilter").value;

  const gefiltert = alleTiere.filter((tier) => {
    const text = `${tier.name} ${tier.rasse} ${tier.charakter}`.toLowerCase();
    const passtText = text.includes(suchtext);
    const passtArt = tierart === "" || tier.tierart === tierart;
    return passtText && passtArt;
  });

  zeigeTiere(gefiltert);
}

// Baut den unteren Teil einer Tierkarte: Anfrageformular, Anmelde-Link oder nichts
function anfrageBereichErstellen(tier) {
  const nutzer = holeNutzer();
  const bereich = document.createElement("div");
  bereich.className = "anfrage";

  if (!nutzer) {
    const link = document.createElement("a");
    link.href = "anmelden.html";
    link.textContent = "Zum Anfragen anmelden";
    bereich.appendChild(link);
    return bereich;
  }

  if (nutzer.rolle !== "INTERESSENT") {
    return null; // Vermittler sehen keinen Anfrage-Button
  }

  const termin = document.createElement("input");
  termin.type = "datetime-local";
  termin.min = jetztAlsEingabewert(); // Browser sperrt vergangene Termine

  const button = document.createElement("button");
  button.textContent = "Termin anfragen";

  const meldung = document.createElement("p");
  meldung.className = "anfrage-meldung";

  button.onclick = () => terminAnfragen(tier.id, termin.value, meldung);

  bereich.append(termin, button, meldung);
  return bereich;
}

// Aktuelle Zeit im Format, das <input type="datetime-local"> erwartet
function jetztAlsEingabewert() {
  const jetzt = new Date();
  jetzt.setMinutes(jetzt.getMinutes() - jetzt.getTimezoneOffset());
  return jetzt.toISOString().slice(0, 16); // "2026-12-13T14:30"
}

async function terminAnfragen(tierId, wunschtermin, meldung) {
  const antwort = await apiFetch("/api/termine", {
    method: "POST",
    body: JSON.stringify({ tierId, wunschtermin }),
  });

  if (antwort.status === 401) {
    // Anmeldung abgelaufen (z. B. Server neu gestartet)
    window.location.href = "anmelden.html";
    return;
  }

  meldung.textContent = antwort.ok
      ? "Anfrage gesendet. Den Status siehst du in deinem Profil."
      : await antwort.text();
}


// 3. Die passenden Tiere als Karten anzeigen
function zeigeTiere(tiere) {
  const bereich = document.getElementById("tierKarten");
  bereich.innerHTML = "";

  if (alleTiere.length === 0) {
    bereich.textContent = "Zurzeit sind keine Tiere verfügbar.";
    return;
  }
  if (tiere.length === 0) {
    bereich.textContent = "Keine Tiere gefunden. Versuch einen anderen Suchbegriff.";
    return;
  }

  for (const tier of tiere) {
    const karte = document.createElement("div");
    karte.className = "karte";

    const name = document.createElement("h2");
    name.textContent = tier.name;
    karte.appendChild(name);

    for (const zeile of [
      `${tier.tierart}${tier.rasse ? ", " + tier.rasse : ""}`,
      `${tier.alter} Jahre`,
      tier.charakter,
    ]) {
      if (!zeile) continue;
      const absatz = document.createElement("p");
      absatz.textContent = zeile;
      karte.appendChild(absatz);
    }

    const anfrage = anfrageBereichErstellen(tier);
    if (anfrage) {
      karte.appendChild(anfrage);
    }

    bereich.appendChild(karte);
  }
}

// Bei jedem Tippen und bei jeder Auswahl neu filtern
document.getElementById("suchfeld").addEventListener("input", filtern);
document.getElementById("tierartFilter").addEventListener("change", filtern);

ladeTiere();