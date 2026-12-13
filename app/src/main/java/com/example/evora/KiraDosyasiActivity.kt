
package com.example.evora

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.evora.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import java.text.SimpleDateFormat
import java.util.Locale
class KiraDosyasiActivity : AppCompatActivity() {

    private var evId: Int = -1
    private var sozlesmeUri: String? = null

    private lateinit var edtEvSahibi: EditText
    private lateinit var edtTelefon: EditText
    private lateinit var edtDepozito: EditText
    private lateinit var edtDepozitoTarihi: EditText
    private lateinit var txtEvBilgisi: TextView
    private lateinit var txtSozlesmeDurumu: TextView

    private val sozlesmeSecici =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->

            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Dosya erişim izni kalıcı olarak alınamazsa
                    // seçilen dosya yine de mevcut oturumda kullanılabilir.
                }

                sozlesmeUri = uri.toString()
                txtSozlesmeDurumu.text = "Sözleşme dosyası eklendi."
                findViewById<Button>(R.id.btnSozlesmeAc).visibility = View.VISIBLE
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kira_dosyasi)

        evId = intent.getIntExtra("ev_id", -1)

        if (evId == -1) {
            Toast.makeText(this, "Ev bilgisi bulunamadı.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        edtEvSahibi = findViewById(R.id.edtEvSahibi)
        edtTelefon = findViewById(R.id.edtEvSahibiTelefon)
        edtDepozito = findViewById(R.id.edtDepozito)
        edtDepozitoTarihi = findViewById(R.id.edtDepozitoTarihi)
        tarihFormatiniAyarla(edtDepozitoTarihi)
        txtEvBilgisi = findViewById(R.id.txtEvBilgisi)
        txtSozlesmeDurumu = findViewById(R.id.txtSozlesmeDurumu)

        findViewById<Button>(R.id.btnSozlesmeEkle).setOnClickListener {
            sozlesmeSecici.launch(arrayOf("application/pdf", "image/*"))
        }
        val btnSozlesmeAc = findViewById<Button>(R.id.btnSozlesmeAc)

        btnSozlesmeAc.setOnClickListener {
            sozlesmeyiAc()
        }
        findViewById<Button>(R.id.btnKiraDosyasiKaydet).setOnClickListener {
            bilgileriKaydet()
        }

        evBilgileriniYukle()
    }

    private fun evBilgileriniYukle() {
        lifecycleScope.launch {
            val ev = withContext(Dispatchers.IO) {
                AppDatabase.getDatabase(applicationContext)
                    .houseDao()
                    .getHouseById(evId)
            }

            if (ev == null) {
                Toast.makeText(
                    this@KiraDosyasiActivity,
                    "Ev kaydı bulunamadı.",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
                return@launch
            }

            txtEvBilgisi.text =
                "${ev.houseName}\n${ev.address}\nAylık kira: ${ev.monthlyRent} TL"

            edtEvSahibi.setText(ev.landlordName.orEmpty())
            edtTelefon.setText(ev.landlordPhone.orEmpty())
            edtDepozito.setText(ev.depositAmount?.toString().orEmpty())
            edtDepozitoTarihi.setText(ev.depositDate.orEmpty())

            sozlesmeUri = ev.contractFilePath

            txtSozlesmeDurumu.text =
                if (sozlesmeUri.isNullOrBlank()) {
                    "Henüz sözleşme eklenmedi."
                } else {
                    "Kayıtlı sözleşme dosyası mevcut."
                }
            findViewById<Button>(R.id.btnSozlesmeAc).visibility =
                if (sozlesmeUri.isNullOrBlank()) View.GONE else View.VISIBLE
        }
    }
    private fun tarihGecerliMi(tarih: String): Boolean {
        if (tarih.isBlank()) return true

        return try {
            val format = SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR"))
            format.isLenient = false
            val sonuc = format.parse(tarih)
            sonuc != null && format.format(sonuc) == tarih
        } catch (e: Exception) {
            false
        }
    }
    private fun bilgileriKaydet() {

        val evSahibi = edtEvSahibi.text.toString().trim()
        val telefon = edtTelefon.text.toString().trim()
        val depozitoMetni = edtDepozito.text.toString().trim()
        val depozitoTarihi = edtDepozitoTarihi.text.toString().trim()
        if (!tarihGecerliMi(depozitoTarihi)) {
            edtDepozitoTarihi.error = "Geçerli bir tarih gir. Örn: 01.09.2026"
            return
        }
        val depozito = if (depozitoMetni.isBlank()) {
            null
        } else {
            depozitoMetni.replace(",", ".").toDoubleOrNull()
        }

        if (depozitoMetni.isNotBlank() && depozito == null) {
            edtDepozito.error = "Geçerli bir tutar gir."
            return
        }

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                AppDatabase.getDatabase(applicationContext)
                    .houseDao()
                    .updateRentalFile(
                        houseId = evId,
                        landlordName = evSahibi.ifBlank { null },
                        landlordPhone = telefon.ifBlank { null },
                        depositAmount = depozito,
                        depositDate = depozitoTarihi.ifBlank { null },
                        contractFilePath = sozlesmeUri
                    )
            }

            Toast.makeText(
                this@KiraDosyasiActivity,
                "Kira dosyan kaydedildi!",
                Toast.LENGTH_SHORT
            ).show()

            finish()
        }
    }

    private fun tarihFormatiniAyarla(editText: EditText) {

        var duzenleniyor = false

        editText.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {}

            override fun afterTextChanged(s: Editable?) {

                if (duzenleniyor) return

                val rakamlar = s.toString()
                    .filter { it.isDigit() }
                    .take(8)

                val formatliTarih = buildString {
                    rakamlar.forEachIndexed { index, karakter ->
                        if (index == 2 || index == 4) {
                            append(".")
                        }
                        append(karakter)
                    }
                }

                if (formatliTarih != s.toString()) {
                    duzenleniyor = true
                    editText.setText(formatliTarih)
                    editText.setSelection(formatliTarih.length)
                    duzenleniyor = false
                }
            }
        })
    }

    private fun sozlesmeyiAc() {

        val kayitliUri = sozlesmeUri

        if (kayitliUri.isNullOrBlank()) {
            Toast.makeText(this, "Henüz sözleşme eklenmedi.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val uri = Uri.parse(kayitliUri)
            val mimeType = contentResolver.getType(uri) ?: "*/*"

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(intent, "Sözleşmeyi aç"))

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Dosya açılamadı. PDF veya fotoğraf görüntüleyici kontrol et.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

}
