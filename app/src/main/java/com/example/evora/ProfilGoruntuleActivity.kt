
package com.example.evora

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class ProfilGoruntuleActivity : AppCompatActivity() {

    private val preferences by lazy {
        getSharedPreferences("evora_profile", MODE_PRIVATE)
    }

    private lateinit var tvProfilAd: TextView
    private lateinit var tvProfilUniversite: TextView
    private lateinit var tvProfilEmail: TextView
    private lateinit var tvProfilTelefon: TextView
    private lateinit var tvProfilHarf: TextView
    private lateinit var ivProfilFoto: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil_goruntule)

        tvProfilAd = findViewById(R.id.tvProfilAd)
        tvProfilUniversite = findViewById(R.id.tvProfilUniversite)
        tvProfilEmail = findViewById(R.id.tvProfilEmail)
        tvProfilTelefon = findViewById(R.id.tvProfilTelefon)
        tvProfilHarf = findViewById(R.id.tvProfilHarf)
        ivProfilFoto = findViewById(R.id.ivProfilFoto)

        findViewById<ImageButton>(R.id.btnGeri).setOnClickListener {
            finish()
        }

        findViewById<MaterialButton>(R.id.btnProfiliDuzenle)
            .setOnClickListener {
                startActivity(
                    Intent(this, ProfilActivity::class.java)
                )
            }
    }

    override fun onResume() {
        super.onResume()
        profilBilgileriniGoster()
    }

    private fun profilBilgileriniGoster() {
        val ad = preferences.getString("ad", "").orEmpty()
        val email = preferences.getString("email", "").orEmpty()
        val telefon = preferences.getString("telefon", "").orEmpty()
        val universite = preferences.getString("universite", "").orEmpty()

        tvProfilAd.text = ad.ifBlank { "Henüz isim eklenmedi" }
        tvProfilUniversite.text =
            universite.ifBlank { "Üniversite / meslek eklenmedi" }

        tvProfilEmail.text = email.ifBlank { "E-posta eklenmedi" }
        tvProfilTelefon.text = telefon.ifBlank { "Telefon eklenmedi" }

        tvProfilHarf.text = ad.firstOrNull()
            ?.uppercaseChar()
            ?.toString() ?: "E"

        val foto = preferences.getString("foto", null)

        if (!foto.isNullOrBlank()) {
            try {
                ivProfilFoto.setImageURI(Uri.parse(foto))
                ivProfilFoto.visibility = ImageView.VISIBLE
                tvProfilHarf.visibility = TextView.GONE
            } catch (e: Exception) {
                ivProfilFoto.visibility = ImageView.GONE
                tvProfilHarf.visibility = TextView.VISIBLE
            }
        } else {
            ivProfilFoto.setImageDrawable(null)
            ivProfilFoto.visibility = ImageView.GONE
            tvProfilHarf.visibility = TextView.VISIBLE
        }
    }
}
