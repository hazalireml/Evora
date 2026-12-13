
package com.example.evora

import android.os.Bundle
import android.view.Gravity
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.evora.data.DatabaseProvider
import com.example.evora.data.HouseEntity
import com.example.evora.data.TutanakEntity
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.content.Intent
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View

class IslemlerActivity : AppCompatActivity() {

    private lateinit var layoutIslemListesi: LinearLayout
    private lateinit var tvIslemSayisi: TextView
    private var seciliFiltre = "tumu"
    private val odemeTercihleri by lazy {
        getSharedPreferences("evora_payments", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_islemler)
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

        layoutIslemListesi = findViewById(R.id.layoutIslemListesi)
        tvIslemSayisi = findViewById(R.id.tvIslemSayisi)
        findViewById<com.google.android.material.button.MaterialButton>(
            R.id.btnFiltreTumu
        ).setOnClickListener {
            seciliFiltre = "tumu"
            filtreGorunumunuGuncelle()
            islemleriYukle()
        }

        findViewById<com.google.android.material.button.MaterialButton>(
            R.id.btnFiltreOdeme
        ).setOnClickListener {
            seciliFiltre = "odeme"
            filtreGorunumunuGuncelle()
            islemleriYukle()
        }

        findViewById<com.google.android.material.button.MaterialButton>(
            R.id.btnFiltreTutanak
        ).setOnClickListener {
            seciliFiltre = "tutanak"
            filtreGorunumunuGuncelle()
            islemleriYukle()
        }

        filtreGorunumunuGuncelle()
        findViewById<com.google.android.material.card.MaterialCardView>(
            R.id.btnIslemOdeme
        ).setOnClickListener {
            startActivity(
                Intent(this, OdemeTakvimiActivity::class.java)
            )
        }

        findViewById<com.google.android.material.card.MaterialCardView>(
            R.id.btnIslemZam
        ).setOnClickListener {
            startActivity(
                Intent(this, KiraArtisActivity::class.java)
            )
        }

        findViewById<com.google.android.material.card.MaterialCardView>(
            R.id.btnIslemTutanak
        ).setOnClickListener {
            startActivity(
                Intent(this, TutanakActivity::class.java)
            )
        }
        findViewById<ImageButton>(R.id.btnGeri).setOnClickListener {
            finish()
        }

        islemleriYukle()
    }

    private fun islemleriYukle() {
        lifecycleScope.launch {

            val sonuc = withContext(Dispatchers.IO) {
                val database = DatabaseProvider.getDatabase(
                    applicationContext
                )

                val evler = database.houseDao().getAllHouses()
                val tutanaklar = database.tutanakDao().getAllTutanaklar()

                Pair(evler, tutanaklar)
            }

            val evler = sonuc.first
            val tutanaklar = sonuc.second

            layoutIslemListesi.removeAllViews()

            val toplamKayit = evler.size + tutanaklar.size
            tvIslemSayisi.text = toplamKayit.toString()

            if (seciliFiltre == "tumu" || seciliFiltre == "odeme") {
                evler.forEach { ev ->
                    odemeKartiniEkle(ev)
                }
            }

            if (seciliFiltre == "tumu" || seciliFiltre == "tutanak") {
                tutanaklar.forEach { tutanak ->
                    tutanakKartiniEkle(tutanak)
                }
            }

            val gorunenKayitSayisi = when (seciliFiltre) {
                "odeme" -> evler.size
                "tutanak" -> tutanaklar.size
                else -> evler.size + tutanaklar.size
            }

            tvIslemSayisi.text = gorunenKayitSayisi.toString()

            if (gorunenKayitSayisi == 0) {
                val mesaj = when (seciliFiltre) {
                    "odeme" -> "Henüz ödeme kaydı bulunmuyor."
                    "tutanak" -> "Henüz tutanak oluşturulmamış."
                    else -> "Henüz kayıtlı bir hareket bulunmuyor."
                }

                val bosMesaj = TextView(this@IslemlerActivity).apply {
                    text = mesaj
                    textSize = 14f
                    gravity = android.view.Gravity.CENTER
                    setPadding(16, 32, 16, 32)
                    setTextColor(getColor(R.color.evora_text))
                }

                layoutIslemListesi.addView(bosMesaj)
            }

            if (toplamKayit == 0) {
                val bosMesaj = TextView(this@IslemlerActivity).apply {
                    text = "Henüz kayıtlı bir hareket bulunmuyor."
                    textSize = 14f
                    gravity = Gravity.CENTER
                    setPadding(16, 32, 16, 32)
                    setTextColor(getColor(R.color.evora_text))
                }

                layoutIslemListesi.addView(bosMesaj)
            }
        }
    }

    private fun odemeKartiniEkle(ev: HouseEntity) {

        val calendar = Calendar.getInstance()

        val anahtar =
            "ev_${ev.id}_${calendar.get(Calendar.YEAR)}_${calendar.get(Calendar.MONTH) + 1}"

        val odendi = odemeTercihleri.getBoolean(anahtar, false)

        val ayAdi = SimpleDateFormat(
            "MMMM yyyy",
            Locale("tr", "TR")
        ).format(Date())

        val durum = if (odendi) {
            "Ödeme tamamlandı"
        } else {
            "Ödeme bekliyor"
        }

        val tutar = String.format(
            Locale("tr", "TR"),
            "%,.0f ₺",
            ev.monthlyRent
        )

        hareketKartiOlustur(
            baslik = "Kira ödemesi",
            aciklama = "${ev.houseName} • $ayAdi",
            detay = tutar,
            durum = durum,
            tamamlandi = odendi,
            onClick = {
                odemeDetayiniGoster(ev, ayAdi, tutar, durum)
            }
        )
    }


