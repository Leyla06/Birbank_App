package com.example.birbank_app.presentation.screen.partners

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.dataOrNull
import com.example.birbank_app.domain.model.BenefitCategory
import com.example.birbank_app.domain.model.BenefitCategoryIcon
import com.example.birbank_app.domain.model.Partner
import com.example.birbank_app.domain.model.PartnersCatalog
import com.example.birbank_app.domain.usecase.ObservePartnersUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

data class PartnersUiState(
    val catalog: UiState<PartnersCatalog> = UiState.Loading,
    val query: String = "",
    val selectedCategory: BenefitCategoryIcon? = null
) {
    val chips: List<BenefitCategory>
        get() = catalog.dataOrNull?.categories.orEmpty()
            .filter { it.enabled && it.icon != BenefitCategoryIcon.OTHER }
            .distinctBy { it.icon }

    val partners: List<Partner>
        get() {
            val all = catalog.dataOrNull?.partners.orEmpty()
            val text = query.trim()
            return all.filter { partner ->
                (selectedCategory == null || selectedCategory in partner.categories) &&
                        (text.isEmpty() || partner.name.contains(text, ignoreCase = true))
            }
        }
}

@HiltViewModel
class PartnersViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observePartners: ObservePartnersUseCase
) : BaseViewModel<PartnersUiState>(
    PartnersUiState(selectedCategory = savedStateHandle.toInitialCategory())
) {
    private var loadJob: Job? = null

    init {
        load()
    }

    fun onRetry() = load()

    fun onQueryChange(query: String) {
        updateState { it.copy(query = query) }
    }

    fun onCategoryClick(icon: BenefitCategoryIcon) {
        updateState {
            it.copy(selectedCategory = if (it.selectedCategory == icon) null else icon)
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = observePartners().collectUiState(R.string.partners_load_error) {
            copy(catalog = it)
        }
    }
}

private fun SavedStateHandle.toInitialCategory(): BenefitCategoryIcon? =
    get<String>(Routes.ARG_CATEGORY)
        ?.let { name -> BenefitCategoryIcon.entries.firstOrNull { it.name == name } }
        ?.takeIf { it != BenefitCategoryIcon.OTHER }