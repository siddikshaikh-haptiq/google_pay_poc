package com.haptiq.googlepay

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.wallet.contract.TaskResultContracts
import com.haptiq.googlepay.ui.theme.GooglePayTheme

class MainActivity : ComponentActivity() {

    private val paymentDataLauncher = registerForActivityResult(TaskResultContracts.GetPaymentDataResult()) { taskResult ->
        when (taskResult.status.statusCode) {
            CommonStatusCodes.SUCCESS -> {
                taskResult.result!!.let {
                    Log.i("Google Pay result:", it.toJson())
                    model.setPaymentData(it)
                }
            }
            //CommonStatusCodes.CANCELED -> The user canceled
            //CommonStatusCodes.DEVELOPER_ERROR -> The API returned an error (it.status: Status)
            //else -> Handle internal and other unexpected errors
        }
    }

    private val model: CheckoutViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GooglePayTheme {
                val payState: PaymentUiState = model.paymentUiState.collectAsStateWithLifecycle().value
                Log.d("MainActivity", "payState: $payState")
                ProductScreen(
                    title = "Men's Tech Shell Full-Zip",
                    description = "A versatile full-zip that you can wear all day long and even...",
                    price = "$50.20",
                    payUiState = payState,
                    image = R.drawable.check_circle,
                    onGooglePayButtonClick = this@MainActivity::requestPayment,
                )
            }
        }
    }

    private fun requestPayment() {
        val task = model.getLoadPaymentDataTask(priceLabel = "50.2")
        task.addOnCompleteListener(paymentDataLauncher::launch)
    }
}