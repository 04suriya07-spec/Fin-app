package com.finapp.data.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (message in messages) {
                val body = message.messageBody
                val timestamp = message.timestampMillis
                
                val inputData = Data.Builder()
                    .putString("rawMessage", body)
                    .putLong("timestamp", timestamp)
                    .build()
                
                val workRequest = OneTimeWorkRequestBuilder<SmsParseWorker>()
                    .setInputData(inputData)
                    .build()
                
                WorkManager.getInstance(context).enqueue(workRequest)
            }
        }
    }
}
