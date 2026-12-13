
package com.example.evora

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.evora.data.DatabaseProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class EvoraReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val evId = inputData.getInt("evId", -1)
        val bildirimId = inputData.getInt("bildirimId", 100)
        val tur = inputData.getString("tur") ?: ""
        val baslik = inputData.getString("baslik") ?: "Evora Hatırlatması"
        val mesaj = inputData.getString("mesaj") ?: return Result.failure()

        if (evId < 0) return Result.failure()

        // Kira bildirimlerinde planlanan ay ve yılı kullan.
        if (tur == "kira_gunu" || tur == "kira_once") {
            val odemeYili = inputData.getInt(
                "odemeYili",
                Calendar.getInstance().get(Calendar.YEAR)
            )

            val odemeAyi = inputData.getInt(
                "odemeAyi",
                Calendar.getInstance().get(Calendar.MONTH) + 1
            )

            val odemeAnahtari = "ev_${evId}_${odemeYili}_${odemeAyi}"

            val odendi = applicationContext
                .getSharedPreferences(
                    "evora_payments",
                    Context.MODE_PRIVATE
                )
                .getBoolean(odemeAnahtari, false)

            // Ödeme yapıldıysa bildirim gönderme.
            if (odendi && tur == "kira_once") {
                return Result.success()
            }

            if (odendi && tur == "kira_gunu") {
                sonrakiAyıPlanla(evId)
                return Result.success()
            }
        }

        EvoraNotificationHelper.kanalOlustur(applicationContext)

        EvoraNotificationHelper.bildirimGoster(
            applicationContext,
            bildirimId,
            baslik,
            mesaj
        )

        // Kira günü bildirimi tamamlanınca sonraki ayı planla.
        if (tur == "kira_gunu") {
            sonrakiAyıPlanla(evId)
        }

        return Result.success()
    }

    private suspend fun sonrakiAyıPlanla(evId: Int) {
        val ev = withContext(Dispatchers.IO) {
            DatabaseProvider.getDatabase(applicationContext)
                .houseDao()
                .getAllHouses()
                .firstOrNull { it.id == evId }
        }

        if (ev != null) {
            EvoraReminderManager.sonrakiAyKiraHatirlatmalariniPlanla(
                applicationContext,
                ev
            )
        }
    }
}
