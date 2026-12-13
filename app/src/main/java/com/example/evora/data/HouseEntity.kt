
package com.example.evora.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "houses")
data class HouseEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val houseName: String,
    val address: String,
    val monthlyRent: Double,
    val paymentDay: Int,
    val contractStart: String,
    val contractEnd: String,

    // Dijital kira dosyası
    val landlordName: String? = null,
    val landlordPhone: String? = null,
    val depositAmount: Double? = null,
    val depositDate: String? = null,
    val contractFilePath: String? = null
)
