#!/usr/bin/env python3
# Suite : traduit les autres fichiers visibles, règle la langue de reconnaissance et la source de mise à jour.
import sys
from pathlib import Path
D = Path("app/src/main/kotlin/com/ahaverty/assist")
JOBS = {
 "Speech.kt": [
  (r'''.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IE")''', r'''.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fr-FR")'''),
  (r'''"Microphone permission is off. Open the Assist app to allow it."''', r'''"L'autorisation du micro est désactivée. Ouvre l'application Assist pour l'activer."'''),
  (r'''"Speech recognition needs a connection."''', r'''"La reconnaissance vocale nécessite une connexion."'''),
  (r'''"The microphone is busy. Try again."''', r'''"Le micro est occupé. Réessaie."'''),
  (r'''"Couldn't listen (error $error). Try again."''', r'''"Impossible d'écouter (erreur $error). Réessaie."'''),
  (r'''"none found"''', r'''"aucun trouvé"'''),
 ],
 "ShareActivity.kt": [
  (r'''"Only text, links and photos can be shared to Assist."''', r'''"Seuls les textes, liens et photos peuvent être partagés vers Assist."'''),
  (r'''?: "another app"''', r'''?: "une autre application"'''),
 ],
 "Updater.kt": [
  (r'''https://github.com/ahaverty/assist-overlay/releases/latest/download''', r'''https://github.com/kelian391/assist-overlay/releases/latest/download'''),
  (r'''"Tap to install."''', r'''"Touche pour installer."'''),
  (r'''\nTap to install."''', r'''\nTouche pour installer."'''),
  (r'''"Assist ${a.versionName} is ready"''', r'''"Assist ${a.versionName} est prêt"'''),
  (r'''"Downloading the update…"''', r'''"Téléchargement de la mise à jour…"'''),
  (r'''"Installing… confirm on the next screen."''', r'''"Installation… confirme sur l'écran suivant."'''),
  (r'''"Update failed: ${e.message}"''', r'''"Échec de la mise à jour : ${e.message}"'''),
  (r'''error("download failed (${r.code})")''', r'''error("échec du téléchargement (${r.code})")'''),
 ],
 "Cards.kt": [
  (r'''"Couldn't load $name"''', r'''"Impossible de charger $name"'''),
  (r'''"$name · tap to refresh"''', r'''"$name · touche pour actualiser"'''),
  (r'''"Loading $name…"''', r'''"Chargement de $name…"'''),
  (r'''"humidity ${it.toInt()}%"''', r'''"humidité ${it.toInt()} %"'''),
  (r'''"wind ${it.toInt()}''', r'''"vent ${it.toInt()}'''),
  (r'''"partly cloudy"''', r'''"partiellement nuageux"'''),
 ],
 "EdgeTab.kt": [
  (r'''"${Setup.assistantName}: tap to open"''', r'''"${Setup.assistantName} : touche pour ouvrir"'''),
 ],
 "PhoneActions.kt": [
  (r'''"No time for the alarm"''', r'''"Aucune heure pour l'alarme"'''),
  (r'''"No length for the timer"''', r'''"Aucune durée pour le minuteur"'''),
  (r'''"Opened alarms"''', r'''"Alarmes ouvertes"'''),
  (r'''"Opened timers"''', r'''"Minuteurs ouverts"'''),
  (r'''"No app named"''', r'''"Aucune application nommée"'''),
  (r'''"No destination"''', r'''"Aucune destination"'''),
  (r'''"Nothing to confirm"''', r'''"Rien à confirmer"'''),
  (r'''"Unknown phone action: $what"''', r'''"Action inconnue sur le téléphone : $what"'''),
  (r'''"Couldn't do that on the phone (''', r'''"Impossible de le faire sur le téléphone ('''),
  (r'''"Bad alarm time: $time"''', r'''"Heure d'alarme invalide : $time"'''),
  (r'''"Alarm set for $shown"''', r'''"Alarme réglée à $shown"'''),
  (r'''"Bad timer length: $seconds s"''', r'''"Durée de minuteur invalide : $seconds s"'''),
  (r'''"Timer started: ${length(seconds)}"''', r'''"Minuteur lancé : ${length(seconds)}"'''),
  (r'''"No app called $name"''', r'''"Aucune application nommée $name"'''),
  (r'''"${hit.first} can't be opened"''', r'''"${hit.first} ne peut pas être ouverte"'''),
  (r'''"Opened ${hit.first}"''', r'''"${hit.first} ouverte"'''),
  (r'''"Directions to $to"''', r'''"Itinéraire vers $to"'''),
  (r'''"Can't navigate to $entity"''', r'''"Navigation impossible vers $entity"'''),
  (r'''"Home Assistant has no location for $name"''', r'''"Home Assistant n'a aucune position pour $name"'''),
  (r'''"Directions to $name"''', r'''"Itinéraire vers $name"'''),
  (r'''"Allow Contacts in the Assist app to get directions to people"''', r'''"Autorise les contacts dans l'application Assist pour obtenir un itinéraire vers une personne"'''),
  (r'''"Directions to ${found.first}"''', r'''"Itinéraire vers ${found.first}"'''),
  (r'''"No address in contacts for ${tried.joinToString(" or ")}"''', r'''"Aucune adresse dans les contacts pour ${tried.joinToString(" ou ")}"'''),
  (r'''"No app on the phone can do that"''', r'''"Aucune application du téléphone ne peut faire ça"'''),
 ],
}
for name, pairs in JOBS.items():
    p = D / name
    if not p.exists():
        print(f"[fichier absent] {name}"); continue
    t = p.read_text(encoding="utf-8")
    for old, new in pairs:
        n = t.count(old)
        if n:
            t = t.replace(old, new); print(f"[ok x{n}] {name}: {old[:60]}")
        else:
            print(f"[absent] {name}: {old[:60]}")
    p.write_text(t, encoding="utf-8")
