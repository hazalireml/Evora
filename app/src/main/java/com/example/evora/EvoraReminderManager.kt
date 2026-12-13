
package com.example.evora

import android.content.Context
import com.example.evora.data.DatabaseProvider
import com.example.evora.data.HouseEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date

object EvoraReminderManager {

    suspend fun tumEvlerinHatirlatmalariniPlanla(context: Context) {
        val evler = withContext(Dispatchers.IO) {
            DatabaseProvider.getDatabase(context)
                .houseDao()
                .getAllHouses()
        }

        evler.forEach { ev ->
            evHatirlatmalariniPlanla(context, ev)
        }
    }

    fun evHatirlatmalariniPlanla(
        context: Context,
        ev: HouseEntity
    ) {
        EvoraReminderScheduler.evHatirlatmalariniIptalEt(
            context,
            ev.id
        )

        // Kira ödeme tarihi
        val odemeTarihi = sonrakiOdemeTarihi(ev.paymentDay)

        val odemeTakvimi = Calendar.getInstance().apply {
            time = odemeTarihi
        }

        val odemeYili = odemeTakvimi.get(Calendar.YEAR)
        val odemeAyi = odemeTakvimi.get(Calendar.MONTH) + 1

        val birGunOnce = Calendar.getInstance().apply {
            time = odemeTarihi
            add(Calendar.DAY_OF_MONTH, -1)
        }.time

        // Kira gününden bir gün önce
        planla(
            context,
            ev.id,
            "kira_once",
            birGunOnce,
            "Kira ödemen yaklaşıyor",
            "${ev.houseName} için yarın kira ödeme günün.",
            odemeYili,
            odemeAyi
        )

        // Kira ödeme günü
        planla(
            context,
            ev.id,
            "kira_gunu",
            odemeTarihi,
            "Bugün kira ödeme günü",
            "${ev.houseName} için kira ödemen bugün.",
            odemeYili,
            odemeAyi
        )

        // Sözleşme bitiş tarihleri
        val bitisTarihi = EvoraDateHelper.tarihCoz(ev.contractEnd)
            ?: return

        planla(
            context,
            ev.id,
            "sozlesme_30",
            hatirlatmaTarihi(bitisTarihi, 30),
            "Sözleşme hatırlatması",
            "${ev.houseName} sözleşmesinin bitmesine 30 gün kaldı."
        )

        planla(
            context,
            ev.id,
            "sozlesme_7",
            hatirlatmaTarihi(bitisTarihi, 7),
            "Sözleşme hatırlatması",
            "${ev.houseName} sözleşmesinin bitmesine 7 gün kaldı."
        )
    }

    fun sonrakiAyKiraHatirlatmalariniPlanla(
        context: Context,
        ev: HouseEntity
    ) {
        val odemeTarihi = sonrakiOdemeTarihi(ev.paymentDay)

        val odemeTakvimi = Calendar.getInstance().apply {
            time = odemeTarihi
        }

        val odemeYili = odemeTakvimi.get(Calendar.YEAR)
        val odemeAyi = odemeTakvimi.get(Calendar.MONTH) + 1

        val birGunOnce = Calendar.getInstance().apply {
            time = odemeTarihi
            add(Calendar.DAY_OF_MONTH, -1)
        }.time

        planla(
            context,
            ev.id,
            "kira_once",
            birGunOnce,
            "Kira ödemen yaklaşıyor",
            "${ev.houseName} için yarın kira ödeme günün.",
            odemeYili,
            odemeAyi
        )

        planla(
            context,
            ev.id,
            "kira_gunu",
            odemeTarihi,
            "Bugün kira ödeme günü",
            "${ev.houseName} için kira ödemen bugün.",
            odemeYili,
            odemeAyi
        )
    }

    private fun planla(
        context: Context,
        evId: Int,
        tur: String,
        tarih: Date,
        baslik: String,
        mesaj: String,
        odemeYili: Int? = null,
        odemeAyi: Int? = null
    ) {
        val kalanSure = tarih.time - System.currentTimeMillis()

        if (kalanSure > 0) {
            EvoraReminderScheduler.hatirlatmaPlanla(
                context = context,
                evId = evId,
                bildirimTuru = tur,
                baslik = baslik,
                mesaj = mesaj,
                kalanSure = kalanSure,
                odemeYili = odemeYili,
                odemeAyi = odemeAyi
            )
        }
    }

    private fun sonrakiOdemeTarihi(odemeGunu: Int): Date {
        val simdi = Calendar.getInstance()

        val bugun = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val sonGun = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        calendar.set(
            Calendar.DAY_OF_MONTH,
            odemeGunu.coerceIn(1, sonGun)
        )

        // Ödeme günü bugünse, saat 09.00 geçmiş olsa bile bugünü koru.
        if (calendar.before(bugun)) {
            calendar.add(Calendar.MONTH, 1)

            val yeniSonGun =
                calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

            calendar.set(
                Calendar.DAY_OF_MONTH,
                odemeGunu.coerceIn(1, yeniSonGun)
            )
        }

        return calendar.time
    }
    private fun hatirlatmaTarihi(
        bitisTarihi: Date,
        kacGunOnce: Int
    ): Date {
        return Calendar.getInstance().apply {
            time = bitisTarihi
            add(Calendar.DAY_OF_MONTH, -kacGunOnce)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }

    fun evHatirlatmalariniIptalEt(
        context: Context,
        evId: Int
    ) {
        EvoraReminderScheduler.evHatirlatmalariniIptalEt(
            context,
            evId
        )
    }
}
