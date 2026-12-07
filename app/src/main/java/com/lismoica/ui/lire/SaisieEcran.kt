package com.lismoica.ui.lire

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lismoica.lecture.numeroSaisi
import com.lismoica.ui.composants.GrosBouton

/**
 * Saisie manuelle du DIN/NPN : repli si la caméra n'arrive pas à lire
 * (faible lumière, étiquette abîmée) ou pour un proche aidant.
 */
@Composable
fun SaisieEcran(
    viewModel: LireViewModel,
    onContinuer: () -> Unit,
    onRetour: () -> Unit,
    modifier: Modifier = Modifier
) {
    var saisie by rememberSaveable { mutableStateOf("") }
    val numero = numeroSaisi(saisie)

    fun continuer() {
        if (numero != null) {
            viewModel.saisirNumero(numero)
            onContinuer()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Taper le numéro",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = "Les 8 chiffres écrits après « DIN » ou « NPN » sur l'emballage.",
            style = MaterialTheme.typography.bodyLarge
        )
        OutlinedTextField(
            value = saisie,
            onValueChange = { nouveau -> saisie = nouveau.filter { it in '0'..'9' }.take(8) },
            label = { Text("Numéro DIN ou NPN") },
            supportingText = { Text("${saisie.length} / 8 chiffres") },
            textStyle = MaterialTheme.typography.headlineMedium,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { continuer() }),
            modifier = Modifier.fillMaxWidth()
        )
        GrosBouton(texte = "Continuer", onClick = { continuer() }, enabled = numero != null)
        GrosBouton(texte = "Retour", onClick = onRetour)
    }
}