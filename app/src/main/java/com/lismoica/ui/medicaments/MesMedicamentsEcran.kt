package com.lismoica.ui.medicaments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lismoica.LisMoiApplication
import com.lismoica.ui.composants.CarteMedicament
import com.lismoica.ui.composants.GrosBouton
import com.lismoica.ui.composants.ListeAccessible

/**
 * Liste des médicaments enregistrés localement.
 * La connexion au Repository passe par [LisMoiApplication.container] ;
 * l'écran ne construit pas lui-même la base de données ou l'API.
 */
@Composable
fun MesMedicamentsEcran(
    onRetour: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val application = LocalContext.current.applicationContext as LisMoiApplication
    val viewModel: MesMedicamentsViewModel = viewModel(
        factory = MesMedicamentsViewModel.Factory(application.container.repository),
    )
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(
            text = "Mes médicaments",
            style = MaterialTheme.typography.headlineLarge,
        )

        ListeAccessible(
            elements = uiState.medicaments,
            messageVide = "Aucun médicament enregistré pour l'instant.",
            modifier = Modifier.weight(1f),
            cle = { medicament -> medicament.id },
        ) { medicament ->
            CarteMedicament(
                nom = medicament.nomAffiche,
                posologie = medicament.posologie,
                onClick = {},
            )
        }

        GrosBouton(texte = "Retour", onClick = onRetour)
    }
}
