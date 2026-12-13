
package com.example.evora

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.evora.data.TutanakEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TutanakAdapter(
    private val tutanaklar: MutableList<TutanakEntity>,
    private val evAdlari: Map<Int, String>,
    private val onOpen: (TutanakEntity) -> Unit,
    private val onDelete: (TutanakEntity) -> Unit

) : RecyclerView.Adapter<TutanakAdapter.TutanakViewHolder>() {

    class TutanakViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val fotograf: ImageView =
            itemView.findViewById(R.id.imgKayitliTutanak)

        val aciklama: TextView =
            itemView.findViewById(R.id.tvKayitliAciklama)

        val tarih: TextView =
            itemView.findViewById(R.id.tvKayitliTarih)

        val ev: TextView =
            itemView.findViewById(R.id.tvKayitliEv)

        val tur: TextView =
            itemView.findViewById(R.id.tvKayitliTur)

        val sil: ImageButton =
            itemView.findViewById(R.id.btnTutanakSil)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TutanakViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tutanak, parent, false)

        return TutanakViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TutanakViewHolder,
        position: Int
    ) {
        val tutanak = tutanaklar[position]

        holder.aciklama.text = tutanak.aciklama

        holder.tarih.text = SimpleDateFormat(
            "dd.MM.yyyy HH:mm",
            Locale("tr", "TR")
        ).format(Date(tutanak.kayitTarihi))

        holder.ev.text = "Ev: ${
            tutanak.houseId?.let { evAdlari[it] } ?: "Eski kayıt / Ev bilgisi yok"
        }"

        holder.tur.text = "Tutanak türü: ${tutanak.tutanakTuru}"

        val dosya = File(tutanak.fotografYolu)

        if (dosya.exists()) {
            holder.fotograf.setImageURI(Uri.fromFile(dosya))
        } else {
            holder.fotograf.setImageDrawable(null)
        }
        holder.itemView.setOnClickListener {
            onOpen(tutanak)
        }
        holder.sil.setOnClickListener {
            onDelete(tutanak)
        }
    }

    override fun getItemCount(): Int = tutanaklar.size
}
