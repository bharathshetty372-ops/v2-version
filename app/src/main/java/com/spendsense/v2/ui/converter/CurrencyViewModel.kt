package com.spendsense.v2.ui.converter



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CurrencyUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val result: Double? = null
)

class CurrencyViewModel : ViewModel() {

    private val _state = MutableStateFlow(CurrencyUiState())
    val state: StateFlow<CurrencyUiState> = _state

    // Very simple dummy converter (e.g., 1 USD = 83 INR)
    fun convert(amount: Double, from: String, to: String) {
        viewModelScope.launch {
            _state.value = CurrencyUiState(isLoading = true)

            try {
                val rate = when {
                    from == "USD" && to == "INR" -> 83.0
                    from == "INR" && to == "USD" -> 1.0 / 83.0
                    else -> 1.0
                }

                _state.value = CurrencyUiState(
                    isLoading = false,
                    result = amount * rate
                )
            } catch (e: Exception) {
                _state.value = CurrencyUiState(
                    isLoading = false,
                    error = e.message ?: "Conversion error"
                )
            }
        }
    }
}
