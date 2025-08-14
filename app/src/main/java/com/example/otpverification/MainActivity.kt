package com.example.otpverification // Use your actual package name

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

// Dummy ApiService and data class for demonstration.
// In a real app, these would be properly defined, possibly in separate files.
interface DummyApiService {
    // Simulates a network call to your backend
    suspend fun submitOtp(userId: String, otp: String): Boolean
}

// Dummy implementation of the ApiService for illustration
class DummyApiServiceImpl : DummyApiService {
    override suspend fun submitOtp(userId: String, otp: String): Boolean {
        kotlinx.coroutines.delay(1500) // Simulate network latency
        // In a real backend, you would compare 'otp' with the one stored for 'userId'
        // For this example, let's say "123456" is always the correct OTP.
        return otp == "123456"
    }
}


class MainActivity : AppCompatActivity() {

    private lateinit var otpList: List<EditText>
    private lateinit var progressBar: ProgressBar


    private val yourApiService: DummyApiService = DummyApiServiceImpl()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)



        otpList = listOf(
            findViewById<EditText>(R.id.otp1),
            findViewById<EditText>(R.id.otp2),
            findViewById<EditText>(R.id.otp3),
            findViewById<EditText>(R.id.otp4),
            findViewById<EditText>(R.id.otp5),
            findViewById<EditText>(R.id.otp6)
        )

        setupOtpInputListeners()
    }

    private fun setupOtpInputListeners() {
        for (i in otpList.indices) {
            otpList[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                    // Not used for now
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    // Handle backspace/delete to move to the previous field
                    if (s.isNullOrEmpty() && before > 0 && i > 0) {
                        otpList[i - 1].requestFocus()
                    }
                }

                override fun afterTextChanged(s: Editable?) {
                    if (s != null && s.length == 1 && i < otpList.size - 1) {
                        // Move focus to the next EditText
                        otpList[i + 1].requestFocus()
                    }

                    // Check if all OTP fields are filled
                    if (otpList.all { it.text.length == 1 }) {
                        val enteredOtp = otpList.joinToString("") { it.text.toString() }
                        // Automatically submit when all fields are filled
                        // You could also have a separate "Verify" button that calls this.
                        verifyOtpOnServer(enteredOtp)
                    }
                }
            })
        }
    }

    private fun verifyOtpOnServer(otp: String) {

        val userId = "test_user_123"

        Log.d("OTPVerification", "Attempting to verify OTP: $otp for User: $userId")

        progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val isOtpValid = yourApiService.submitOtp(userId, otp)

                progressBar.visibility = View.GONE
                if (isOtpValid) {
                    Toast.makeText(this@MainActivity, "OTP Verified Successfully!", Toast.LENGTH_LONG).show()
                    Log.i("OTPVerification", "OTP Verified for User: $userId")

                } else {
                    Toast.makeText(this@MainActivity, "Invalid OTP. Please try again.", Toast.LENGTH_LONG).show()
                    Log.w("OTPVerification", "Invalid OTP entered for User: $userId")
                    clearOtpFields()
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@MainActivity, "Error verifying OTP: ${e.message}", Toast.LENGTH_LONG).show()
                Log.e("OTPVerification", "Error during OTP verification: ", e)
                clearOtpFields()
            }
        }
    }

    private fun clearOtpFields() {
        otpList.forEach { it.text.clear() }
        if (otpList.isNotEmpty()) {
            otpList[0].requestFocus()
        }
    }
}