
package com.example.evora

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object EvoraDateHelper {

    private val formatter = SimpleDateFormat(
        "dd.MM.yyyy",
        Locale("tr", "TR")
    ).apply {
        isLenient = false
    }

    fun tarihCoz(tarih: String): Date? {
        return try {
            formatter.parse(tarih)
        } catch (e: Exception) {
            null
        }
    }

    fun bildirimZamani(
        tarih: Date,
        kacGunOnce: Int,
        saat: Int = 9
    ): Long {
        val calendar = Calendar.getInstance().apply {
            time = tarih
            add(Calendar.DAY_OF_MONTH, -kacGunOnce)
            set(Calendar.HOUR_OF_DAY, saat)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return calendar.timeInMillis
    }

    fun sonrakiOdemeTarihi(odemeGunu: Int): Date {
        val calendar = Calendar.getInstance()

        val bugun = Calendar.getInstance()
        val sonGun = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        calendar.set(
            Calendar.DAY_OF_MONTH,
            odemeGunu.coerceIn(1, sonGun)
        )
        calendar.set(Calendar.HOUR_OF_DAY, 9)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        if (calendar.timeInMillis <= bugun.timeInMillis) {
            calendar.add(Calendar.MONTH, 1)
            val yeniSonGun = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            calendar.set(
                Calendar.DAY_OF_MONTH,
                odemeGunu.coerceIn(1, yeniSonGun)
            )
        }

        return calendar.time
    }
}
