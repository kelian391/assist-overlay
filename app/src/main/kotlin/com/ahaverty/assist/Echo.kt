package com.ahaverty.assist

/**
 * Distinguer l'utilisateur qui parle par-dessus une réponse de la voix de la réponse elle-même qui revient
 * dans le micro. Le moteur de reconnaissance entend rarement la synthèse mot pour mot : « CamAPS FX » peut
 * revenir en « cam apsfx », « 96,7 » en « quatre-vingt-seize virgule sept ». Compter seulement les mots entiers
 * prenait ces écarts pour de nouveaux mots, donc l'écho arrêtait la réponse et partait comme une question.
 * Ici, un mot entendu compte aussi comme appartenant à la réponse s'il fait partie d'un mot de la réponse
 * (ou de plusieurs collés), s'il en diffère d'une lettre, ou s'il s'agit d'un nombre dit en toutes lettres.
 */
object Echo {
    private val STARTERS = setOf(
        "stop", "stoppe", "arrête", "arrete", "arrêtez", "attends", "attendez", "annule", "annuler", "pause",
        "nova", "wait", "cancel",
    )
    private val NUMBERS = setOf(
        "zéro", "zero", "un", "une", "deux", "trois", "quatre", "cinq", "six", "sept", "huit", "neuf", "dix", "onze",
        "douze", "treize", "quatorze", "quinze", "seize", "vingt", "trente", "quarante", "cinquante", "soixante",
        "septante", "huitante", "nonante", "cent", "cents", "mille", "virgule", "point", "pour", "et",
    )

    private fun words(s: String) = s.lowercase().split(Regex("[^\\p{L}\\p{N}']+")).filter { it.length > 1 }

    /** Vrai quand [heard] (mots entendus pendant la réponse) vient de l'utilisateur, pas de [spoken] (le texte lu de la réponse). */
    fun isInterruption(heard: String, spoken: String): Boolean {
        val words = words(heard)
        if (words.isEmpty()) return false
        if (words.first() in STARTERS) return true
        val known = words(spoken).map { it.replace("'", "") }.toSet()
        val squashed = spoken.lowercase().filter { it.isLetterOrDigit() }
        val hasDigits = squashed.any { it.isDigit() }
        val unknown = words.map { it.replace("'", "") }.count { w ->
            !(w in known ||
                (w.length >= 3 && w in squashed) ||
                (hasDigits && w in NUMBERS) ||
                (w.length >= 5 && known.any { k -> nearlySame(w, k) }))
        }
        return unknown >= 2 && unknown * 2 >= words.size
    }

    /**
     * Tout ce qui a été entendu après l'arrêt de la réponse par une interruption était la voix de la réponse
     * elle-même : quelques mots d'écho peuvent passer pour l'utilisateur, la phrase entière rarement.
     * Un « stop » n'importe où reste l'utilisateur.
     */
    fun isEcho(heard: String, spoken: String): Boolean =
        words(heard).none { it in STARTERS } && !isInterruption(heard, spoken)

    /** Une lettre ajoutée, retirée ou changée (« adulte » / « adultes », « couleur » / « couleurs »). */
    private fun nearlySame(a: String, b: String): Boolean {
        if (kotlin.math.abs(a.length - b.length) > 1) return false
        var i = 0
        var j = 0
        var edits = 0
        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) { i++; j++; continue }
            if (++edits > 1) return false
            when {
                a.length > b.length -> i++
                a.length < b.length -> j++
                else -> { i++; j++ }
            }
        }
        return edits + (a.length - i) + (b.length - j) <= 1
    }
}
