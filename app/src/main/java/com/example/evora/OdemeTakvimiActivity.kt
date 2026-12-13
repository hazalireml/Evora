
package com.example.evora

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.evora.data.DatabaseProvider
import com.example.evora.data.HouseEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import android.widget.CalendarView

class OdemeTakvimiActivity : AppCompatActivity() {

    private lateinit var spinnerEvSec: Spinner
    private lateinit var tvKira: TextView
    private lateinit var tvTarih: TextView
    private lateinit var tvDurum: TextView
    private lateinit var btnOdendi: Button
    private lateinit var calendarOdeme: CalendarView
    private lateinit var cardTakipEdilenEv: android.view.View
    private lateinit var layoutOdemeGecmisi: LinearLayout
    private lateinit var evler: List<HouseEntity>
    private var seciliEv: HouseEntity? = null

    private var seciliYil: Int = Calendar.getInstance().get(Calendar.YEAR)
    private var seciliAy: Int = Calendar.getInstance().get(Calendar.MONTH) + 1

    private val preferences by lazy {
        getSharedPreferences("evora_payments", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_odeme_takvimi)

        findViewById<ImageButton>(R.id.btnGeri).setOnClickListener {
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        spinnerEvSec = findViewById(R.id.spinnerEvSec)
        cardTakipEdilenEv = findViewById(R.id.cardTakipEdilenEv)
        layoutOdemeGecmisi = findViewById(R.id.layoutOdemeGecmisi)
        calendarOdeme = findViewById(R.id.calendarOdeme)
        tvKira = findViewById(R.id.tvOdemeKira)
        tvTarih = findViewById(R.id.tvOdemeTarihi)
        tvDurum = findViewById(R.id.tvOdemeDurumu)
        btnOdendi = findViewById(R.id.btnOdendi)
        calendarOdeme.setOnDateChangeListener { _, year, month, dayOfMonth ->

            seciliYil = year
            seciliAy = month + 1

            seciliEv?.let { ev ->
                odemeBilgileriniGoster(ev)
            }
        }

        btnOdendi.isEnabled = false

        evleriYukle()
    }

    private fun evleriYukle() {
        lifecycleScope.launch {

            evler = withContext(Dispatchers.IO) {
                DatabaseProvider.getDatabase(this@OdemeTakvimiActivity)
                    .houseDao()
                    .getAllHouses()
            }

            if (evler.isEmpty()) {
                cardTakipEdilenEv.visibility = android.view.View.GONE
                tvKira.text = "Kayıtlı ev yok"
                tvTarih.text = "Önce ev bilgisi eklemelisin."
                tvDurum.text = "Ödeme takibi için bir ev ekle."
                spinnerEvSec.isEnabled = false
                btnOdendi.isEnabled = false
                return@launch
            }

            cardTakipEdilenEv.visibility = android.view.View.VISIBLE


            val evAdlari = evler.map { it.houseName }

            val adapter = ArrayAdapter(
                this@OdemeTakvimiActivity,
                android.R.layout.simple_spinner_item,
                evAdlari
            )

            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spinnerEvSec.adapter = adapter

            val kayitliEvId = getSharedPreferences(
                "evora_settings",
                MODE_PRIVATE
            ).getInt("secili_ev_id", evler.first().id)

            val seciliIndex = evler.indexOfFirst {
                it.id == kayitliEvId
            }.let { if (it >= 0) it else 0 }

            spinnerEvSec.setSelection(seciliIndex)

            spinnerEvSec.onItemSelectedListener =
                object : android.widget.AdapterView.OnItemSelectedListener {

                    override fun onItemSelected(
                        parent: android.widget.AdapterView<*>?,
                        view: android.view.View?,
                        position: Int,
                        id: Long
                    ) {
                        val secilenEv = evler[position]

                        getSharedPreferences(
                            "evora_settings",
                            MODE_PRIVATE
                        ).edit()
                            .putInt("secili_ev_id", secilenEv.id)
                            .apply()

                        odemeBilgileriniGoster(secilenEv)
                    }

                    override fun onNothingSelected(
                        parent: android.widget.AdapterView<*>?
                    ) {
                    }
                }
        }
    }



    private fun odemeBilgileriniGoster(ev: HouseEntity) {

        seciliEv = ev

        val takvim = Calendar.getInstance()
        takvim.set(Calendar.YEAR, seciliYil)
        takvim.set(Calendar.MONTH, seciliAy - 1)

        val sonGun = takvim.getActualMaximum(Calendar.DAY_OF_MONTH)
        val odemeGunu = ev.paymentDay.coerceIn(1, sonGun)

        takvim.set(Calendar.DAY_OF_MONTH, odemeGunu)


        tvKira.text = String.format(
            Locale("tr", "TR"),
            "%,.0f ₺",
            ev.monthlyRent
        )

        tvTarih.text = "Ödeme tarihi: $odemeGunu.${seciliAy}.${seciliYil}"

        val odemeAnahtari =
            "ev_${ev.id}_${seciliYil}_${seciliAy}"

        val odendi = preferences.getBoolean(odemeAnahtari, false)
        odemeGecmisiniGoster(ev)
        val bugun = Calendar.getInstance()

        val odemeTakvimi = Calendar.getInstance().apply {
            set(Calendar.YEAR, seciliYil)
            set(Calendar.MONTH, seciliAy - 1)
            set(Calendar.DAY_OF_MONTH, odemeGunu)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val bugunSifirlanmis = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        when {
            odendi -> {
                tvDurum.text = "✓ Bu ayın kira ödemesi yapıldı."
                btnOdendi.text = "Ödemeyi geri al"
                btnOdendi.isEnabled = true
            }

            bugunSifirlanmis.after(odemeTakvimi) -> {
                tvDurum.text = "⚠ Kira ödemesi gecikti."
                btnOdendi.text = "Ödendi olarak işaretle"
                btnOdendi.isEnabled = true
            }

            else -> {
                tvDurum.text = "○ Bu ayın kira ödemesi bekleniyor."
                btnOdendi.text = "Ödendi olarak işaretle"
                btnOdendi.isEnabled = true
            }
        }

        btnOdendi.setOnClickListener {

            val suankiDurum = preferences.getBoolean(
                odemeAnahtari,
                false
            )

            preferences.edit()
                .putBoolean(odemeAnahtari, !suankiDurum)
                .apply()

            odemeBilgileriniGoster(ev)

            val mesaj = if (suankiDurum) {
                "Ödeme kaydı geri alındı."
            } else {
                "${ev.houseName} için ödeme kaydedildi!"
            }

            Toast.makeText(
                this,
                mesaj,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun odemeGecmisiniGoster(ev: HouseEntity) {

        layoutOdemeGecmisi.removeAllViews()

        val baslangic = EvoraDateHelper.tarihCoz(ev.contractStart)
        val bitis = EvoraDateHelper.tarihCoz(ev.contractEnd)

        if (baslangic == null || bitis == null || baslangic.after(bitis)) {
            val bilgi = TextView(this).apply {
                text = "Sözleşme tarihleri geçersiz. Lütfen ev bilgilerini kontrol et."
                textSize = 13f
                setTextColor(android.graphics.Color.parseColor("#C17B25"))
            }
            layoutOdemeGecmisi.addView(bilgi)
            return
        }

        val tarihFormat = java.text.SimpleDateFormat(
            "MMMM yyyy",
            Locale("tr", "TR")
        )

        val bugunSifirlanmis = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        var gosterilenAy = 0

        for (i in 0..11) {

            val ayTakvimi = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, -i)
            }

            val yil = ayTakvimi.get(Calendar.YEAR)
            val ay = ayTakvimi.get(Calendar.MONTH) + 1

            val sonGun = ayTakvimi.getActualMaximum(Calendar.DAY_OF_MONTH)
            val odemeGunu = ev.paymentDay.coerceIn(1, sonGun)

            val odemeTarihi = Calendar.getInstance().apply {
                set(Calendar.YEAR, yil)
                set(Calendar.MONTH, ay - 1)
                set(Calendar.DAY_OF_MONTH, odemeGunu)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.time

            // Sözleşme dönemi dışındaki ayları gösterme.
            if (odemeTarihi.before(baslangic) || odemeTarihi.after(bitis)) {
                continue
            }

            val anahtar = "ev_${ev.id}_${yil}_${ay}"
            val odendi = preferences.getBoolean(anahtar, false)

            val durum = when {
                odendi -> "Ödendi"
                bugunSifirlanmis.time.after(odemeTarihi) -> "Gecikti"
                else -> "Bekliyor"
            }

            val durumRengi = when (durum) {
                "Ödendi" -> android.graphics.Color.parseColor("#07866F")
                "Gecikti" -> android.graphics.Color.parseColor("#C17B25")
                else -> android.graphics.Color.parseColor("#087E9B")
            }

            val ayAdi = tarihFormat.format(ayTakvimi.time)
                .replaceFirstChar { it.uppercase(Locale("tr", "TR")) }

            val tutar = String.format(
                Locale("tr", "TR"),
                "%,.0f ₺",
                ev.monthlyRent
            )

            val satir = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 14, 0, 14)
            }

            val ustSatir = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
            }

            val ayText = TextView(this).apply {
                text = ayAdi
                textSize = 14f
                setTextColor(android.graphics.Color.parseColor("#063B5C"))
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val durumText = TextView(this).apply {
                text = durum
                textSize = 12f
                setTextColor(durumRengi)
                setTypeface(null, android.graphics.Typeface.BOLD)
                gravity = android.view.Gravity.END
            }

            val ayParam = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )

            ustSatir.addView(ayText, ayParam)
            ustSatir.addView(durumText)

            val tutarText = TextView(this).apply {
                text = tutar
                textSize = 13f
                setTextColor(android.graphics.Color.parseColor("#71858B"))
                setPadding(0, 6, 0, 0)
            }

            satir.addView(ustSatir)
            satir.addView(tutarText)

            layoutOdemeGecmisi.addView(satir)

            gosterilenAy++

            if (gosterilenAy < 12) {
                val cizgi = android.view.View(this).apply {
                    setBackgroundColor(
                        android.graphics.Color.parseColor("#E5EEEE")
                    )
                }

                layoutOdemeGecmisi.addView(
                    cizgi,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                    )
                )
            }
        }

        if (gosterilenAy == 0) {
            val bilgi = TextView(this).apply {
                text = "Henüz sözleşme döneminde ödeme kaydı bulunmuyor."
                textSize = 13f
                setTextColor(android.graphics.Color.parseColor("#71858B"))
            }
            layoutOdemeGecmisi.addView(bilgi)
        }
    }

  }


