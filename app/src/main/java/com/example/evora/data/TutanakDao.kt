
package com.example.evora.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TutanakDao {

    @Insert
    suspend fun insertTutanak(tutanak: TutanakEntity)

    @Query(
        """
        SELECT * FROM tutanaklar
        ORDER BY kayitTarihi DESC
        """
    )
    suspend fun getAllTutanaklar(): List<TutanakEntity>

    @Query("DELETE FROM tutanaklar WHERE id = :tutanakId")
    suspend fun deleteTutanak(tutanakId: Int)
}
