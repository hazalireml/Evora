
package com.example.evora

import android.os.Bundle
import android.content.Intent
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.evora.data.DatabaseProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TutanakGecmisiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutanak_gecmisi)

        // Geri tuşu
        findViewById<ImageButton>(R.id.btnGeri).setOnClickListener {
            finish()
        }

        val rvTutanaklar = findViewById<RecyclerView>(R.id.rvTutanaklar)
        val tvBilgi = findViewById<TextView>(R.id.tvTutanakBilgi)

        rvTutanaklar.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            val database = DatabaseProvider.getDatabase(this@TutanakGecmisiActivity)

            val tutanaklar = withContext(Dispatchers.IO) {
                database.tutanakDao().getAllTutanaklar()
            }

            val evAdlari = withContext(Dispatchers.IO) {
                database.houseDao().getAllHouses().associate {
                    it.id to it.houseName
                }
            }

            tvBilgi.text = if (tutanaklar.isEmpty()) {
                "Henüz tutanak kaydı bulunmuyor."
            } else {
                "${tutanaklar.size} tutanak kaydı bulundu."
            }

            rvTutanaklar.adapter = TutanakAdapter(
                tutanaklar.toMutableList(),
                evAdlari,
                onOpen = { tutanak ->

                    val evAdi = tutanak.houseId?.let {
                        evAdlari[it]
                    } ?: "Ev bilgisi yok"

                    val intent = Intent(
                        this@TutanakGecmisiActivity,
                        TutanakDetayActivity::class.java
                    ).apply {
                        putExtra("fotografYolu", tutanak.fotografYolu)
                        putExtra("aciklama", tutanak.aciklama)
                        putExtra("evAdi", evAdi)
                        putExtra("tutanakTuru", tutanak.tutanakTuru)
                        putExtra("kayitTarihi", tutanak.kayitTarihi)
                    }

                    startActivity(intent)
                },
                onDelete = { silinecekTutanak ->

                    androidx.appcompat.app.AlertDialog.Builder(this@TutanakGecmisiActivity)
                        .setTitle("Tutanağı Sil")
                        .setMessage("Bu tutanağı silmek istediğine emin misin?")
                        .setNegativeButton("Vazgeç", null)
                        .setPositiveButton("Sil") { _, _ ->

                            lifecycleScope.launch {
                                withContext(Dispatchers.IO) {
                                    DatabaseProvider.getDatabase(this@TutanakGecmisiActivity)
                                        .tutanakDao()
                                        .deleteTutanak(silinecekTutanak.id)
                                }

                                Toast.makeText(
                                    this@TutanakGecmisiActivity,
                                    "Tutanak silindi.",
                                    Toast.LENGTH_SHORT
                                ).show()

                                recreate()
                            }
                        }
                     .show()
                }
            )
        }
    }
}
