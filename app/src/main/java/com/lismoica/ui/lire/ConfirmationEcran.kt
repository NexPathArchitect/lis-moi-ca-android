package com.lismoica.ui.lire

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lismoica.ui.composants.GrosBouton
import com.lismoica.voix.rememberLecteurVocal

/**
 * Confirmation du numéro lu, lu à voix haute dès l'arrivée sur l'écran.
 * Provisoire : affiche le numéro ; le nom et le dosage viendront de identifier() (Xuefeng).
 */
@Composable
fun ConfirmationEcran(
    viewModel: LireViewModel,
    onRelire: () -> Unit,
    onAccueil: () -> Unit,
    modifier: Modifier = Modifier
) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    val numero = etat.numeroConfirme
    val lecteur = rememberLecteurVocal()

    // Lecture automatique : l'aîné n'a rien à toucher
    LaunchedEffect(numero) {
        if (numero != null) lecteur.lire(viewModel.texteAPrononcer())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Numéro trouvé",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.semantics { heading() }
        )
        if (numero == null) {
            Text(
                text = "Aucun numéro lu. Recommencez la lecture.",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            Text(
                text = "${numero.type} ${numero.numero}",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Identification par Santé Canada à venir.",
                style = MaterialTheme.typography.bodyLarge
            )
            GrosBouton(
                texte = "Écouter encore",
                onClick = { lecteur.lire(viewModel.texteAPrononcer()) }
            )
        }
        GrosBouton(texte = "Relire", onClick = onRelire)
        GrosBouton(texte = "Accueil", onClick = onAccueil)
    }
}
