
package com.example.evora

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.evora.data.DatabaseProvider
import com.example.evora.data.HouseEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EvEkleActivity : AppCompatActivity() {

    private fun tarihSec(editText: EditText) {
        val calendar = Calendar.getInstance()

        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val secilenTarih = String.format(
                    Locale("tr", "TR"),
                    "%02d.%02d.%04d",
                    dayOfMonth,
                    month + 1,
                    year
                )
                editText.setText(secilenTarih)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.setOnShowListener {
            datePicker.getButton(DatePickerDialog.BUTTON_POSITIVE).text = "Tamam"
            datePicker.getButton(DatePickerDialog.BUTTON_NEGATIVE).text = "İptal"
        }

        datePicker.show()
    }

    // Türkçe para girişlerini sayıya dönüştürür.
    private fun kiraTutariCoz(giris: String): Double? {
        var metin = giris
            .trim()
            .replace("₺", "")
            .replace("TL", "", ignoreCase = true)
            .replace(" ", "")

        if (metin.isBlank()) return null

        metin = when {
            metin.contains(",") && metin.contains(".") -> {
                // Örnek: 20.000,50
                metin.replace(".", "").replace(",", ".")
            }

            metin.contains(",") -> {
                // Örnek: 20000,50
                metin.replace(",", ".")
            }

            metin.contains(".") -> {
                val sonBolum = metin.substringAfterLast(".")
                if (sonBolum.length == 3) {
                    // Örnek: 20.000
                    metin.replace(".", "")
                } else {
                    // Örnek: 20000.50
                    metin
                }
            }

            else -> metin
        }

        return metin.toDoubleOrNull()
    }

    private fun tarihGecerliMi(tarih: String): java.util.Date? {
        return try {
            SimpleDateFormat(
                "dd.MM.yyyy",
                Locale("tr", "TR")
            ).apply {
                isLenient = false
            }.parse(tarih)
        } catch (e: Exception) {
            null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ev_ekle)

        findViewById<ImageButton>(R.id.btnGeri).setOnClickListener {
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        val etEvAdi = findViewById<EditText>(R.id.etEvAdi)
        val etAdres = findViewById<EditText>(R.id.etAdres)
        val etKira = findViewById<EditText>(R.id.etKira)
        val etOdemeGunu = findViewById<EditText>(R.id.etOdemeGunu)
        val etBaslangic = findViewById<EditText>(R.id.etBaslangic)
        val etBitis = findViewById<EditText>(R.id.etBitis)
        val btnKaydet = findViewById<Button>(R.id.btnEvKaydet)

        etBaslangic.setOnClickListener {
            tarihSec(etBaslangic)
        }

        etBitis.setOnClickListener {
            tarihSec(etBitis)
        }

        btnKaydet.setOnClickListener {

            val evAdi = etEvAdi.text.toString().trim()
            val adres = etAdres.text.toString().trim()
            val kira = kiraTutariCoz(etKira.text.toString())
            val odemeGunu = etOdemeGunu.text.toString().trim().toIntOrNull()
            val baslangic = etBaslangic.text.toString().trim()
            val bitis = etBitis.text.toString().trim()

            if (
                evAdi.isBlank() ||
                adres.isBlank() ||
                kira == null ||
                odemeGunu == null ||
                baslangic.isBlank() ||
                bitis.isBlank()
            ) {
                Toast.makeText(
                    this,
                    "Lütfen tüm alanları doğru doldurun.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (kira <= 0) {
                Toast.makeText(
                    this,
                    "Kira tutarı sıfırdan büyük olmalıdır.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (odemeGunu !in 1..31) {
                Toast.makeText(
                    this,
                    "Ödeme günü 1 ile 31 arasında olmalıdır.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val baslangicTarihi = tarihGecerliMi(baslangic)
            val bitisTarihi = tarihGecerliMi(bitis)

            if (baslangicTarihi == null || bitisTarihi == null) {
                Toast.makeText(
                    this,
                    "Lütfen geçerli sözleşme tarihleri seçin.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (bitisTarihi.before(baslangicTarihi)) {
                Toast.makeText(
                    this,
                    "Sözleşme bitiş tarihi başlangıç tarihinden önce olamaz.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            btnKaydet.isEnabled = false

            lifecycleScope.launch {
                try {
                    val yeniEvId = withContext(Dispatchers.IO) {
                        val house = HouseEntity(
                            houseName = evAdi,
                            address = adres,
                            monthlyRent = kira,
                            paymentDay = odemeGunu,
                            contractStart = baslangic,
                            contractEnd = bitis
                        )

                        DatabaseProvider.getDatabase(this@EvEkleActivity)
                            .houseDao()
                            .insertHouse(house)
                    }

                    getSharedPreferences(
                        "evora_settings",
                        MODE_PRIVATE
                    ).edit()
                        .putInt("secili_ev_id", yeniEvId.toInt())
                        .apply()
                    // Yeni evin hatırlatıcılarını hemen planla.
                    val kaydedilenEv = withContext(Dispatchers.IO) {
                        DatabaseProvider.getDatabase(this@EvEkleActivity)
                            .houseDao()
                            .getAllHouses()
                            .firstOrNull { it.id == yeniEvId.toInt() }
                    }

                    kaydedilenEv?.let { ev ->
                        EvoraReminderManager.evHatirlatmalariniPlanla(
                            this@EvEkleActivity,
                            ev
                        )
                    }
                    Toast.makeText(
                        this@EvEkleActivity,
                        "Evin başarıyla kaydedildi!",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } catch (e: Exception) {
                    btnKaydet.isEnabled = true

                    Toast.makeText(
                        this@EvEkleActivity,
                        "Ev kaydedilemedi: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
