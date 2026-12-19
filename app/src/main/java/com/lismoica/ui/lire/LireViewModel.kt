package com.lismoica.ui.lire

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lismoica.camera.DetecteurObscurite
import com.lismoica.data.local.Prise
import com.lismoica.data.repository.LisMoiRepository
import com.lismoica.data.repository.ResultatIdentification
import com.lismoica.lecture.MemoireTexte
import com.lismoica.lecture.VoteurNumeros
import com.lismoica.lecture.extraireNumeros
import com.lismoica.lecture.preparerPourVoix
import com.lismoica.model.NumeroTrouve
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Étapes de l'enregistrement dans « Mes médicaments ». */
enum class EtatEnregistrement { AUCUN, EN_COURS, FAIT, ECHEC }

/** État de la lecture, partagé entre Lire, Saisie et Confirmation. */
data class EtatLecture(
    val numeroConfirme: NumeroTrouve? = null,
    // Lignes lues en tournant le pot ; passées à identifier() pour la concordance
    val texteLu: String = "",
    // true si le numéro a été tapé à la main : texteLu vide, pas de concordance
    val saisieManuelle: Boolean = false,
    // null tant que Santé Canada n'a pas répondu
    val identification: ResultatIdentification? = null,
    val enregistrement: EtatEnregistrement = EtatEnregistrement.AUCUN,
    // Prise déjà enregistrée pour ce médicament dans la période en cours (alerte de double dose)
    val priseDejaFaite: Prise? = null,
    // Bouton « Pris » : même cycle que l'enregistrement
    val prise: EtatEnregistrement = EtatEnregistrement.AUCUN,
    val datePrise: Long? = null,
    // Dernière annonce d'une action (enregistrement ou prise) : c'est elle que la voix dit
    val annonce: String? = null,
)

/**
 * Reçoit le texte lu par la caméra, vote sur le numéro, puis l'identifie avec le Repository.
 * Gère aussi la lampe (automatique s'il fait sombre, ou au bouton) et l'enregistrement.
 * Portée : l'activité (créé dans NavGraph), pour être partagé par Lire, Saisie et Confirmation.
 */
