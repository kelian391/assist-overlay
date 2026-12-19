#!/usr/bin/env python3
# Traduit en français les textes visibles de Assist Overlay (Ui.kt, Conversation.kt) et liste le reste.
# Usage : cd ~/ao && python3 traduire_ui.py   (branche feat/nova-fr)
import re, sys
from pathlib import Path

D = Path("app/src/main/kotlin/com/ahaverty/assist")

UI = [
 (r'''"Recent chats"''', r'''"Discussions récentes"'''),
 (r'''contentDescription = "More options"''', r'''contentDescription = "Plus d'options"'''),
 (r'''"Continue in Claude"''', r'''"Continuer dans Claude"'''),
 (r'''"Mute spoken replies"''', r'''"Couper les réponses vocales"'''),
 (r'''"Speak replies"''', r'''"Lire les réponses à voix haute"'''),
 (r'''"Don't listen on open"''', r'''"Ne pas écouter à l'ouverture"'''),
 (r'''"Listen on open"''', r'''"Écouter à l'ouverture"'''),
 (r'''"Don't listen again after replies"''', r'''"Ne pas réécouter après les réponses"'''),
 (r'''"Listen again after replies"''', r'''"Réécouter après les réponses"'''),
 (r'''"Got it, sending…"''', r'''"C'est noté, j'envoie…"'''),
 (r'''"Stopping in ${state.stopsIn} s, finish up…"''', r'''"Arrêt dans ${state.stopsIn} s, termine ta phrase…"'''),
 (r'''"Listening until you let go…"''', r'''"J'écoute jusqu'à ce que tu relâches…"'''),
 (r'''else -> "Listening…"''', r'''else -> "J'écoute…"'''),
 (r'''Phase.Thinking -> "Thinking…"''', r'''Phase.Thinking -> "Je réfléchis…"'''),
 (r'''Phase.Speaking -> "Speaking"''', r'''Phase.Speaking -> "Je réponds"'''),
 (r'''contentDescription = "Plan a meal in Meal Log"''', r'''contentDescription = "Planifier un repas dans Meal Log"'''),
 (r'''contentDescription = "Back to the chat"''', r'''contentDescription = "Retour à la discussion"'''),
 (r'''contentDescription = "New chat"''', r'''contentDescription = "Nouvelle discussion"'''),
 (r'''contentDescription = "Close"''', r'''contentDescription = "Fermer"'''),
 (r'''"Go ahead, I'm listening"''', r'''"Vas-y, je t'écoute"'''),
 (r'''if (it.isEmpty()) "Hi. What can I do?" else "Hi $it. What can I do?"''', r'''if (it.isEmpty()) "Bonjour. Que puis-je faire ?" else "Bonjour $it. Que puis-je faire ?"'''),
 (r'''BubbleAction("Edit"''', r'''BubbleAction("Modifier"'''),
 (r'''BubbleAction("Cancel"''', r'''BubbleAction("Annuler"'''),
 (r'''"Sends when ${Setup.assistantName} has answered"''', r'''"Envoyé quand ${Setup.assistantName} aura répondu"'''),
 (r'''"with your screen in $screen"''', r'''"avec ton écran dans $screen"'''),
 (r'''"What about ${if (state.photos.size == 1) "it" else "them"}?"''', r'''"Une question sur ${if (state.photos.size == 1) "cette photo" else "ces photos"} ?"'''),
 (r'''"Ask about this screen"''', r'''"Pose une question sur cet écran"'''),
 (r'''"Ask ${Setup.assistantName}"''', r'''"Demande à ${Setup.assistantName}"'''),
 (r'''contentDescription = "Send"''', r'''contentDescription = "Envoyer"'''),
 (r'''"Done talking"''', r'''"J'ai fini de parler"'''),
 (r'''"Stop speaking and listen"''', r'''"Arrêter la lecture et écouter"'''),
 (r'''"Talk, or hold to talk until you let go"''', r'''"Parler, ou maintenir pour parler jusqu'au relâchement"'''),
 (r'''"Ask about what's on screen (${a.label})"''', r'''"Poser une question sur l'écran (${a.label})"'''),
 (r'''"Screen of ${a.label} goes with your question. Tap to remove"''', r'''"L'écran de ${a.label} accompagne ta question. Touche pour le retirer"'''),
 (r'''contentDescription = "Add photos"''', r'''contentDescription = "Ajouter des photos"'''),
 (r'''text = { Text("Camera") }''', r'''text = { Text("Appareil photo") }'''),
 (r'''"Photo going with your question. Tap to remove"''', r'''"Photo jointe à ta question. Touche pour la retirer"'''),
 (r'''"Didn't upload, will try again"''', r'''"Envoi échoué, nouvel essai prévu"'''),
 (r'''"Photo you sent"''', r'''"Photo envoyée"'''),
 (r'''"Screen not available"''', r'''"Écran non disponible"'''),
 (r'''"No saved chats yet. Each conversation is kept here for ${History.DAYS} days."''', r'''"Aucune discussion enregistrée. Chaque conversation est conservée ici ${History.DAYS} jours."'''),
 (r'''contentDescription = "Delete"''', r'''contentDescription = "Supprimer"'''),
 (r'''"just now"''', r'''"à l'instant"'''),
 (r'''"${mins}m ago"''', r'''"il y a ${mins} min"'''),
 (r'''"${mins / 60}h ago"''', r'''"il y a ${mins / 60} h"'''),
 (r'''"yesterday"''', r'''"hier"'''),
 (r'''java.util.Locale.UK''', r'''java.util.Locale.FRANCE'''),
 (r'''"Shared from ${a.label}"''', r'''"Partagé depuis ${a.label}"'''),
 (r'''"Sending screen: ${a.label}"''', r'''"Écran envoyé : ${a.label}"'''),
 (r'''"Use screen: ${a.label}"''', r'''"Utiliser l'écran : ${a.label}"'''),
 (r'''contentDescription = "Remove"''', r'''contentDescription = "Retirer"'''),
]

