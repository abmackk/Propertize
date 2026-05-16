package com.propertize.app.ui.screens.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.pow

data class MortgageCalculatorUiState(
    val propertyPrice: String = "",
    val downPaymentPercent: Float = 20f,
    val interestRate: Float = 8.5f,
    val loanYears: Float = 20f,
    val showResults: Boolean = false,
    val isCalculating: Boolean = false
) {
    val downPayment: Long get() = (propertyPrice.toLongOrNull() ?: 0L) * downPaymentPercent.toLong() / 100
    val loanAmount: Long get() = (propertyPrice.toLongOrNull() ?: 0L) - downPayment
    val monthlyInterest: Double get() = (interestRate / 12 / 100).toDouble()
    val totalMonths: Int get() = (loanYears * 12).toInt()
    val emi: Long get() {
        if (loanAmount <= 0 || monthlyInterest <= 0) return 0L
        val factor = (1 + monthlyInterest).pow(totalMonths)
        return (loanAmount * monthlyInterest * factor / (factor - 1)).toLong()
    }
    val totalPayment: Long get() = emi * totalMonths
    val totalInterest: Long get() = totalPayment - loanAmount
    val principalPercent: Int get() = if (totalPayment > 0) (loanAmount.toFloat() / totalPayment * 100).toInt() else 0
    val interestPercent: Int get() = 100 - principalPercent
}

@HiltViewModel
class MortgageCalculatorViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(MortgageCalculatorUiState())
    val uiState: StateFlow<MortgageCalculatorUiState> = _uiState.asStateFlow()

    fun setInitialPrice(price: Long) {
        if (price > 0 && _uiState.value.propertyPrice.isEmpty()) {
            _uiState.value = _uiState.value.copy(propertyPrice = price.toString())
        }
    }

    fun onPropertyPriceChange(value: String) {
        _uiState.value = _uiState.value.copy(
            propertyPrice = value.filter { it.isDigit() },
            showResults = false
        )
    }

    fun onDownPaymentChange(percent: Float) {
        _uiState.value = _uiState.value.copy(
            downPaymentPercent = percent,
            showResults = false
        )
    }

    fun onInterestRateChange(rate: Float) {
        _uiState.value = _uiState.value.copy(
            interestRate = rate,
            showResults = false
        )
    }

    fun onLoanTenureChange(years: Float) {
        _uiState.value = _uiState.value.copy(
            loanYears = years,
            showResults = false
        )
    }

    fun calculateEmi() {
        _uiState.value = _uiState.value.copy(showResults = true)
    }

    fun isPriceValid(): Boolean {
        val price = _uiState.value.propertyPrice
        return price.isNotEmpty() && (price.toLongOrNull() ?: 0L) > 0
    }
}
