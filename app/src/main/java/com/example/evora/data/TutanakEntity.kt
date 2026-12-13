
package com.example.evora.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tutanaklar")
data class TutanakEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fotografYolu: String,
    val aciklama: String,
    val kayitTarihi: Long = System.currentTimeMillis(),
    val houseId: Int? = null,
    val tutanakTuru: String = "Eski kayıt"
)
