package com.haptiq.googlepay

sealed interface PaymentUiState {
    object NotStarted : PaymentUiState
    object Available : PaymentUiState
    data class PaymentCompleted(val payerName: String) : PaymentUiState
    data class Error(val code: Int, val message: String? = null) : PaymentUiState
}

