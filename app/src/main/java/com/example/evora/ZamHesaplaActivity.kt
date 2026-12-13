
package com.example.evora

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class ZamHesaplaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_zam_hesapla)

        // Geri tuşu
        findViewById<ImageButton>(R.id.btnGeri).setOnClickListener {
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        val etMevcutKira = findViewById<EditText>(R.id.etMevcutKira)
        val etArtisOrani = findViewById<EditText>(R.id.etArtisOrani)

        val tvYeniKira = findViewById<TextView>(R.id.tvYeniKira)
        val tvArtisTutari = findViewById<TextView>(R.id.tvArtisTutari)

        val btnHesapla = findViewById<Button>(R.id.btnHesapla)

        btnHesapla.setOnClickListener {

            val mevcutKira = etMevcutKira.text.toString()
                .trim()
                .replace(",", ".")
                .toDoubleOrNull()

            val artisOrani = etArtisOrani.text.toString()
                .trim()
                .replace(",", ".")
                .toDoubleOrNull()

            if (mevcutKira == null || artisOrani == null ||
                mevcutKira <= 0 || artisOrani < 0
            ) {
                Toast.makeText(
                    this,
                    "Lütfen geçerli kira ve artış oranı gir.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val artisTutari = mevcutKira * artisOrani / 100
            val yeniKira = mevcutKira + artisTutari

            tvYeniKira.text = String.format(
                Locale("tr", "TR"),
                "%,.2f ₺",
                yeniKira
            )

            tvArtisTutari.text = String.format(
                Locale("tr", "TR"),
                "Artış tutarı: %,.2f ₺",
                artisTutari
            )
        }
    }
}
