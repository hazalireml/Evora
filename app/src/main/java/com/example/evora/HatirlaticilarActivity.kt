
package com.example.evora

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.evora.data.AppDatabase
import com.example.evora.data.ReminderEntity
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HatirlaticilarActivity : AppCompatActivity() {

    private lateinit var liste: LinearLayout
    private lateinit var tvBos: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hatirlaticilar)
        Toast.makeText(this, "Hatırlatıcılar ekranı açıldı", Toast.LENGTH_LONG).show()

        liste = findViewById(R.id.hatirlaticiListe)
        tvBos = findViewById(R.id.tvBosHatirlatici)

        findViewById<android.widget.ImageButton>(R.id.btnGeri)
            .setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnYeniHatirlatici)
            .setOnClickListener {
                startActivity(Intent(this, HatirlaticiActivity::class.java))
            }
    }

    override fun onResume() {
        super.onResume()
        hatirlaticilariYukle()
    }

    private fun hatirlaticilariYukle() {
        lifecycleScope.launch {
            val hatirlaticilar = withContext(Dispatchers.IO) {
                AppDatabase.getDatabase(applicationContext)
                    .reminderDao()
                    .getAllReminders()
            }

            liste.removeAllViews()
            tvBos.visibility =
                if (hatirlaticilar.isEmpty()) View.VISIBLE else View.GONE

            hatirlaticilar.forEach { hatirlatici ->
                hatirlaticiKartiEkle(hatirlatici)
            }
        }
    }


    private fun hatirlaticiKartiEkle(item: ReminderEntity) {

        val kart = com.google.android.material.card.MaterialCardView(this).apply {
            radius = 22f
            cardElevation = 1f
            setCardBackgroundColor(android.graphics.Color.WHITE)
            strokeWidth = 1
            strokeColor = android.graphics.Color.rgb(216, 234, 232)
        }

        val icerik = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
        }

        val ustSatir = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        val baslik = TextView(this).apply {
            text = item.title
            textSize = 17f
            setTextColor(android.graphics.Color.rgb(6, 59, 92))
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }

        val durum = TextView(this).apply {
            text = if (item.isActive) "Bekliyor" else "Tamamlandı"
            textSize = 11f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(
                android.graphics.Color.parseColor(
                    if (item.isActive) "#087E9B" else "#287A4B"
                )
            )
            setPadding(12, 7, 12, 7)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(
                    android.graphics.Color.parseColor(
                        if (item.isActive) "#E2F1F0" else "#E3F3E8"
                    )
                )
                cornerRadius = 30f
            }
        }

        val tarih = TextView(this).apply {
            text = SimpleDateFormat(
                "dd.MM.yyyy  •  HH:mm",
                Locale("tr", "TR")
            ).format(Date(item.triggerAtMillis))
            textSize = 13f
            setTextColor(android.graphics.Color.rgb(66, 84, 102))
            setPadding(0, 14, 0, 6)
        }

        val aciklama = TextView(this).apply {
            text = item.description
            textSize = 13f
            setTextColor(android.graphics.Color.rgb(96, 125, 139))
        }

        val sil = MaterialButton(this).apply {
            text = "Hatırlatıcıyı sil"
            isAllCaps = false
            textSize = 12f
            setTextColor(android.graphics.Color.rgb(190, 75, 75))
            backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#FFE5DE")
                )
            cornerRadius = 14
            setOnClickListener {
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        HatirlaticiAlarm.iptal(
                            this@HatirlaticilarActivity, item.id
                        )
                        AppDatabase.getDatabase(applicationContext)
                            .reminderDao()
                            .deleteReminder(item.id)
                    }

                    Toast.makeText(
                        this@HatirlaticilarActivity,
                        "Hatırlatıcı silindi",
                        Toast.LENGTH_SHORT
                    ).show()

                    hatirlaticilariYukle()
                }
            }
        }

        ustSatir.addView(baslik)
        ustSatir.addView(durum)

        icerik.addView(ustSatir)
        icerik.addView(tarih)

        if (item.description.isNotBlank()) {
            icerik.addView(aciklama)
        }

        icerik.addView(sil)
        kart.addView(icerik)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 14
        }

        liste.addView(kart, params)
    }

}
