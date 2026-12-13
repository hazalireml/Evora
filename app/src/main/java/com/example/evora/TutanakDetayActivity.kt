
package com.example.evora

import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TutanakDetayActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutanak_detay)

        findViewById<ImageButton>(R.id.btnDetayGeri).setOnClickListener {
            finish()
        }

        val fotografYolu = intent.getStringExtra("fotografYolu")
        val aciklama = intent.getStringExtra("aciklama") ?: ""
        val evAdi = intent.getStringExtra("evAdi") ?: "Ev bilgisi yok"
        val tutanakTuru = intent.getStringExtra("tutanakTuru") ?: "Eski kayıt"
        val tarih = intent.getLongExtra("kayitTarihi", 0L)

        findViewById<TextView>(R.id.tvDetayTur).text = tutanakTuru
        findViewById<TextView>(R.id.tvDetayAciklama).text = aciklama
        findViewById<TextView>(R.id.tvDetayEv).text = "Ev: $evAdi"

        findViewById<TextView>(R.id.tvDetayTarih).text =
            "Kayıt tarihi: " + SimpleDateFormat(
                "dd.MM.yyyy • HH:mm",
                Locale("tr", "TR")
            ).format(Date(tarih))

        val img = findViewById<ImageView>(R.id.imgDetayFotograf)

        if (!fotografYolu.isNullOrBlank()) {
            val dosya = File(fotografYolu)

            if (dosya.exists()) {
                img.setImageURI(Uri.fromFile(dosya))
            } else {
                Toast.makeText(
                    this,
                    "Fotoğraf dosyası bulunamadı.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
