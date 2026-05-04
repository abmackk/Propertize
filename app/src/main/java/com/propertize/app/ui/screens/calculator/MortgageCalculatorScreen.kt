package com.propertize.app.ui.screens.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MortgageCalculatorScreen(
    onBackClick: () -> Unit,
    initialPrice: Long = 0
) {
    var propertyPrice by remember { mutableStateOf(if (initialPrice > 0) initialPrice.toString() else "") }
    var downPaymentPercent by remember { mutableFloatStateOf(20f) }
    var interestRate by remember { mutableFloatStateOf(8.5f) }
    var loanYears by remember { mutableFloatStateOf(20f) }
    var showResults by remember { mutableStateOf(false) }

    val downPayment = (propertyPrice.toLongOrNull() ?: 0L) * downPaymentPercent / 100
    val loanAmount = (propertyPrice.toLongOrNull() ?: 0L) - downPayment
    val monthlyInterest = interestRate / 12 / 100
    val totalMonths = (loanYears * 12).toInt()
    val emi = if (loanAmount > 0 && monthlyInterest > 0) {
        val factor = (1 + monthlyInterest).pow(totalMonths)
        (loanAmount * monthlyInterest * factor / (factor - 1)).toLong()
    } else 0L

    val totalPayment = emi * totalMonths
    val totalInterest = totalPayment - loanAmount

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EMI Calculator") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Property Price Input
            OutlinedTextField(
                value = propertyPrice,
                onValueChange = {
                    propertyPrice = it.filter { c -> c.isDigit() }
                    showResults = false
                },
                label = { Text("Property Price (₹)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Down Payment Slider
            Text(
                text = "Down Payment: ${downPaymentPercent.toInt()}%",
                style = MaterialTheme.typography.titleMedium
            )
            Slider(
                value = downPaymentPercent,
                onValueChange = {
                    downPaymentPercent = it
                    showResults = false
                },
                valueRange = 5f..50f,
                steps = 8
            )
            Text(
                text = "₹${formatNumber(downPayment.toLong())}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            // Interest Rate Slider
            Text(
                text = "Interest Rate: ${String.format("%.1f", interestRate)}%",
                style = MaterialTheme.typography.titleMedium
            )
            Slider(
                value = interestRate,
                onValueChange = {
                    interestRate = it
                    showResults = false
                },
                valueRange = 5f..15f,
                steps = 19
            )

            // Loan Tenure Slider
            Text(
                text = "Loan Tenure: ${loanYears.toInt()} years",
                style = MaterialTheme.typography.titleMedium
            )
            Slider(
                value = loanYears,
                onValueChange = {
                    loanYears = it
                    showResults = false
                },
                valueRange = 5f..30f,
                steps = 24
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Calculate Button
            Button(
                onClick = { showResults = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = propertyPrice.isNotEmpty() && (propertyPrice.toLongOrNull() ?: 0L) > 0
            ) {
                Text("Calculate EMI")
            }

            // Results
            if (showResults) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "EMI Results",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        ResultRow("Monthly EMI", formatNumber(emi.toLong()))
                        ResultRow("Loan Amount", formatNumber(loanAmount.toLong()))
                        ResultRow("Total Interest", formatNumber(totalInterest.toLong()))
                        ResultRow("Total Payment", formatNumber(totalPayment.toLong()))
                    }
                }

                // Payment Breakdown
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val principalPercent = if (totalPayment > 0) (loanAmount.toFloat() / totalPayment * 100).toInt() else 0
                        val interestPercent = 100 - principalPercent

                        Text(
                            text = "Payment Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = "Principal: $principalPercent%")
                        Text(text = "Interest: $interestPercent%")
                    }
                }

                // Affordability Calculator
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Affordability Check",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        var monthlyIncome by remember { mutableStateOf("") }

                        OutlinedTextField(
                            value = monthlyIncome,
                            onValueChange = { monthlyIncome = it.filter { c -> c.isDigit() } },
                            label = { Text("Monthly Income (₹)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        val income = monthlyIncome.toLongOrNull() ?: 0L
                        if (income > 0) {
                            val emiToIncome = (emi.toFloat() / income * 100).toInt()
                            val isAffordable = emiToIncome <= 40

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isAffordable)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "EMI to Income: $emiToIncome%",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = if (isAffordable) "✓ Affordable" else "⚠ May be expensive",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isAffordable)
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        var monthlyExpenses by remember { mutableStateOf("") }

                        OutlinedTextField(
                            value = monthlyExpenses,
                            onValueChange = { monthlyExpenses = it.filter { c -> c.isDigit() } },
                            label = { Text("Other Monthly Expenses (₹)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val expenses = monthlyExpenses.toLongOrNull() ?: 0L
                        val savings = income - expenses - emi
                        val isPositive = savings > 0

                        Text(
                            text = "Potential Savings: ₹${formatNumber(savings.coerceAtLeast(0))}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isPositive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }

                // Amortization Summary
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Yearly Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val yearlyPayment = emi * 12

                        repeat(loanYears.toInt().coerceAtMost(10)) { year ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Year ${year + 1}")
                                Text(
                                    text = "₹${formatNumber((yearlyPayment * (year + 1)).toLong())}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "₹$value",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private fun formatNumber(number: Long): String {
    return NumberFormat.getNumberInstance(Locale.US).format(number)
}