class LireViewModel(
    private val repository: LisMoiRepository,
) : ViewModel() {

    private val voteur = VoteurNumeros()
    private val memoire = MemoireTexte()
    private var travailIdentification: Job? = null

    private val _etat = MutableStateFlow(EtatLecture())
    val etat: StateFlow<EtatLecture> = _etat.asStateFlow()

    // Lampe : allumée automatiquement s'il fait sombre, sauf si l'utilisateur a choisi lui-même
    private val detecteur = DetecteurObscurite()
    @Volatile private var lampeManuelle = false
    private val _lampeAllumee = MutableStateFlow(false)
    val lampeAllumee: StateFlow<Boolean> = _lampeAllumee.asStateFlow()

    fun surTexteLu(texte: String) {
        // On garde tout le texte lu, même après le numéro : sur un pot de pharmacie,
        // le nom est souvent sur une autre face que le DIN.
        memoire.ajouter(texte)
        if (_etat.value.numeroConfirme != null) return // numéro déjà confirmé : le vote s'arrête
        voteur.ajouter(extraireNumeros(texte))
        val numero = voteur.numeroConfirme() ?: return
        _etat.value = EtatLecture(numero, memoire.texte())
    }

    /** Bouton « Continuer » de l'écran Lire : identifie avec tout le texte lu jusque-là. */
    fun continuer() {
        val numero = _etat.value.numeroConfirme ?: return
        _etat.value = EtatLecture(numero, memoire.texte())
        lancerIdentification()
    }

    /** Numéro tapé à la main (écran Saisie). */
    fun saisirNumero(numero: NumeroTrouve) {
        voteur.reinitialiser()
        memoire.vider()
        _etat.value = EtatLecture(numeroConfirme = numero, saisieManuelle = true)
        lancerIdentification()
    }

    /** Après « Pas de connexion » ou « Santé Canada ne répond pas ». */
    fun reessayer() = lancerIdentification()

    private fun lancerIdentification() {
        val etat = _etat.value
        val numero = etat.numeroConfirme ?: return
        travailIdentification?.cancel()
        _etat.update {
            it.copy(
                identification = null,
                enregistrement = EtatEnregistrement.AUCUN,
                priseDejaFaite = null,
                prise = EtatEnregistrement.AUCUN,
                datePrise = null,
                annonce = null,
            )
        }
        travailIdentification = viewModelScope.launch {
            val resultat = repository.identifier(numero, etat.texteLu)
            // Alerte de double dose : vérifiée avant de parler, pour être dite en premier
            val priseDejaFaite = (resultat as? ResultatIdentification.Identifie)?.let { identifie ->
                chercherPriseDejaFaite(identifie)
            }
            // Ignorer une réponse arrivée après « Relire »
            _etat.update {
                if (it.numeroConfirme == numero) it.copy(identification = resultat, priseDejaFaite = priseDejaFaite)
                else it
            }
        }
    }

    /** Une erreur de lecture de la base ne doit pas bloquer l'identification : pas d'alerte, c'est tout. */
    private suspend fun chercherPriseDejaFaite(identifie: ResultatIdentification.Identifie): Prise? =
        try {
            repository.dernierePrise(identifie.medicament, debutPeriode(System.currentTimeMillis()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    /** Bouton « Pris » : enregistre une prise maintenant (le médicament est créé s'il n'existe pas). */
    fun marquerPris() {
        val etat = _etat.value
        val identifie = etat.identification as? ResultatIdentification.Identifie ?: return
        if (etat.prise == EtatEnregistrement.EN_COURS || etat.prise == EtatEnregistrement.FAIT) return
        val maintenant = System.currentTimeMillis()
        _etat.update { it.copy(prise = EtatEnregistrement.EN_COURS) }
        viewModelScope.launch {
            val reussi = try {
                repository.enregistrerPrise(identifie.medicament, maintenant)
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
            _etat.update {
                if (reussi) {
                    it.copy(
                        prise = EtatEnregistrement.FAIT,
                        datePrise = maintenant,
                        annonce = messagePriseEnregistree(maintenant).voix,
                    )
                } else {
                    it.copy(prise = EtatEnregistrement.ECHEC, annonce = "La prise n'a pas été enregistrée. Réessayez.")
                }
            }
        }
    }

    /** Bouton « Oui, l'enregistrer » : médicament + lecture dans Room. */
    fun enregistrer() {
        val etat = _etat.value
        val numero = etat.numeroConfirme ?: return
        val identifie = etat.identification as? ResultatIdentification.Identifie ?: return
        if (etat.enregistrement == EtatEnregistrement.EN_COURS || etat.enregistrement == EtatEnregistrement.FAIT) return
        // L'historique garde le résultat seul, sans l'alerte de double dose
        val texteVoix = preparerPourVoix(messageIdentification(numero, identifie).voix, "fr")
        _etat.update { it.copy(enregistrement = EtatEnregistrement.EN_COURS) }
        viewModelScope.launch {
            val reussi = try {
                repository.enregistrerResultatIdentifie(
                    identifie = identifie.medicament,
                    texteLu = etat.texteLu,
                    texteVoix = texteVoix,
                )
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
            _etat.update {
                it.copy(
                    enregistrement = if (reussi) EtatEnregistrement.FAIT else EtatEnregistrement.ECHEC,
                    annonce = if (reussi) "Médicament enregistré dans Mes médicaments."
                    else "L'enregistrement n'a pas fonctionné. Réessayez.",
                )
            }
        }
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

    /** Texte que la voix doit dire à l'étape actuelle, déjà préparé pour la voix. */
    fun texteAPrononcer(): String {
        val etat = _etat.value
        val numero = etat.numeroConfirme ?: return "Aucun numéro lu."
        // Après un bouton, la voix dit le résultat de la dernière action
        etat.annonce?.let { return preparerPourVoix(it, "fr") }
        val resultat = messageIdentification(numero, etat.identification).voix
        val alerte = alerteDoubleDose(etat)
        return preparerPourVoix(if (alerte != null) "${alerte.voix} $resultat" else resultat, "fr")
    }

    /** Alerte à afficher et à dire, ou null s'il n'y a pas de prise dans la période en cours. */
    fun alerteDoubleDose(etat: EtatLecture = _etat.value): MessagePrise? {
        val identifie = etat.identification as? ResultatIdentification.Identifie ?: return null
        val prise = etat.priseDejaFaite ?: return null
        return messageDoubleDose(nomLisible(identifie.medicament.produit.nomOfficiel), prise.date)
    }

    fun relire() {
        travailIdentification?.cancel()
        voteur.reinitialiser()
        memoire.vider()
        _etat.value = EtatLecture()
    }

    /** Fabrique : le Repository vient de AppContainer (injection manuelle). */
    class Factory(
        private val repository: LisMoiRepository,
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(LireViewModel::class.java))
            return LireViewModel(repository) as T
        }
    }
}