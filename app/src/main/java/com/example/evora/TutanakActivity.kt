
package com.example.evora

import android.net.Uri
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.evora.data.DatabaseProvider
import com.example.evora.data.HouseEntity
import com.example.evora.data.TutanakEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class TutanakActivity : AppCompatActivity() {

    private var secilenFotograf: File? = null
    private var evler: List<HouseEntity> = emptyList()

    private val fotografSecici =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                fotografiKopyala(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tutanak)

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

        val imgTutanak = findViewById<ImageView>(R.id.imgTutanak)
        val etAciklama = findViewById<EditText>(R.id.etAciklama)
        val btnFotografSec = findViewById<Button>(R.id.btnFotografSec)
        val btnKaydet = findViewById<Button>(R.id.btnTutanakKaydet)
        val spEvSec = findViewById<Spinner>(R.id.spEvSec)
        val rgTutanakTuru = findViewById<RadioGroup>(R.id.rgTutanakTuru)

        // Kayıtlı evleri Spinner'a yükle
        lifecycleScope.launch {
            try {
                evler = withContext(Dispatchers.IO) {
                    DatabaseProvider.getDatabase(this@TutanakActivity)
                        .houseDao()
                        .getAllHouses()
                }

                if (evler.isEmpty()) {
                    Toast.makeText(
                        this@TutanakActivity,
                        "Önce Evlerim bölümünden bir ev eklemelisin.",
                        Toast.LENGTH_LONG
                    ).show()
                    btnKaydet.isEnabled = false
                } else {
                    val evAdlari = evler.map { it.houseName }

                    val adapter = ArrayAdapter(
                        this@TutanakActivity,
                        android.R.layout.simple_spinner_item,
                        evAdlari
                    )

                    adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                    )

                    spEvSec.adapter = adapter

                    // Ana ekranda seçili olan evi varsayılan seç
                    val seciliEvId = getSharedPreferences(
                        "evora_settings",
                        MODE_PRIVATE
                    ).getInt("secili_ev_id", -1)

                    val seciliIndex = evler.indexOfFirst {
                        it.id == seciliEvId
                    }

                    if (seciliIndex >= 0) {
                        spEvSec.setSelection(seciliIndex)
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@TutanakActivity,
                    "Evler yüklenemedi: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        btnFotografSec.setOnClickListener {
            fotografSecici.launch("image/*")
        }

        findViewById<Button>(R.id.btnTutanakGecmisi).setOnClickListener {
            startActivity(
                Intent(this, TutanakGecmisiActivity::class.java)
            )
        }

        btnKaydet.setOnClickListener {
            val aciklama = etAciklama.text.toString().trim()
            val fotograf = secilenFotograf

            if (evler.isEmpty()) {
                Toast.makeText(
                    this,
                    "Önce bir ev eklemelisin.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (fotograf == null || aciklama.isBlank()) {
                Toast.makeText(
                    this,
                    "Lütfen fotoğraf seçip açıklama yaz.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val secilenEv = evler[spEvSec.selectedItemPosition]

            val secilenTur = when (rgTutanakTuru.checkedRadioButtonId) {
                R.id.rbCikis -> "Evden Çıkış Tutanağı"
                else -> "Eve Giriş Tutanağı"
            }

            lifecycleScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        DatabaseProvider.getDatabase(this@TutanakActivity)
                            .tutanakDao()
                            .insertTutanak(
                                TutanakEntity(
                                    fotografYolu = fotograf.absolutePath,
                                    aciklama = aciklama,
                                    houseId = secilenEv.id,
                                    tutanakTuru = secilenTur
                                )
                            )
                    }

                    Toast.makeText(
                        this@TutanakActivity,
                        "Tutanak başarıyla kaydedildi!",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } catch (e: Exception) {
                    Toast.makeText(
                        this@TutanakActivity,
                        "Kayıt yapılamadı: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun fotografiKopyala(uri: Uri) {
        try {
            val klasor = File(filesDir, "tutanak")

            if (!klasor.exists()) {
                klasor.mkdirs()
            }

            val yeniDosya = File(klasor, "${UUID.randomUUID()}.jpg")

            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(yeniDosya).use { output ->
                    input.copyTo(output)
                }
            } ?: throw Exception("Fotoğraf okunamadı.")

            secilenFotograf = yeniDosya

            findViewById<ImageView>(R.id.imgTutanak)
                .setImageURI(Uri.fromFile(yeniDosya))

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Fotoğraf kaydedilemedi: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
