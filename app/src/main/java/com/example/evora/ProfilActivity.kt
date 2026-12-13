
package com.example.evora

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
class ProfilActivity : AppCompatActivity() {

    private lateinit var etAd: EditText
    private lateinit var etEmail: EditText
    private lateinit var etTelefon: EditText
    private lateinit var etUniversite: EditText
    private lateinit var tvProfilHarf: TextView
    private lateinit var ivProfilFoto: ImageView

    private val preferences by lazy {
        getSharedPreferences("evora_profile", MODE_PRIVATE)
    }

    private val fotoSecici =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->

            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )

                    preferences.edit()
                        .putString("foto", uri.toString())
                        .apply()

                    fotoYukle(uri)

                    Toast.makeText(
                        this,
                        "Profil fotoğrafın kaydedildi!",
                        Toast.LENGTH_SHORT
                    ).show()

                } catch (e: Exception) {
                    Toast.makeText(
                        this,
                        "Fotoğraf kaydedilemedi.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil)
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

        etAd = findViewById(R.id.etProfilAd)
        etEmail = findViewById(R.id.etProfilEmail)
        etTelefon = findViewById(R.id.etProfilTelefon)
        etUniversite = findViewById(R.id.etProfilUniversite)

        tvProfilHarf = findViewById(R.id.tvProfilHarf)
        ivProfilFoto = findViewById(R.id.ivProfilFoto)

        val btnGeri = findViewById<ImageButton>(R.id.btnGeri)
        val btnKaydet = findViewById<Button>(R.id.btnProfilKaydet)
        val btnFotoSec = findViewById<Button>(R.id.btnFotoSec)
        val btnFotoKaldir = findViewById<Button>(R.id.btnFotoKaldir)
        etAd.setText(preferences.getString("ad", ""))
        etEmail.setText(preferences.getString("email", ""))
        etTelefon.setText(preferences.getString("telefon", ""))
        etUniversite.setText(preferences.getString("universite", ""))

        profilHarfiniGuncelle()

        val kayitliFoto = preferences.getString("foto", null)

        if (!kayitliFoto.isNullOrEmpty()) {
            fotoYukle(Uri.parse(kayitliFoto))
        }

        btnGeri.setOnClickListener {
            finish()
        }

        btnFotoSec.setOnClickListener {
            fotoSecici.launch(arrayOf("image/*"))
        }
        btnFotoKaldir.setOnClickListener {

            preferences.edit()
                .remove("foto")
                .apply()

            ivProfilFoto.setImageDrawable(null)
            ivProfilFoto.visibility = ImageView.GONE
            tvProfilHarf.visibility = TextView.VISIBLE

            profilHarfiniGuncelle()

            Toast.makeText(
                this,
                "Profil fotoğrafı kaldırıldı.",
                Toast.LENGTH_SHORT
            ).show()
        }
        btnKaydet.setOnClickListener {

            val ad = etAd.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val telefon = etTelefon.text.toString().trim()
            val universite = etUniversite.text.toString().trim()

            if (ad.isEmpty()) {
                etAd.error = "Adınızı girin"
                return@setOnClickListener
            }
            if (email.isNotEmpty() &&
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
            ) {
                etEmail.error = "Geçerli bir e-posta adresi girin"
                return@setOnClickListener
            }
            if (telefon.isNotEmpty()) {
                val temizTelefon = telefon.filter { it.isDigit() }

                val gecerliTelefon =
                    temizTelefon.length == 11 &&
                            temizTelefon.startsWith("05")

                if (!gecerliTelefon) {
                    etTelefon.error = "05XX XXX XX XX formatında geçerli bir numara girin"
                    return@setOnClickListener
                }
            }
            preferences.edit()
                .putString("ad", ad)
                .putString("email", email)
                .putString("telefon", telefon)
                .putString("universite", universite)
                .apply()

            profilHarfiniGuncelle()

            Toast.makeText(
                this,
                "Profil bilgileriniz kaydedildi!",
                Toast.LENGTH_SHORT
            ).show()
            finish()
        }
    }

    private fun profilHarfiniGuncelle() {
        val ad = etAd.text.toString().trim()

        tvProfilHarf.text = if (ad.isNotEmpty()) {
            ad.first().uppercaseChar().toString()
        } else {
            "E"
        }
    }

    private fun fotoYukle(uri: Uri) {
        try {
            ivProfilFoto.setImageURI(uri)
            ivProfilFoto.visibility = ImageView.VISIBLE
            tvProfilHarf.visibility = TextView.GONE
        } catch (e: Exception) {
            ivProfilFoto.visibility = ImageView.GONE
            tvProfilHarf.visibility = TextView.VISIBLE
        }
    }
}
