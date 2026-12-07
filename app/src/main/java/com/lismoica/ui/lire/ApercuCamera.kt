package com.lismoica.ui.lire

import android.util.Size
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.camera.core.TorchState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Observer
import com.lismoica.camera.AnalyseurEtiquette
import java.util.concurrent.Executors

/**
 * Aperçu caméra (CameraX) + analyse de chaque image (texte et luminosité).
 * Résolution d'analyse haute : à 640×480, le dosage et l'ingrédient étaient mal lus
 * pendant les tests de faisabilité ; à 1088×1088, ils étaient bien lus.
 */
@Composable
fun ApercuCamera(
    lampeAllumee: Boolean,
    surTexteLu: (String) -> Unit,
    surLuminosite: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val surTexteLuActuel by rememberUpdatedState(surTexteLu)
    val surLuminositeActuel by rememberUpdatedState(surLuminosite)

    val controleur = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS) // la photo fixe viendra plus tard
            imageAnalysisResolutionSelector = ResolutionSelector.Builder()
                .setResolutionStrategy(
                    ResolutionStrategy(
                        Size(1920, 1080),
                        ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER
                    )
                )
                .build()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val executeur = Executors.newSingleThreadExecutor()
        val analyseur = AnalyseurEtiquette(
            surTexteLu = { texte -> surTexteLuActuel(texte) },
            surLuminosite = { luminosite -> surLuminositeActuel(luminosite) }
        )
        controleur.setImageAnalysisAnalyzer(executeur, analyseur)
        controleur.bindToLifecycle(lifecycleOwner)
        onDispose {
            controleur.clearImageAnalysisAnalyzer()
            controleur.unbind()
            analyseur.fermer()
            executeur.shutdown()
        }
    }

    // Lampe : on envoie l'ordre, puis on surveille l'état RÉEL de la lampe.
    // Si la caméra n'était pas prête, l'ordre est ignoré sans erreur : on le renvoie
    // dès que l'état réel ne correspond pas à ce qu'on veut.
    val lampeVoulue by rememberUpdatedState(lampeAllumee)
    LaunchedEffect(lampeAllumee) {
        controleur.enableTorch(lampeAllumee)
    }
    DisposableEffect(lifecycleOwner) {
        val observateur = Observer<Int> { etatReel ->
            val allumeeEnVrai = etatReel == TorchState.ON
            if (allumeeEnVrai != lampeVoulue) controleur.enableTorch(lampeVoulue)
        }
        controleur.torchState.observe(lifecycleOwner, observateur)
        onDispose { controleur.torchState.removeObserver(observateur) }
    }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                // Mode compatible : l'aperçu respecte le découpage de Compose
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                controller = controleur
            }
        },
        modifier = modifier.clipToBounds()
    )
}