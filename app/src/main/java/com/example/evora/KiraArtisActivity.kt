
package com.example.evora

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.card.MaterialCardView
import com.example.evora.data.DatabaseProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale
import android.widget.ImageButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class KiraArtisActivity : AppCompatActivity() {

    private lateinit var etMevcutKira: EditText
    private lateinit var etZamOrani: EditText
    private lateinit var btnHesapla: Button
    private lateinit var cardSonuc: MaterialCardView
    private lateinit var tvYeniKira: TextView
    private lateinit var tvArtisTutari: TextView
    private lateinit var tvYillikFark: TextView
    private lateinit var tvYasalDurum: TextView
    // TÜİK Kasım 2026 verisi: Aralık 2026 kira yenilemeleri için
    private val aralik2026TufeOrani = 31.13


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kira_artis)
        val anaEkran = findViewById<View>(R.id.main)

        ViewCompat.setOnApplyWindowInsetsListener(anaEkran) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                0,
                systemBars.top,
                0,
                systemBars.bottom
            )

            insets
        }

        etMevcutKira = findViewById(R.id.etMevcutKira)
        etZamOrani = findViewById(R.id.etZamOrani)
        btnHesapla = findViewById(R.id.btnHesapla)
        cardSonuc = findViewById(R.id.cardSonuc)
        tvYeniKira = findViewById(R.id.tvYeniKira)
        tvArtisTutari = findViewById(R.id.tvArtisTutari)
        tvYillikFark = findViewById(R.id.tvYillikFark)
        tvYasalDurum = findViewById(R.id.tvYasalDurum)

        findViewById<ImageButton>(R.id.btnGeri).setOnClickListener {
            finish()
        }

        btnHesapla.setOnClickListener {
            hesaplamaYap()
        }

        // Seçili evin kira tutarını getir.
        seciliEvinKirasiniGetir()
    }

    private fun seciliEvinKirasiniGetir() {
        lifecycleScope.launch {

            val seciliEv = withContext(Dispatchers.IO) {
                val evler = DatabaseProvider
                    .getDatabase(this@KiraArtisActivity)
                    .houseDao()
                    .getAllHouses()

                val seciliEvId = getSharedPreferences(
                    "evora_settings",
                    MODE_PRIVATE
                ).getInt("secili_ev_id", -1)

                evler.firstOrNull { it.id == seciliEvId }
                    ?: evler.firstOrNull()
            }

            if (seciliEv != null) {
                val format = NumberFormat.getNumberInstance(
                    Locale("tr", "TR")
                ).apply {
                    maximumFractionDigits = 2
                    minimumFractionDigits = 0
                }

                etMevcutKira.setText(
                    format.format(seciliEv.monthlyRent)
                        .replace(".", "")
                )
            }
        }
    }

    private fun hesaplamaYap() {
        val kiraMetni = etMevcutKira.text.toString()
            .trim()
            .replace(".", "")
            .replace(",", ".")

        val oranMetni = etZamOrani.text.toString()
            .trim()
            .replace(",", ".")

        val mevcutKira = kiraMetni.toDoubleOrNull()
        val zamOrani = oranMetni.toDoubleOrNull()

        if (mevcutKira == null || zamOrani == null ||
            mevcutKira <= 0 || zamOrani < 0
        ) {
            Toast.makeText(
                this,
                "Lütfen geçerli kira ve zam oranı gir.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val artisTutari = mevcutKira * zamOrani / 100
        val yeniKira = mevcutKira + artisTutari
        val yillikFark = artisTutari * 12

        val format = NumberFormat.getNumberInstance(
            Locale("tr", "TR")
        ).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }

        tvYeniKira.text = "${format.format(yeniKira)} ₺"

        tvArtisTutari.text =
            "Aylık artış miktarı: ${format.format(artisTutari)} ₺"

        tvYillikFark.text =
            "Yıllık toplam fark: ${format.format(yillikFark)} ₺"

        cardSonuc.visibility = View.VISIBLE
        tvYasalDurum.text = when {
            zamOrani <= aralik2026TufeOrani -> {
                "✓ Girilen oran (%${zamOrani}), Aralık 2026 kira yenilemeleri için TÜFE referans oranı (%${aralik2026TufeOrani}) değerini aşmıyor."
            }

            else -> {
                "⚠ Girilen oran (%${zamOrani}), Aralık 2026 kira yenilemeleri için TÜFE referans oranı (%${aralik2026TufeOrani}) değerini aşıyor."
            }
        } + "\n\nNot: Bu karşılaştırma yalnızca Aralık 2026 yenilemeleri içindir. Diğer aylarda güncel TÜFE oranı kontrol edilmelidir."

        cardSonuc.visibility = View.VISIBLE
    }
}