    private fun tutanakKartiniEkle(tutanak: TutanakEntity) {

        val tarih = SimpleDateFormat(
            "dd.MM.yyyy • HH:mm",
            Locale("tr", "TR")
        ).format(Date(tutanak.kayitTarihi))

        hareketKartiOlustur(
            baslik = "Ev teslim tutanağı",
            aciklama = tutanak.aciklama.ifBlank {
                "Fotoğraflı kayıt oluşturuldu."
            },
            detay = tarih,
            durum = "Kayıt oluşturuldu",
            tamamlandi = true,
            onClick = {
                tutanakDetayiniGoster(tutanak, tarih)
            }
        )
    }


    private fun filtreGorunumunuGuncelle() {

        val butonlar = listOf(
            R.id.btnFiltreTumu,
            R.id.btnFiltreOdeme,
            R.id.btnFiltreTutanak
        )

        val secenekler = listOf("tumu", "odeme", "tutanak")

        butonlar.forEachIndexed { index, id ->

            val buton = findViewById<
                    com.google.android.material.button.MaterialButton
                    >(id)

            val aktif = seciliFiltre == secenekler[index]

            buton.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor(
                        if (aktif) "#087E9B" else "#E3F0EF"
                    )
                )

            buton.setTextColor(
                android.graphics.Color.parseColor(
                    if (aktif) "#FFFFFF" else "#063B5C"
                )
            )
        }
    }

    private fun odemeDetayiniGoster(
        ev: HouseEntity,
        ay: String,
        tutar: String,
        durum: String
    ) {
        val mesaj = """
        Ev: ${ev.houseName}

        Adres: ${ev.address}

        Kira tutarı: $tutar

        Ödeme dönemi: $ay

        Ödeme günü: Her ayın ${ev.paymentDay}. günü

        Durum: $durum
    """.trimIndent()

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Kira ödeme detayı")
            .setMessage(mesaj)
            .setPositiveButton("Kapat", null)
            .show()
    }

    private fun tutanakDetayiniGoster(
        tutanak: TutanakEntity,
        tarih: String
    ) {
        val icerik = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 8)
        }

        val aciklama = TextView(this).apply {
            text = "Açıklama:\n${tutanak.aciklama.ifBlank { "Açıklama girilmemiş." }}"
            textSize = 15f
            setTextColor(getColor(R.color.evora_text))
        }

        val tarihText = TextView(this).apply {
            text = "\nKayıt tarihi:\n$tarih"
            textSize = 14f
            setTextColor(getColor(R.color.evora_text_secondary))
        }

        val fotograf = android.widget.ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                220
            ).apply {
                topMargin = 16
            }
            scaleType = android.widget.ImageView.ScaleType.CENTER_CROP

            val dosya = java.io.File(tutanak.fotografYolu)

            if (dosya.exists()) {
                setImageURI(android.net.Uri.fromFile(dosya))
            }
        }

        icerik.addView(aciklama)
        icerik.addView(tarihText)
        icerik.addView(fotograf)

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Ev teslim tutanağı")
            .setView(icerik)
            .setPositiveButton("Kapat", null)
            .show()
    }


    private fun hareketKartiOlustur(
        baslik: String,
        aciklama: String,
        detay: String,
        durum: String,
        tamamlandi: Boolean,
        onClick: (() -> Unit)? = null
    ) {

        val kart = MaterialCardView(this).apply {
            radius = 22f
            cardElevation = 2f
            strokeWidth = 1
            strokeColor = android.graphics.Color.parseColor("#D8EAE8")
            setCardBackgroundColor(
                android.graphics.Color.WHITE
            )

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 14
            }

            isClickable = true
            isFocusable = true
        }

        val icerik = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 18, 20, 18)
        }

        val baslikText = TextView(this).apply {
            text = baslik
            textSize = 16f
            setTextColor(android.graphics.Color.parseColor("#063B5C"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val aciklamaText = TextView(this).apply {
            text = aciklama
            textSize = 13f
            setTextColor(android.graphics.Color.parseColor("#71858B"))
            setPadding(0, 7, 0, 8)
        }

        val detayText = TextView(this).apply {
            text = detay
            textSize = 15f
            setTextColor(android.graphics.Color.parseColor("#087E9B"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val durumText = TextView(this).apply {
            text = durum
            textSize = 12f

            setTextColor(
                android.graphics.Color.parseColor(
                    if (tamamlandi) "#07866F" else "#C17B25"
                )
            )

            setPadding(0, 9, 0, 0)
        }

        icerik.addView(baslikText)
        icerik.addView(aciklamaText)
        icerik.addView(detayText)
        icerik.addView(durumText)

        kart.addView(icerik)

        kart.setOnClickListener {
            onClick?.invoke()
        }

        layoutIslemListesi.addView(kart)
    }
}