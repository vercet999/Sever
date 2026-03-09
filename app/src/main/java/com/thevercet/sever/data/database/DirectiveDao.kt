package com.thevercet.sever.data.database

import androidx.room.*
import com.thevercet.sever.data.local.DirectiveEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DirectiveDao {
    @Query("SELECT * FROM directives ORDER BY createdAt DESC")
    fun getAllDirectives(): Flow<List<DirectiveEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDirective(directive: DirectiveEntity)

    @Update
    suspend fun updateDirective(directive: DirectiveEntity)

    @Delete
    suspend fun deleteDirective(directive: DirectiveEntity)

    @Query("SELECT * FROM directives WHERE id = :id")
    suspend fun getDirectiveById(id: Int): DirectiveEntity?
}