CONV = [
 (r'''"Open the Assist app and sign in to Home Assistant first."''', r'''"Ouvre d'abord l'application Assist et connecte-toi à Home Assistant."'''),
 (r'''"Open the Assist app to allow the microphone."''', r'''"Ouvre l'application Assist pour autoriser le micro."'''),
 (r'''"Android didn't pass this screen. Check \"Use text from screen\" is on, and some apps block it."''', r'''"Android n'a pas transmis cet écran. Vérifie que « Utiliser le texte à l'écran » est activé ; certaines applications le bloquent."'''),
 (r'''"Couldn't open the ${if (camera) \"camera\" else \"photo picker\"}"''', r'''"Impossible d'ouvrir ${if (camera) \"l'appareil photo\" else \"le sélecteur de photos\"}"'''),
 (r'''"Up to ${Photos.MAX_PER_QUESTION} photos at a time"''', r'''"${Photos.MAX_PER_QUESTION} photos maximum à la fois"'''),
 (r'''"Couldn't read one of the photos"''', r'''"Impossible de lire une des photos"'''),
 (r'''"That was my own voice, so I didn't send it."''', r'''"C'était ma propre voix, je ne l'ai donc pas envoyé."'''),
 (r'''Not signed in. Open the Assist app to sign in to Home Assistant.''', r'''Non connecté. Ouvre l'application Assist pour te connecter à Home Assistant.'''),
 (r'''Couldn't reach Home Assistant''', r'''Impossible de joindre Home Assistant'''),
 (r'''Unlock your phone within 2 minutes to confirm''', r'''Déverrouille ton téléphone dans les 2 minutes pour confirmer'''),
 (r'''Unlock your phone to confirm''', r'''Déverrouille ton téléphone pour confirmer'''),
 (r'''Phone unlocked, confirming''', r'''Téléphone déverrouillé, confirmation en cours'''),
 (r'''Couldn't open Claude''', r'''Impossible d'ouvrir Claude'''),
 (r'''Claude isn't installed. The conversation is on the clipboard.''', r'''Claude n'est pas installé. La conversation est dans le presse-papiers.'''),
 (r'''Still working on it''', r'''Toujours en cours'''),
 (r'''Tap to see the reply''', r'''Touche pour voir la réponse'''),
 (r'''Tap to go back to the conversation''', r'''Touche pour revenir à la conversation'''),
 (r'''} answered"''', r'''} a répondu"'''),
 (r'''+ " answered"''', r'''+ " a répondu"'''),
]

JOBS = [("Ui.kt", UI), ("Conversation.kt", CONV)]
for name, pairs in JOBS:
    p = D / name
    if not p.exists():
        sys.exit(f"{p} introuvable : lance le script depuis la racine du dépôt (cd ~/ao).")
    t = p.read_text(encoding="utf-8")
    for old, new in pairs:
        n = t.count(old)
        if n:
            t = t.replace(old, new)
            print(f"[ok x{n}] {name}: {old[:60]}")
        else:
            print(f"[absent] {name}: {old[:60]}")
    p.write_text(t, encoding="utf-8")

print("\n=== Textes encore à vérifier (tous fichiers) ===")
LIT = re.compile(r'"([^"\n]*[A-Za-z]{3,}[^"\n]* [^"\n]*)"')
SKIP = ("Log.", "trace(", "import ", "Regex(", "getString", "putString", "Intent(", "startsWith", "//", "*")
FR = re.compile(r"[éèêàùçîô]|\b(Ouvre|Impossible|Déverrouille|Non connecté|Touche)\b")
for f in sorted(D.glob("*.kt")):
    for i, line in enumerate(f.read_text(encoding="utf-8").splitlines(), 1):
        if line.strip().startswith(SKIP) or any(k in line for k in ("Log.", "trace(")):
            continue
        for m in LIT.finditer(line):
            if not FR.search(m.group(1)):
                print(f"{f.name}:{i}: {m.group(1)[:110]}")
