
package com.example.evora

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.evora.data.DatabaseProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import android.widget.ImageButton
import android.net.Uri
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.widget.ImageView
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf


class MainActivity : AppCompatActivity() {
    private val bildirimIzinIste = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { izinVerildi ->
        if (izinVerildi) {
            android.widget.Toast.makeText(
                this,
                "Evora bildirimleri etkinleştirildi.",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)


        EvoraNotificationHelper.kanalOlustur(this)

        if (Build.VERSION.SDK_INT >= 33) {
            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                bildirimIzinIste.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }
        lifecycleScope.launch {
            EvoraReminderManager.tumEvlerinHatirlatmalariniPlanla(this@MainActivity)
        }
        findViewById<com.google.android.material.button.MaterialButton>(
            R.id.btnIlkEviniEkle
        ).setOnClickListener {
            startActivity(
                android.content.Intent(this, EvEkleActivity::class.java)
            )
        }

        findViewById<Button>(R.id.btnEvEkle).setOnClickListener {
            startActivity(Intent(this, EvEkleActivity::class.java))
        }


        findViewById<com.google.android.material.button.MaterialButton>(
            R.id.btnEvlerimiYonet
        ).setOnClickListener {
            startActivity(Intent(this, EvlerimActivity::class.java))
        }

        findViewById<com.google.android.material.button.MaterialButton>(
            R.id.btnKiraArtis
        ).setOnClickListener {
            startActivity(
                Intent(this, KiraArtisActivity::class.java)
            )
        }
        findViewById<com.google.android.material.button.MaterialButton>(
            R.id.btnHatirlaticilarim
        ).setOnClickListener {
            startActivity(
                Intent(this, HatirlaticilarActivity::class.java)
            )
        }
        val homeScroll = findViewById<ScrollView>(R.id.homeScroll)
        val bottomNavigation =
            findViewById<BottomNavigationView>(R.id.bottomNavigation)

        bottomNavigation.selectedItemId = R.id.nav_home

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {

                R.id.nav_home -> {
                    homeScroll.smoothScrollTo(0, 0)
                    true
                }

                R.id.nav_actions -> {
                    startActivity(
                        Intent(this, IslemlerActivity::class.java)
                    )
                    true
                }

                R.id.nav_profile -> {
                    startActivity(
                        Intent(this, ProfilGoruntuleActivity::class.java)
                    )
                    true
                }

                else -> false
            }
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
    }

    override fun onResume() {
        super.onResume()
        evBilgileriniYukle()
        profilBilgileriniYukle()

    }

    private fun profilBilgileriniYukle() {
        val preferences = getSharedPreferences(
            "evora_profile",
            MODE_PRIVATE
        )

        val ad = preferences.getString("ad", "") ?: ""

        val tvSelamlama = findViewById<TextView>(
            R.id.tvKullaniciSelamlama
        )

        val ilkIsim = ad.trim()
            .split("\\s+".toRegex())
            .firstOrNull()
            ?.replaceFirstChar { it.uppercase() }
            ?: ""

        tvSelamlama.text = if (ilkIsim.isNotEmpty()) {
            "Merhaba, $ilkIsim! 👋"
        } else {
            "Merhaba! 👋"
        }
    }

    private fun evBilgileriniYukle() {
        lifecycleScope.launch {

            val evler = withContext(Dispatchers.IO) {
                DatabaseProvider.getDatabase(this@MainActivity)
                    .houseDao()
                    .getAllHouses()
            }

            val spinner = findViewById<Spinner>(R.id.spinnerAnaEvSec)
            val imgEvSecimOk = findViewById<ImageView>(R.id.imgEvSecimOk)

            imgEvSecimOk.setOnClickListener {
                spinner.performClick()
            }

            val cardEvSecimi = findViewById<android.view.View>(R.id.cardEvSecimi)
            val cardBosEv = findViewById<android.view.View>(R.id.cardBosEv)
            if (evler.isEmpty()) {
                cardEvSecimi.visibility = View.GONE
                cardBosEv.visibility = View.VISIBLE
                evKartiniGuncelle(null)
                return@launch
            }

            cardEvSecimi.visibility = View.VISIBLE
            cardBosEv.visibility = View.GONE
            spinner.isEnabled = true

            val adapter = ArrayAdapter(
                this@MainActivity,
                R.layout.spinner_ev_item,
                evler.map { it.houseName }
            )

            adapter.setDropDownViewResource(
                R.layout.spinner_ev_dropdown
            )

            spinner.adapter = adapter

            val preferences = getSharedPreferences(
                "evora_settings",
                MODE_PRIVATE
            )

            val seciliEvId = preferences.getInt(
                "secili_ev_id",
                evler.first().id
            )

            val seciliIndex = evler.indexOfFirst {
                it.id == seciliEvId
            }.let {
                if (it >= 0) it else 0
            }

            spinner.setSelection(seciliIndex, false)

            spinner.onItemSelectedListener =
                object : android.widget.AdapterView.OnItemSelectedListener {

                    override fun onItemSelected(
                        parent: android.widget.AdapterView<*>?,
                        view: android.view.View?,
                        position: Int,
                        id: Long
                    ) {
                        val secilenEv = evler[position]

                        preferences.edit()
                            .putInt("secili_ev_id", secilenEv.id)
                            .apply()

                        evKartiniGuncelle(secilenEv)
                    }

                    override fun onNothingSelected(
                        parent: android.widget.AdapterView<*>?
                    ) {
                    }
                }

            evKartiniGuncelle(evler[seciliIndex])
        }
    }

    private fun evKartiniGuncelle(ev: com.example.evora.data.HouseEntity?) {

        val tvEvAdi = findViewById<TextView>(R.id.tvEvAdi)
        val tvEvAdres = findViewById<TextView>(R.id.tvEvAdres)
        val tvKira = findViewById<TextView>(R.id.tvKira)
        val tvSonrakiOdeme = findViewById<TextView>(R.id.tvSonrakiOdeme)
        val tvOdemeDurumu = findViewById<TextView>(R.id.tvAnaOdemeDurumu)

        if (ev == null) {
            tvEvAdi.text = "Henüz ev eklenmedi"
            tvEvAdres.text = "Ev bilgilerini ekleyerek başlayabilirsin."
            tvKira.text = "—"
            tvSonrakiOdeme.text = "Henüz ödeme planın yok."
            tvOdemeDurumu.text = "Ödeme durumu ev ekledikten sonra gösterilecek."
            return
        }

        tvEvAdi.text = ev.houseName
        tvEvAdres.text = ev.address

        tvKira.text = String.format(
            Locale("tr", "TR"),
            "%,.0f ₺",
            ev.monthlyRent
        )

        tvSonrakiOdeme.text = "Her ayın ${ev.paymentDay}. günü"

        val calendar = Calendar.getInstance()

        val odemeAnahtari =
            "ev_${ev.id}_${calendar.get(Calendar.YEAR)}_${calendar.get(Calendar.MONTH) + 1}"

        val paymentPreferences = getSharedPreferences(
            "evora_payments",
            MODE_PRIVATE
        )

        val odendi = paymentPreferences.getBoolean(
            odemeAnahtari,
            false
        )

        if (odendi) {
            tvOdemeDurumu.text = "✓ Bu ayın kira ödemesi yapıldı."
            tvOdemeDurumu.setTextColor(
                android.graphics.Color.parseColor("#287A4B")
            )
        } else {
            tvOdemeDurumu.text = "○ Bu ayın kira ödemesi bekleniyor."
            tvOdemeDurumu.setTextColor(
                android.graphics.Color.parseColor("#344B3F")
            )
        }
    }
}
