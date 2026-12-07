package com.lismoica.ui.lire

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import com.lismoica.data.repository.ResultatIdentification
import com.lismoica.ui.composants.GrosBouton
import com.lismoica.voix.rememberLecteurVocal

/**
 * Confirmation : identifie le médicament avec Santé Canada, l'affiche et le lit à voix haute,
 * puis l'enregistre dans « Mes médicaments » si l'utilisateur le confirme.
 */
@Composable
fun ConfirmationEcran(
    viewModel: LireViewModel,
    onRelire: () -> Unit,
    onAccueil: () -> Unit,
    onMesMedicaments: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    val numero = etat.numeroConfirme
    val lecteur = rememberLecteurVocal()

    // Lecture automatique à chaque étape : recherche, résultat, enregistrement
    val texteVoix = viewModel.texteAPrononcer()
    LaunchedEffect(texteVoix) {
        if (numero != null) lecteur.lire(texteVoix)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        if (numero == null) {
            Text(
                text = "Aucun numéro lu. Recommencez la lecture.",
                style = MaterialTheme.typography.bodyLarge,
            )
        } else {
            val identification = etat.identification
            val message = messageIdentification(numero, identification)

            Text(
                text = message.titre,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.semantics { heading() },
            )
            if (identification == null) CircularProgressIndicator()
            message.lignes.forEach { ligne ->
                Text(text = ligne, style = MaterialTheme.typography.bodyLarge)
            }

            when {
                etat.enregistrement == EtatEnregistrement.FAIT -> {
                    Text(
                        text = "✓ Enregistré dans Mes médicaments",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    GrosBouton(texte = "Voir mes médicaments", onClick = onMesMedicaments)
                }

                identification is ResultatIdentification.Identifie -> {
                    if (etat.enregistrement == EtatEnregistrement.ECHEC) {
                        Text(
                            text = "L'enregistrement n'a pas fonctionné. Réessayez.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    GrosBouton(
                        texte = if (etat.enregistrement == EtatEnregistrement.EN_COURS) "Enregistrement…"
                        else "Oui, l'enregistrer",
                        onClick = { viewModel.enregistrer() },
                        enabled = etat.enregistrement != EtatEnregistrement.EN_COURS,
                    )
                }

                identification is ResultatIdentification.HorsLigneSansCache ||
                    identification is ResultatIdentification.ErreurReseau -> {
                    GrosBouton(texte = "Réessayer", onClick = { viewModel.reessayer() })
                }
            }

            GrosBouton(
                texte = "Écouter encore",
                onClick = { lecteur.lire(viewModel.texteAPrononcer()) },
            )
        }
        GrosBouton(texte = "Relire", onClick = onRelire)
        GrosBouton(texte = "Accueil", onClick = onAccueil)
    }
}
