package com.lismoica.ui.lire

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lismoica.ui.composants.GrosBouton
import com.lismoica.voix.rememberLecteurVocal
import com.lismoica.voix.talkBackActif
import kotlinx.coroutines.delay

private const val CONSIGNE = "Approchez le pot de la caméra et tournez-le lentement."
private const val RAPPEL =
    "Je cherche encore le numéro. Tournez le pot lentement, ou appuyez sur Taper le numéro."
private const val CAMERA_REFUSEE =
    "La caméra n'est pas autorisée. Appuyez sur Autoriser la caméra, ou sur Taper le numéro."
private const val CAMERA_BLOQUEE =
    "La caméra est bloquée. Appuyez sur Ouvrir les réglages, puis autorisez l'appareil photo. " +
            "Vous pouvez aussi taper le numéro."
private const val DELAI_RAPPEL_MS = 20_000L

/**
 * Écran Lire : aperçu caméra et recherche du DIN/NPN (vote et lampe dans LireViewModel).
 * Guidage vocal pour les personnes qui voient mal (désactivé si TalkBack est actif).
 * Permission caméra : après deux refus, Android ne la redemande plus ;
 * le bouton ouvre alors les réglages de l'app.
 */
@Composable
fun LireEcran(
    viewModel: LireViewModel,
    onNumeroTrouve: () -> Unit,
    onSaisieManuelle: () -> Unit,
    onRetour: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // --- Permission caméra ---
    var permissionAccordee by remember { mutableStateOf(cameraAutorisee(context)) }
    var reponseRecue by remember { mutableStateOf(false) }   // l'utilisateur a répondu au moins une fois
    var refusDefinitif by remember { mutableStateOf(false) } // Android ne redemandera plus

    val demanderPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { accordee ->
        permissionAccordee = accordee
        if (!accordee) {
            reponseRecue = true
            // false après un refus = refus définitif (deux refus, ou « Ne plus demander »)
            val activite = context.trouverActivite()
            refusDefinitif = activite != null &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(activite, Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(Unit) {
        if (!permissionAccordee) demanderPermission.launch(Manifest.permission.CAMERA)
    }

    // Au retour des réglages : on revérifie la permission
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissionAccordee = cameraAutorisee(context)
    }

    val etat by viewModel.etat.collectAsStateWithLifecycle()
    val lampeAllumee by viewModel.lampeAllumee.collectAsStateWithLifecycle()
    val numero = etat.numeroConfirme

    // En quittant l'écran, la caméra s'arrête : on remet la lampe à zéro
    DisposableEffect(Unit) {
        onDispose { viewModel.eteindreLampe() }
    }

    // --- Guidage vocal ---
    val lecteur = rememberLecteurVocal()
    val guidageVocal = remember { !talkBackActif(context) }

    // Caméra autorisée : consigne à l'arrivée (et après « Relire »), rappel toutes les 20 s,
    // annonce du numéro trouvé. Caméra refusée : explication.
    LaunchedEffect(numero, permissionAccordee, reponseRecue, refusDefinitif) {
        if (!guidageVocal) return@LaunchedEffect
        if (!permissionAccordee) {
            if (reponseRecue) lecteur.lire(if (refusDefinitif) CAMERA_BLOQUEE else CAMERA_REFUSEE)
            return@LaunchedEffect
        }
        if (numero != null) {
            lecteur.lire("Numéro trouvé. Tournez le pot pour que je lise le nom, puis appuyez sur Continuer.")
        } else {
            lecteur.lire(CONSIGNE)
            while (true) {
                delay(DELAI_RAPPEL_MS) // annulé dès qu'un numéro est trouvé ou qu'on quitte l'écran
                lecteur.lire(RAPPEL)
            }
        }
    }

    // Annonce de la lampe (pas au premier affichage de l'écran)
    var premierEtatLampe by remember { mutableStateOf(true) }
    LaunchedEffect(lampeAllumee) {
        if (premierEtatLampe) {
            premierEtatLampe = false
            return@LaunchedEffect
        }
        if (guidageVocal) {
            lecteur.lire(if (lampeAllumee) "Lampe allumée." else "Lampe éteinte.", aLaSuite = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (permissionAccordee) {
            ApercuCamera(
                lampeAllumee = lampeAllumee,
                surTexteLu = { texte -> viewModel.surTexteLu(texte) },
                surLuminosite = { luminosite -> viewModel.surLuminosite(luminosite) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            Text(
                text = if (refusDefinitif) {
                    "La caméra est bloquée. Dans les réglages, touchez Autorisations, " +
                            "puis Appareil photo, puis Autoriser."
                } else {
                    "Lis-moi ça a besoin de la caméra pour lire l'étiquette."
                },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            if (refusDefinitif) {
                GrosBouton(texte = "Ouvrir les réglages", onClick = { ouvrirReglagesApp(context) })
            } else {
                GrosBouton(
                    texte = "Autoriser la caméra",
                    onClick = { demanderPermission.launch(Manifest.permission.CAMERA) }
                )
            }
        }

        Text(
            text = if (numero == null) "Approchez le pot et tournez-le lentement."
            else "${numero.type} ${numero.numero}",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite } // TalkBack l'annonce
        )

        if (numero != null) {
            GrosBouton(texte = "Continuer", onClick = onNumeroTrouve)
            GrosBouton(texte = "Relire", onClick = { viewModel.relire() })
        } else {
            if (permissionAccordee) {
                GrosBouton(
                    texte = if (lampeAllumee) "Éteindre la lampe" else "Allumer la lampe",
                    onClick = { viewModel.basculerLampe() }
                )
            }
            GrosBouton(texte = "Taper le numéro", onClick = onSaisieManuelle)
        }
        GrosBouton(texte = "Retour", onClick = onRetour)
    }
}

private fun cameraAutorisee(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED

/** Ouvre la page « Infos sur l'application » de Lis-moi ça dans les réglages. */
private fun ouvrirReglagesApp(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    )
    context.startActivity(intent)
}

/** Retrouve l'activité derrière le contexte Compose (nécessaire pour shouldShowRequestPermissionRationale). */
private fun Context.trouverActivite(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}