package com.lismoica.ui.historique

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lismoica.data.repository.LisMoiRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HistoriqueUiState(
    val elements: List<ElementHistorique> = emptyList(),
    val chargement: Boolean = true,
)

/** Combine les lectures et les médicaments de Room : l'historique se met à jour tout seul. */
class HistoriqueViewModel(
    repository: LisMoiRepository,
) : ViewModel() {

    val uiState: StateFlow<HistoriqueUiState> =
        combine(repository.lectures(), repository.medicaments()) { lectures, medicaments ->
            HistoriqueUiState(elements = elementsHistorique(lectures, medicaments), chargement = false)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoriqueUiState(),
        )

    class Factory(
        private val repository: LisMoiRepository,
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(HistoriqueViewModel::class.java))
            return HistoriqueViewModel(repository) as T
        }
    }
}