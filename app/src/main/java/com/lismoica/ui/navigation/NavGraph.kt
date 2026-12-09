package com.lismoica.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lismoica.LisMoiApplication
import com.lismoica.ui.accueil.AccueilEcran
import com.lismoica.ui.historique.HistoriqueEcran
import com.lismoica.ui.lire.ConfirmationEcran
import com.lismoica.ui.lire.LireEcran
import com.lismoica.ui.lire.LireViewModel
import com.lismoica.ui.lire.SaisieEcran
import com.lismoica.ui.medicaments.MesMedicamentsEcran

/**
 * Navigation entre les écrans de l'app (routes : voir Routes).
 * LireViewModel est créé ici, à la portée de l'activité,
 * pour être partagé par Lire, Saisie et Confirmation.
 */
@Composable
fun NavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val application = LocalContext.current.applicationContext as LisMoiApplication
    val lireViewModel: LireViewModel = viewModel(
        factory = LireViewModel.Factory(application.container.repository),
    )

    NavHost(
        navController = navController,
        startDestination = Routes.ACCUEIL,
        modifier = modifier
    ) {
        composable(Routes.ACCUEIL) {
            AccueilEcran(
                onLire = {
                    lireViewModel.relire() // chaque nouvelle lecture repart de zéro
                    navController.navigate(Routes.LIRE)
                },
                onMesMedicaments = { navController.navigate(Routes.MEDICAMENTS) },
                onHistorique = { navController.navigate(Routes.HISTORIQUE) }
            )
        }
        composable(Routes.LIRE) {
            LireEcran(
                viewModel = lireViewModel,
                onNumeroTrouve = {
                    lireViewModel.continuer() // identifie avec tout le texte lu en tournant le pot
                    navController.navigate(Routes.CONFIRMATION)
                },
                onSaisieManuelle = { navController.navigate(Routes.SAISIE) },
                onRetour = { navController.popBackStack() }
            )
        }
        composable(Routes.SAISIE) {
            SaisieEcran(
                viewModel = lireViewModel,
                onContinuer = {
                    // Retour depuis Confirmation → écran Lire, pas la saisie
                    navController.navigate(Routes.CONFIRMATION) { popUpTo(Routes.LIRE) }
                },
                onRetour = { navController.popBackStack() }
            )
        }
        composable(Routes.CONFIRMATION) {
            ConfirmationEcran(
                viewModel = lireViewModel,
                onRelire = {
                    lireViewModel.relire()
                    navController.popBackStack() // retour à la caméra
                },
                onAccueil = { navController.popBackStack(Routes.ACCUEIL, inclusive = false) },
                onMesMedicaments = {
                    // Retour depuis Mes médicaments → Accueil
                    navController.navigate(Routes.MEDICAMENTS) { popUpTo(Routes.ACCUEIL) }
                }
            )
        }
        composable(Routes.HISTORIQUE) {
            HistoriqueEcran(onRetour = { navController.popBackStack() })
        }
        composable(Routes.MEDICAMENTS) {
            MesMedicamentsEcran(onRetour = { navController.popBackStack() })
        }
    }
}
