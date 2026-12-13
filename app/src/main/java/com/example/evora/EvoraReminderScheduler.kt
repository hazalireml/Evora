
package com.example.evora

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.ExistingWorkPolicy
import java.util.Calendar
import java.util.concurrent.TimeUnit

object EvoraReminderScheduler {

    fun hatirlatmaPlanla(
        context: Context,
        evId: Int,
        bildirimTuru: String,
        baslik: String,
        mesaj: String,
        kalanSure: Long,
        odemeYili: Int? = null,
        odemeAyi: Int? = null
    ) {
        if (kalanSure <= 0) return

        val bildirimId = "$evId$bildirimTuru".hashCode()

        val data = Data.Builder()
            .putInt("evId", evId)
            .putInt("bildirimId", bildirimId)
            .putString("tur", bildirimTuru)
            .putString("baslik", baslik)
            .putString("mesaj", mesaj)

        if (odemeYili != null && odemeAyi != null) {
            data.putInt("odemeYili", odemeYili)
            data.putInt("odemeAyi", odemeAyi)
        }

        val request =
            OneTimeWorkRequestBuilder<EvoraReminderWorker>()
                .setInitialDelay(kalanSure, TimeUnit.MILLISECONDS)
                .setInputData(data.build())
                .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "evora_${evId}_${bildirimTuru}",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun evHatirlatmalariniIptalEt(
        context: Context,
        evId: Int
    ) {
        val workManager = WorkManager.getInstance(context)

        listOf(
            "kira_once",
            "kira_gunu",
            "sozlesme_30",
            "sozlesme_7"
        ).forEach { tur ->
            workManager.cancelUniqueWork("evora_${evId}_${tur}")
        }
    }
}
