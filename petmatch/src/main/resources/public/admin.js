// Die Verwaltung ist nur für Vermittler gedacht.
// Hinweis: Das ist nur eine Ansicht. Die Tier-Endpunkte selbst sind
// im Backend noch nicht geschützt (eigener späterer Schritt).
if (holeNutzer()?.rolle !== "VERMITTLER") {
  window.location.href = "index.html";
}

// Welche Aktionen in welchem Status erlaubt sind
const AKTIONEN = {
  ZU_VERMITTELN: ["reservieren", "loeschen"],
  RESERVIERT: ["freigeben", "adoptieren", "loeschen"],
  VERMITTELT: ["loeschen"],
};

const BESCHRIFTUNG = {
  reservieren: "Reservieren",
  freigeben: "Freigeben",
  adoptieren: "Adoptieren",
  loeschen: "Löschen",
};

async function ladeTiere() {
  const antwort = await fetch("/api/tiere");
  const tiere = await antwort.json();
  const liste = document.getElementById("tierListe");
  liste.innerHTML = "";

  for (const tier of tiere) {
    if (tier.status === "GELOESCHT") continue;

    const zeile = document.createElement("tr");
    for (const wert of [tier.name, tier.tierart, tier.rasse,
                        tier.alter, tier.charakter, tier.status]) {
      const zelle = document.createElement("td");
      zelle.textContent = wert ?? "";
      zeile.appendChild(zelle);
    }

    const aktionen = document.createElement("td");
    const anfragenButton = document.createElement("button");
    anfragenButton.textContent = "Anfragen";
    anfragenButton.onclick = () => anfragenAnzeigen(tier);
    aktionen.appendChild(anfragenButton);

    for (const aktion of AKTIONEN[tier.status]) {
      const button = document.createElement("button");
      button.textContent = BESCHRIFTUNG[aktion];
      button.onclick = () => ausfuehren(tier.id, aktion);
      aktionen.appendChild(button);
    }
    zeile.appendChild(aktionen);
    liste.appendChild(zeile);
  }
}

// Merkt sich, zu welchem Tier gerade Anfragen angezeigt werden
let angezeigtesTier = null;

async function anfragenAnzeigen(tier) {
  angezeigtesTier = tier;

  const antwort = await apiFetch(`/api/tiere/${tier.id}/termine`);
  if (!antwort.ok) {
    alert(await antwort.text());
    return;
  }
  const anfragen = await antwort.json();

  document.getElementById("anfragenBereich").hidden = false;
  document.getElementById("anfragenTitel").textContent =
      `Anfragen für ${tier.name}`;

  const liste = document.getElementById("anfragenListe");
  liste.innerHTML = "";

  if (anfragen.length === 0) {
    const zeile = document.createElement("tr");
    const zelle = document.createElement("td");
    zelle.colSpan = 5;
    zelle.textContent = "Für dieses Tier gibt es noch keine Anfragen.";
    zeile.appendChild(zelle);
    liste.appendChild(zeile);
    return;
  }

  for (const anfrage of anfragen) {
    const zeile = document.createElement("tr");

    for (const wert of [
      anfrage.interessentName,
      profilText(anfrage.interessentenprofil),
      terminFormatieren(anfrage.wunschtermin),
      STATUS_TEXT[anfrage.status],
    ]) {
      const zelle = document.createElement("td");
      zelle.textContent = wert ?? "";
      zeile.appendChild(zelle);
    }

    const aktionen = document.createElement("td");
    if (anfrage.status === "ANGEFRAGT") {
      for (const [aktion, text] of [["bestaetigen", "Bestätigen"],
        ["ablehnen", "Ablehnen"]]) {
        const button = document.createElement("button");
        button.textContent = text;
        button.onclick = () => anfrageBearbeiten(anfrage.id, aktion);
        aktionen.appendChild(button);
      }
    }
    zeile.appendChild(aktionen);

    liste.appendChild(zeile);
  }
}

// Fasst das Interessentenprofil zu einem Text zusammen
function profilText(profil) {
  if (!profil) {
    return "Profil nicht ausgefüllt";
  }
  const teile = [profil.wohnort, profil.wohnsituation];
  if (profil.ueberMich) {
    teile.push(profil.ueberMich);
  }
  return teile.join(" · ");
}

async function anfrageBearbeiten(anfrageId, aktion) {
  const antwort = await apiFetch(`/api/termine/${anfrageId}/${aktion}`, {
    method: "POST",
  });
  if (!antwort.ok) {
    alert(await antwort.text());
  }
  // Beim Bestätigen wird das Tier reserviert: beides neu laden
  ladeTiere();
  anfragenAnzeigen(angezeigtesTier);
}


async function ausfuehren(id, aktion) {
  const antwort = await fetch(`/api/tiere/${id}/${aktion}`, { method: "POST" });
  if (!antwort.ok) alert(await antwort.text());
  ladeTiere();
}

document.getElementById("tierFormular").onsubmit = async (event) => {
  event.preventDefault();
  const formular = event.target;
  const daten = Object.fromEntries(new FormData(formular));
  daten.alter = Number(daten.alter);

  const antwort = await fetch("/api/tiere", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(daten),
  });
  if (!antwort.ok) {
    alert(await antwort.text());
    return;
  }
  formular.reset();
  ladeTiere();
};

ladeTiere();
