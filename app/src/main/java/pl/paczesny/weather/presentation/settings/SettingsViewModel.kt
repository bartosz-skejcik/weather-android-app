package pl.paczesny.weather.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import pl.paczesny.weather.domain.language.Language
import pl.paczesny.weather.domain.language.use_case.LanguageUseCases
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val languageUseCases: LanguageUseCases
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        getLanguage()
    }

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.OnLanguageChange -> {
                setLanguage(event.language)
            }
        }
    }

    private fun getLanguage() {
        languageUseCases.getLanguage()
            .onEach { language ->
                _state.value = _state.value.copy(
                    selectedLanguage = language
                )
            }
            .launchIn(viewModelScope)
    }

    private fun setLanguage(language: Language) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            try {
                languageUseCases.setLanguage(language)
                _state.value = _state.value.copy(
                    selectedLanguage = language,
                    isLoading = false
                )
            } catch (_: Exception) {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }
}
