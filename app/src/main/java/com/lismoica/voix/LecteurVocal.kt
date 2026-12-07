package com.lismoica.voix

import android.content.Context
import android.speech.tts.TextToSpeech
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Lit un texte à voix haute avec TextToSpeech.
 * Le texte doit déjà être préparé par preparerPourVoix() (nombres en lettres, unités…).
 * Une lecture demandée avant que le moteur soit prêt est gardée et lue dès qu'il l'est.
 */
class LecteurVocal(context: Context) : TextToSpeech.OnInitListener {

    private var pret = false
    private var enAttente: Pair<String, String>? = null
    private val tts = TextToSpeech(context.applicationContext, this)

    override fun onInit(statut: Int) {
        if (statut != TextToSpeech.SUCCESS) return
        pret = true
        tts.setSpeechRate(VITESSE)
        enAttente?.let { (texte, langue) -> lire(texte, langue) }
        enAttente = null
    }

    /**
     * [aLaSuite] = true : attend la fin de la phrase en cours (ex. « Lampe allumée »).
     * Sinon, coupe la phrase en cours (ex. « Numéro trouvé », plus important).
     */
    fun lire(texte: String, langue: String = "fr", aLaSuite: Boolean = false) {
        if (!pret) {
            enAttente = texte to langue
            return
        }
        choisirLangue(langue)
        val mode = if (aLaSuite) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH
        tts.speak(texte, mode, null, ID_LECTURE)
    }

    // Français canadien si la voix existe sur le téléphone, sinon français ; idem pour l'anglais
    private fun choisirLangue(langue: String) {
        val (prefere, secours) =
            if (langue == "en") Locale.CANADA to Locale.ENGLISH
            else Locale.CANADA_FRENCH to Locale.FRENCH
        val resultat = tts.setLanguage(prefere)
        if (resultat == TextToSpeech.LANG_MISSING_DATA || resultat == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(secours)
        }
    }

    fun arreter() {
        tts.stop()
    }

    fun fermer() {
        tts.stop()
        tts.shutdown()
    }

    private companion object {
        const val VITESSE = 0.85f // un peu plus lent que la normale, pour les aînés
        const val ID_LECTURE = "lismoica-lecture"
    }
}

/** Crée un LecteurVocal pour un écran et le ferme quand on quitte l'écran. */
@Composable
fun rememberLecteurVocal(): LecteurVocal {
    val context = LocalContext.current
    val lecteur = remember { LecteurVocal(context) }
    DisposableEffect(lecteur) {
        onDispose { lecteur.fermer() }
    }
    return lecteur
}

/** true si TalkBack (lecteur d'écran) est actif : il annonce déjà l'écran, on ne parle pas en double. */
fun talkBackActif(context: Context): Boolean =
    context.getSystemService(AccessibilityManager::class.java)?.isTouchExplorationEnabled == true