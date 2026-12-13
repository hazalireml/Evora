
package com.example.evora

import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.evora.data.AppDatabase
import com.example.evora.data.HouseEntity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EvlerimActivity : AppCompatActivity() {

    private lateinit var evListesi: LinearLayout

    private val ayarlar by lazy {
        getSharedPreferences("evora_settings", MODE_PRIVATE)
    }

    private fun dp(deger: Int): Int {
        return (deger * resources.displayMetrics.density).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_evlerim)

        evListesi = findViewById(R.id.layoutEvListesi)

        findViewById<ImageButton>(R.id.btnGeri).setOnClickListener {
            finish()
        }

        findViewById<MaterialButton>(R.id.btnYeniEvEkle)
            .setOnClickListener {
                startActivity(Intent(this, EvEkleActivity::class.java))
            }

        evleriYukle()
    }

    override fun onResume() {
        super.onResume()

        if (::evListesi.isInitialized) {
            evleriYukle()
        }
    }

    private fun evleriYukle() {
        lifecycleScope.launch {

            val evler = withContext(Dispatchers.IO) {
                AppDatabase.getDatabase(applicationContext)
                    .houseDao()
                    .getAllHouses()
            }

            evListesi.removeAllViews()

            if (evler.isEmpty()) {
                val bosMesaj = TextView(this@EvlerimActivity).apply {
                    text = "Henüz kayıtlı bir yaşam alanın yok."
                    textSize = 15f
                    setTextColor(getColor(R.color.evora_text_secondary))
                    gravity = Gravity.CENTER
                    setPadding(dp(16), dp(32), dp(16), dp(32))
                }

                evListesi.addView(bosMesaj)
                return@launch
            }

            evler.forEach { ev ->
                evKartiOlustur(ev)
            }
        }
    }

    private fun evKartiOlustur(ev: HouseEntity) {

        val seciliEvId = ayarlar.getInt("secili_ev_id", -1)
        val seciliMi = seciliEvId == ev.id

        // Ana kart
        val kart = MaterialCardView(this).apply {
            radius = dp(20).toFloat()
            cardElevation = dp(2).toFloat()
            strokeWidth = dp(if (seciliMi) 2 else 1)
            strokeColor = getColor(
                if (seciliMi) R.color.evora_forest_light
                else R.color.evora_sage_light
            )
            setCardBackgroundColor(getColor(R.color.evora_surface))
            useCompatPadding = false

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(16)
            }
        }

        val icerik = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(17), dp(18), dp(17))
        }

        // Üst satır: ev adı ve seçili etiketi
        val ustSatir = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val evAdi = TextView(this).apply {
            text = ev.houseName
            textSize = 18f
            setTextColor(getColor(R.color.evora_text))
            setTypeface(null, Typeface.BOLD)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END

            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        ustSatir.addView(evAdi)

        if (seciliMi) {
            val etiket = TextView(this).apply {
                text = "SEÇİLİ EV"
                textSize = 10f
                setTextColor(getColor(R.color.evora_forest))
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(dp(10), dp(6), dp(10), dp(6))
                background = yuvarlakArkaPlan(
                    "#E2F4EF",
                    "#E2F4EF",
                    30
                )
            }

            val etiketParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            etiketParams.marginStart = dp(8)
            ustSatir.addView(etiket, etiketParams)
        }

        // Adres
        val adres = TextView(this).apply {
            text = ev.address
            textSize = 13f
            setTextColor(getColor(R.color.evora_text_secondary))
            setPadding(0, dp(7), 0, 0)
        }

        // Ayırıcı
        val ayirici = android.view.View(this).apply {
            setBackgroundColor(getColor(R.color.evora_sage_light))
        }

        val ayiriciParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(1)
        ).apply {
            topMargin = dp(14)
            bottomMargin = dp(12)
        }

        // Kira bilgisi
        val kiraBaslik = TextView(this).apply {
            text = "AYLIK KİRA"
            textSize = 10f
            setTextColor(getColor(R.color.evora_text_secondary))
            letterSpacing = 0.08f
        }

        val kira = TextView(this).apply {
            text = String.format(
                java.util.Locale("tr", "TR"),
                "%,.2f TL",
                ev.monthlyRent
            )
            textSize = 21f
            setTextColor(getColor(R.color.evora_forest))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(3), 0, 0)
        }

        // İşlem butonları
        val butonSatiri = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val dosyaButton = modernButon(
            "Kira Dosyam",
            "#E8F4F3",
            "#087E9B"
        ) {
            val intent = Intent(
                this@EvlerimActivity,
                KiraDosyasiActivity::class.java
            )
            intent.putExtra("ev_id", ev.id)
            startActivity(intent)
        }

        val secButton = modernButon(
            if (seciliMi) "Aktif" else "Bu Evi Seç",
            if (seciliMi) "#E2F4EF" else "#063B5C",
            if (seciliMi) "#287A4B" else "#FFFFFF"
        ) {
            ayarlar.edit()
                .putInt("secili_ev_id", ev.id)
                .apply()

            Toast.makeText(
                this@EvlerimActivity,
                "${ev.houseName} seçildi.",
                Toast.LENGTH_SHORT
            ).show()

            evleriYukle()
        }

        secButton.isEnabled = !seciliMi
        secButton.alpha = if (seciliMi) 0.8f else 1f

        val silButton = modernButon(
            "Sil",
            "#FFF0EE",
            "#D9534F"
        ) {
            silmeOnayiGoster(ev)
        }

        listOf(dosyaButton, secButton, silButton).forEachIndexed { index, button ->
            val params = LinearLayout.LayoutParams(
                0,
                dp(48),
                when (index) {
                    0 -> 1.15f
                    1 -> 1.1f
                    else -> 0.65f
                }
            )

            if (index > 0) {
                params.marginStart = dp(7)
            }

            butonSatiri.addView(button, params)
        }

        icerik.addView(ustSatir)
        icerik.addView(adres)
        icerik.addView(ayirici, ayiriciParams)
        icerik.addView(kiraBaslik)
        icerik.addView(kira)

        val butonParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(15)
        }

        icerik.addView(butonSatiri, butonParams)

        kart.addView(icerik)
        evListesi.addView(kart)
    }


    private fun modernButon(
        yazi: String,
        arkaPlan: String,
        yaziRengi: String,
        tiklama: () -> Unit
    ): MaterialButton {

        return MaterialButton(this).apply {
            text = yazi

            // Yazı boyutunu büyüttük
            textSize = 12.5f
            isAllCaps = false
            setTypeface(null, Typeface.BOLD)

            setTextColor(
                android.graphics.Color.parseColor(yaziRengi)
            )

            backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor(arkaPlan)
                )

            cornerRadius = dp(12)
            insetTop = 0
            insetBottom = 0
            minHeight = dp(48)
            minimumHeight = dp(48)

            // Yazıların buton içinde rahat görünmesi
            setPadding(dp(5), 0, dp(5), 0)

            strokeWidth = 0
            elevation = 0f

            setOnClickListener {
                tiklama()
            }
        }
    }

    private fun yuvarlakArkaPlan(
        renk: String,
        kenarlik: String,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(android.graphics.Color.parseColor(renk))
            cornerRadius = dp(radius).toFloat()
            setStroke(
                dp(1),
                android.graphics.Color.parseColor(kenarlik)
            )
        }
    }

    private fun silmeOnayiGoster(ev: HouseEntity) {

        AlertDialog.Builder(this)
            .setTitle("Evi sil")
            .setMessage(
                "${ev.houseName} kaydını silmek istediğine emin misin?"
            )
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Sil") { _, _ ->
                eviSil(ev)
            }
            .show()
    }


    private fun eviSil(ev: HouseEntity) {

        lifecycleScope.launch {
            try {
                // 1. Bu eve ait hatırlatıcıları iptal et.
                EvoraReminderManager.evHatirlatmalariniIptalEt(
                    this@EvlerimActivity,
                    ev.id
                )

                // 2. Evi veritabanından sil.
                val kalanEvler = withContext(Dispatchers.IO) {
                    val database = AppDatabase.getDatabase(applicationContext)

                    database.houseDao().deleteHouse(ev.id)

                    database.houseDao().getAllHouses()
                }

                // 3. Yalnızca silinen eve ait ödeme kayıtlarını temizle.
                val odemeTercihleri = getSharedPreferences(
                    "evora_payments",
                    MODE_PRIVATE
                )

                val odemeEditor = odemeTercihleri.edit()
                val anahtarOnEki = "ev_${ev.id}_"

                odemeTercihleri.all.keys
                    .filter { it.startsWith(anahtarOnEki) }
                    .forEach { anahtar ->
                        odemeEditor.remove(anahtar)
                    }

                odemeEditor.apply()

                // 4. Silinen ev seçili evse başka bir evi seç.
                if (ayarlar.getInt("secili_ev_id", -1) == ev.id) {

                    val editor = ayarlar.edit()

                    if (kalanEvler.isNotEmpty()) {
                        editor.putInt(
                            "secili_ev_id",
                            kalanEvler.first().id
                        )
                    } else {
                        editor.remove("secili_ev_id")
                    }

                    editor.apply()
                }

                Toast.makeText(
                    this@EvlerimActivity,
                    "Ev ve ilgili ödeme kayıtları silindi.",
                    Toast.LENGTH_SHORT
                ).show()

                evleriYukle()

            } catch (e: Exception) {
                Toast.makeText(
                    this@EvlerimActivity,
                    "Silme işlemi başarısız: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}