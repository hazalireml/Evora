
package com.example.evora

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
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
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HatirlaticiActivity : AppCompatActivity() {

    private lateinit var etBaslik: EditText
    private lateinit var etAciklama: EditText
    private lateinit var btnTarih: MaterialButton
    private lateinit var btnSaat: MaterialButton

    private val secilenTarih = Calendar.getInstance()
    private var tarihSecildi = false
    private var saatSecildi = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hatirlatici)

        etBaslik = findViewById(R.id.etHatirlaticiBaslik)
        etAciklama = findViewById(R.id.etHatirlaticiAciklama)
        btnTarih = findViewById(R.id.btnTarihSec)
        btnSaat = findViewById(R.id.btnSaatSec)

        findViewById<ImageButton>(R.id.btnGeri).setOnClickListener {
            finish()
        }

        btnTarih.setOnClickListener {
            tarihSec()
        }

        btnSaat.setOnClickListener {
            saatSec()
        }

        findViewById<MaterialButton>(R.id.btnHatirlaticiKaydet)
            .setOnClickListener {
                hatirlaticiyiKaydet()
            }
    }

    private fun tarihSec() {
        val simdi = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, yil, ay, gun ->
                secilenTarih.set(Calendar.YEAR, yil)
                secilenTarih.set(Calendar.MONTH, ay)
                secilenTarih.set(Calendar.DAY_OF_MONTH, gun)

                tarihSecildi = true

                btnTarih.text = String.format(
                    Locale("tr", "TR"),
                    "%02d.%02d.%04d",
                    gun,
                    ay + 1,
                    yil
                )
            },
            simdi.get(Calendar.YEAR),
            simdi.get(Calendar.MONTH),
            simdi.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis()
            show()
        }
    }

    private fun saatSec() {
        val simdi = Calendar.getInstance()

        TimePickerDialog(
            this,
            { _, saat, dakika ->
                secilenTarih.set(Calendar.HOUR_OF_DAY, saat)
                secilenTarih.set(Calendar.MINUTE, dakika)
                secilenTarih.set(Calendar.SECOND, 0)
                secilenTarih.set(Calendar.MILLISECOND, 0)

                saatSecildi = true

                btnSaat.text = String.format(
                    Locale.getDefault(),
                    "%02d:%02d",
                    saat,
                    dakika
                )
            },
            simdi.get(Calendar.HOUR_OF_DAY),
            simdi.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun hatirlaticiyiKaydet() {
        val baslik = etBaslik.text.toString().trim()
        val aciklama = etAciklama.text.toString().trim()

        if (baslik.isEmpty()) {
            etBaslik.error = "Bir başlık gir"
            return
        }

        if (!tarihSecildi || !saatSecildi) {
            Toast.makeText(
                this,
                "Lütfen tarih ve saat seç",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (secilenTarih.timeInMillis <= System.currentTimeMillis()) {
            Toast.makeText(
                this,
                "İleri bir tarih ve saat seçmelisin",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val hatirlatici = ReminderEntity(
            title = baslik,
            description = aciklama,
            triggerAtMillis = secilenTarih.timeInMillis,
            isActive = true
        )

        lifecycleScope.launch {
            try {
                val yeniId = withContext(Dispatchers.IO) {
                    AppDatabase.getDatabase(applicationContext)
                        .reminderDao()
                        .insertReminder(hatirlatici)
                }

                HatirlaticiAlarm.planla(
                    this@HatirlaticiActivity,
                    yeniId.toInt(),
                    hatirlatici.triggerAtMillis
                )


                Toast.makeText(
                    this@HatirlaticiActivity,
                    "Hatırlatıcın kaydedildi!",
                    Toast.LENGTH_LONG
                ).show()

                finish()

            } catch (e: Exception) {
                Toast.makeText(
                    this@HatirlaticiActivity,
                    "Kayıt sırasında hata oluştu: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
