package com.finapp.data.sms

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finapp.data.Transaction
import com.finapp.data.repository.TransactionRepository
import com.finapp.domain.Category
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.regex.Pattern

@HiltWorker
class SmsParseWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: TransactionRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val rawMessage = inputData.getString("rawMessage") ?: return Result.success()
        val timestamp = inputData.getLong("timestamp", System.currentTimeMillis())

        if (isOtpOrSpam(rawMessage)) {
            return Result.success()
        }

        if (!containsDebitKeywords(rawMessage)) {
            return Result.success()
        }

        val amount = extractAmount(rawMessage)
        if (amount == null || amount <= 0) {
            return Result.success()
        }

        val merchant = extractMerchant(rawMessage) ?: "Unknown"

        if (repository.isDuplicate(amount, merchant, timestamp)) {
            return Result.success()
        }

        // Create transaction with generic "OTHER" category; Repository will resolve specific category
        val transaction = Transaction(
            amount = amount,
            merchant = merchant,
            category = Category.OTHER.name, 
            timestamp = timestamp,
            source = "SMS",
            rawMessage = rawMessage
        )

        repository.insertTransaction(transaction)

        return Result.success()
    }

    private fun isOtpOrSpam(msg: String): Boolean {
        val keywords = listOf("otp", "verification", "login", "password", "code")
        return keywords.any { msg.contains(it, ignoreCase = true) }
    }

    private fun containsDebitKeywords(msg: String): Boolean {
        val keywords = listOf("debited", "spent", "paid", "purchase", "txn", "upi")
        return keywords.any { msg.contains(it, ignoreCase = true) }
    }

    private fun extractAmount(msg: String): Double? {
        val pattern = Pattern.compile("(?:Rs\\.?|INR)\\s?([0-9,]+(\\.\\d{1,2})?)", Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(msg)
        if (matcher.find()) {
            val amountStr = matcher.group(1)
            return amountStr?.replace(",", "")?.toDoubleOrNull()
        }
        return null
    }

    private fun extractMerchant(msg: String): String? {
        // Simple heuristics
        val toPattern = Pattern.compile("to ([A-Za-z0-9& ]+)", Pattern.CASE_INSENSITIVE)
        val atPattern = Pattern.compile("at ([A-Za-z0-9& ]+)", Pattern.CASE_INSENSITIVE)
        
        var matcher = toPattern.matcher(msg)
        if (matcher.find()) {
            return matcher.group(1)?.trim()
        }
        
        matcher = atPattern.matcher(msg)
        if (matcher.find()) {
            return matcher.group(1)?.trim()
        }
        
        return null
    }
}
