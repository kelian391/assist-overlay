#!/usr/bin/env python3
# Dernière passe : écran de configuration, erreurs, notifications, langue du micro en direct.
from pathlib import Path
D = Path("app/src/main/kotlin/com/ahaverty/assist")
JOBS = {
 "WhisperSpeech.kt": [
  (r'''RecognizerIntent.EXTRA_LANGUAGE, "en-IE"''', r'''RecognizerIntent.EXTRA_LANGUAGE, "fr-FR"'''),
  (r'''"Couldn't open the microphone."''', r'''"Impossible d'ouvrir le micro."'''),
 ],
 "Whisper.kt": [
  (r'''"couldn't load ${m.label}"''', r'''"chargement impossible de ${m.label}"'''),
  (r'''"download failed (${r.code})"''', r'''"échec du téléchargement (${r.code})"'''),
  (r'''"couldn't save ${m.label}"''', r'''"enregistrement impossible de ${m.label}"'''),
  (r'''"last: %.1f s to transcribe %.1f s of speech"''', r'''"dernier : %.1f s pour transcrire %.1f s de parole"'''),
 ],
 "Auth.kt": [
  (r'''Exception("Not signed in to Home Assistant")''', r'''Exception("Non connecté à Home Assistant")'''),
  (r'''"HA refused the token request (${resp.code}): $text"''', r'''"Home Assistant a refusé la demande de jeton (${resp.code}) : $text"'''),
  (r'''"HA token request failed (${resp.code})"''', r'''"La demande de jeton à Home Assistant a échoué (${resp.code})"'''),
 ],
 "Ha.kt": [
  (r'''"Home Assistant rejected the sign-in. Open the Assist app to sign in again."''', r'''"Home Assistant a refusé la connexion. Ouvre l'application Assist pour te reconnecter."'''),
  (r'''"Home Assistant rejected the sign-in"''', r'''"Home Assistant a refusé la connexion"'''),
  (r'''"Pipeline failed to start"''', r'''"Le pipeline n'a pas pu démarrer"'''),
  (r'''"Something went wrong"''', r'''"Une erreur est survenue"'''),
  (r'''"speech to text failed to start"''', r'''"la transcription vocale n'a pas pu démarrer"'''),
  (r'''"no audio handler"''', r'''"aucun gestionnaire audio"'''),
  (r'''"speech to text failed"''', r'''"la transcription vocale a échoué"'''),
  (r'''"no transcript"''', r'''"aucune transcription"'''),
  (r'''"no reply voice set up"''', r'''"aucune voix de réponse configurée"'''),
 ],
 "EdgeTab.kt": [
  (r'''Done. Tap to see it''', r'''Terminé. Touche pour voir'''),
  (r'''} is working. Tap to open''', r'''} travaille. Touche pour ouvrir'''),
  (r'''} answered. Tap to open''', r'''} a répondu. Touche pour ouvrir'''),
  (r'''Drop here to close''', r'''Dépose ici pour fermer'''),
 ],
 "App.kt": [
  (r'''"Recent conversation"''', r'''"Conversation récente"'''),
  (r'''"Tap to go back to the last conversation"''', r'''"Touche pour revenir à la dernière conversation"'''),
  (r'''"Answers that took a while"''', r'''"Réponses qui ont pris du temps"'''),
  (r'''"When a slow answer arrives after you left the panel"''', r'''"Quand une réponse lente arrive après ta sortie du panneau"'''),
 ],
 "MainActivity.kt": [
  (r'''"Signed in to Home Assistant"''', r'''"Connecté à Home Assistant"'''),
  (r'''"Allow Assist to install updates, then tap the update again."''', r'''"Autorise Assist à installer des mises à jour, puis touche à nouveau la mise à jour."'''),
  (r'''"Long-press the power button to talk to your Home Assistant voice assistant over any app."''', r'''"Appuie longuement sur le bouton latéral pour parler à ton assistant vocal Home Assistant, par-dessus n'importe quelle application."'''),
  (r'''"Address from anywhere"''', r'''"Adresse depuis n'importe où"'''),
  (r'''"Address at home (optional, tried first)"''', r'''"Adresse à la maison (facultative, essayée en premier)"'''),
  (r'''Step("Sign in to Home Assistant"''', r'''Step("Se connecter à Home Assistant"'''),
  (r'''Text("Sign out")''', r'''Text("Se déconnecter")'''),
  (r'''Text("Sign in")''', r'''Text("Se connecter")'''),
  (r'''"Assistant's name"''', r'''"Nom de l'assistant"'''),
  (r'''"Your name (for the greeting)"''', r'''"Ton prénom (pour l'accueil)"'''),
  (r'''"Microphone and notifications"''', r'''"Micro et notifications"'''),
  (r'''Text("Allow")''', r'''Text("Autoriser")'''),
  (r'''"Contacts (directions to people)"''', r'''"Contacts (itinéraires vers des personnes)"'''),
  (r'''"Default digital assistant"''', r'''"Assistant numérique par défaut"'''),
  (r'''Text(if (isAssistant) "Change" else "Set")''', r'''Text(if (isAssistant) "Modifier" else "Définir")'''),
  (r'''"In that screen pick \"Digital assistant app\", then Assist. On Samsung also check Settings > Advanced features > Side button: Press and hold = Wake Digital assistant."''', r'''"Dans cet écran, choisis « Application d'assistance numérique », puis Assist. Sur Samsung, vérifie aussi Paramètres > Fonctions avancées > Touche latérale : Appui prolongé = Réveiller l'assistant numérique (les libellés varient selon la version)."'''),
  (r'''"Chime and buzz when listening"''', r'''"Son et vibration à l'écoute"'''),
  (r'''"Talk over a spoken reply to interrupt it"''', r'''"Parler par-dessus une réponse vocale pour l'interrompre"'''),
  (r'''"Questions about \"this\" or \"this page\" send the screen's text along. That needs "''', r'''"Les questions sur « ceci » ou « cette page » envoient le texte de l'écran. Cela nécessite "'''),
  (r'''"Settings > Apps > Default apps > Digital assistant app > Use text from screen."''', r'''"Paramètres > Applications > Applications par défaut > Application d'assistance numérique > Utiliser le texte à l'écran."'''),
  (r'''"Version ${packageManager''', r'''"Version ${packageManager'''),
  (r'''"checking…"''', r'''"vérification…"'''),
  (r'''"couldn't reach GitHub"''', r'''"GitHub injoignable"'''),
  (r'''"up to date"''', r'''"à jour"'''),
  (r'''"${a.versionName} available"''', r'''"${a.versionName} disponible"'''),
  (r'''Text("Check for update")''', r'''Text("Rechercher une mise à jour")'''),
  (r'''Text("Try it here")''', r'''Text("Essayer ici")'''),
  (r'''Text("Speech recognition"''', r'''Text("Reconnaissance vocale"'''),
  (r'''"Live words, fastest. ${Speech.recognizerLabel(this@MainActivity)}"''', r'''"Mots en direct, le plus rapide. ${Speech.recognizerLabel(this@MainActivity)}"'''),
  (r'''"Most accurate. The recording goes to the pipeline's speech to text (set it to OpenAI, gpt-4o-transcribe, and put your accent and words in its prompt). Google still shows live words."''', r'''"Le plus précis. L'enregistrement part vers la transcription vocale du pipeline (par exemple Whisper en français). Google affiche toujours les mots en direct."'''),
  (r'''"On the phone, more accurate. "''', r'''"Sur le téléphone, plus précis. "'''),
  (r'''"Downloading ${(progress[m]!! * 100).toInt()}%…"''', r'''"Téléchargement ${(progress[m]!! * 100).toInt()} %…"'''),
  (r'''"${m.mb} MB download, best on Wi-Fi."''', r'''"Téléchargement de ${m.mb} Mo, de préférence en Wi-Fi."'''),
  (r'''"Download failed: ${it.message}"''', r'''"Échec du téléchargement : ${it.message}"'''),
  (r'''"Words Whisper should know"''', r'''"Mots que Whisper doit connaître"'''),
  (r'''"Names, places, brands"''', r'''"Noms, lieux, marques"'''),
  (r'''"Couldn't list pipelines: ${it.message}"''', r'''"Impossible de lister les pipelines : ${it.message}"'''),
  (r'''Text("Voice assistant"''', r'''Text("Assistant vocal"'''),
  (r'''"Loading…"''', r'''"Chargement…"'''),
  (r'''"Finding Home Assistant…"''', r'''"Recherche de Home Assistant…"'''),
  (r'''"Sign-in was cancelled"''', r'''"Connexion annulée"'''),
  (r'''"Sign-in failed: ${it.message}"''', r'''"Échec de la connexion : ${it.message}"'''),
 ],
}
for name, pairs in JOBS.items():
    p = D / name
    if not p.exists():
        print(f"[fichier absent] {name}"); continue
    t = p.read_text(encoding="utf-8")
    for old, new in pairs:
        n = t.count(old)
        if n and old != new:
            t = t.replace(old, new); print(f"[ok x{n}] {name}: {old[:60]}")
        elif not n:
            print(f"[absent] {name}: {old[:60]}")
    p.write_text(t, encoding="utf-8")
