package com.lismoica.ui.historique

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
import com.lismoica.ui.composants.CarteLecture
import com.lismoica.ui.composants.GrosBouton
import com.lismoica.ui.composants.ListeAccessible
import com.lismoica.voix.rememberLecteurVocal

/**
 * Historique des lectures enregistrées, la plus récente en premier.
 * Toucher une carte relit à voix haute ce que l'app avait dit.
 */
@Composable
fun HistoriqueEcran(
    onRetour: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val application = LocalContext.current.applicationContext as LisMoiApplication
    val viewModel: HistoriqueViewModel = viewModel(
        factory = HistoriqueViewModel.Factory(application.container.repository),
    )
    val uiState by viewModel.uiState.collectAsState()
    val lecteur = rememberLecteurVocal()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(text = "Historique", style = MaterialTheme.typography.headlineLarge)
        Text(
            text = "Touchez une lecture pour l'entendre à nouveau.",
            style = MaterialTheme.typography.bodyLarge,
        )

        ListeAccessible(
            elements = uiState.elements,
            messageVide = if (uiState.chargement) "" else "Aucune lecture pour l'instant.",
            modifier = Modifier.weight(1f),
            cle = { element -> element.id },
        ) { element ->
            CarteLecture(
                titre = element.titre,
                date = element.date,
                favori = false,
                onClick = { lecteur.lire(element.texteVoix) },
            )
        }

        GrosBouton(texte = "Retour", onClick = onRetour)
    }
}