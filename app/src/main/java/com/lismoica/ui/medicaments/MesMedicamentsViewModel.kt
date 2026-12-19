package com.lismoica.ui.medicaments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lismoica.data.local.Medicament
import com.lismoica.data.repository.LisMoiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * État d'interface de l'écran « Mes médicaments » : liste des médicaments et indicateur de chargement.
 */
data class MesMedicamentsUiState(
    val medicaments: List<Medicament> = emptyList(),
    val chargement: Boolean = true,
)

/**
 * ViewModel de l'écran « Mes médicaments ». Il collecte la liste des médicaments du Repository
 * et l'expose comme [StateFlow] ; il ne modifie pas les données.
 */
class MesMedicamentsViewModel(
    private val repository: LisMoiRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MesMedicamentsUiState())
    val uiState: StateFlow<MesMedicamentsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.medicaments().collect { medicaments ->
                _uiState.update { etat ->
                    etat.copy(medicaments = medicaments, chargement = false)
                }
            }
        }
    }

    /**
     * Fabrique du ViewModel, fournie par le conteneur d'application qui injecte le Repository.
     */
    class Factory(
        private val repository: LisMoiRepository,
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(MesMedicamentsViewModel::class.java))
            return MesMedicamentsViewModel(repository) as T
        }
    }
}
