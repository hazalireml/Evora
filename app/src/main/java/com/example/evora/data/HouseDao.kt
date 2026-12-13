
package com.example.evora.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface HouseDao {

    @Insert
    suspend fun insertHouse(house: HouseEntity): Long

    @Query("SELECT * FROM houses ORDER BY id DESC")
    suspend fun getAllHouses(): List<HouseEntity>

    @Query("SELECT * FROM houses WHERE id = :houseId LIMIT 1")
    suspend fun getHouseById(houseId: Int): HouseEntity?

    @Query("""
        UPDATE houses SET
        landlordName = :landlordName,
        landlordPhone = :landlordPhone,
        depositAmount = :depositAmount,
        depositDate = :depositDate,
        contractFilePath = :contractFilePath
        WHERE id = :houseId
    """)
    suspend fun updateRentalFile(
        houseId: Int,
        landlordName: String?,
        landlordPhone: String?,
        depositAmount: Double?,
        depositDate: String?,
        contractFilePath: String?
    )

    @Query("DELETE FROM houses WHERE id = :houseId")
    suspend fun deleteHouse(houseId: Int)
}
