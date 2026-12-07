package com.lismoica.ui.lire

import android.util.Log
import androidx.lifecycle.ViewModel
import com.lismoica.camera.DetecteurObscurite
import com.lismoica.lecture.VoteurNumeros
import com.lismoica.lecture.extraireNumeros
import com.lismoica.lecture.preparerPourVoix
import com.lismoica.model.NumeroTrouve
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** État de la lecture, partagé entre Lire, Saisie et Confirmation. */
data class EtatLecture(
    val numeroConfirme: NumeroTrouve? = null,
    // Fragments lus en tournant le pot ; servira à la concordance dans identifier()
    val texteLu: String = "",
    // true si le numéro a été tapé à la main : pas de texte lu, donc pas de concordance possible
    val saisieManuelle: Boolean = false
)

/**
 * Reçoit le texte lu par la caméra, vote sur le numéro et garde le texte lu.
 * Gère aussi la lampe (automatique s'il fait sombre, ou au bouton).
 * Portée : l'activité (créé dans NavGraph), pour être partagé avec Confirmation.
 */
class LireViewModel : ViewModel() {

    private val voteur = VoteurNumeros()
    private val fragments = ArrayDeque<String>()

    private val _etat = MutableStateFlow(EtatLecture())
    val etat: StateFlow<EtatLecture> = _etat.asStateFlow()

    // Lampe : allumée automatiquement s'il fait sombre, sauf si l'utilisateur a choisi lui-même
    private val detecteur = DetecteurObscurite()
    @Volatile private var lampeManuelle = false
    private var compteurImages = 0
    private val _lampeAllumee = MutableStateFlow(false)
    val lampeAllumee: StateFlow<Boolean> = _lampeAllumee.asStateFlow()

    fun surTexteLu(texte: String) {
        if (_etat.value.numeroConfirme != null) return // numéro déjà confirmé : on ne change plus
        if (texte.isNotBlank()) {
            fragments.addLast(texte)
            if (fragments.size > MAX_FRAGMENTS) fragments.removeFirst()
        }
        voteur.ajouter(extraireNumeros(texte))
        val numero = voteur.numeroConfirme() ?: return
        _etat.value = EtatLecture(numero, fragments.joinToString("\n"))
    }

    /** Appelée à chaque image, sur le fil de l'analyse (pas le fil principal). */
    fun surLuminosite(luminosite: Double) {
        if (lampeManuelle || _lampeAllumee.value) return
        if (detecteur.ajouter(luminosite)) _lampeAllumee.value = true
    }

    /** Bouton de la lampe : à partir de là, l'utilisateur décide. */
    fun basculerLampe() {
        lampeManuelle = true
        _lampeAllumee.value = !_lampeAllumee.value
    }

    /** En quittant l'écran Lire : la caméra s'arrête, la lampe aussi. */
    fun eteindreLampe() {
        lampeManuelle = false
        detecteur.reinitialiser()
        _lampeAllumee.value = false
    }

    /** Numéro tapé à la main (écran Saisie). */
    fun saisirNumero(numero: NumeroTrouve) {
        voteur.reinitialiser()
        fragments.clear()
        _etat.value = EtatLecture(numeroConfirme = numero, saisieManuelle = true)
    }

    /** Texte que la voix doit dire, déjà préparé (DIN chiffre par chiffre). */
    fun texteAPrononcer(): String {
        val numero = _etat.value.numeroConfirme ?: return "Aucun numéro lu."
        return preparerPourVoix("Numéro trouvé. ${numero.type} ${numero.numero}.", "fr")
    }

    fun relire() {
        voteur.reinitialiser()
        fragments.clear()
        _etat.value = EtatLecture()
    }

    private companion object {
        const val MAX_FRAGMENTS = 10
    }
}