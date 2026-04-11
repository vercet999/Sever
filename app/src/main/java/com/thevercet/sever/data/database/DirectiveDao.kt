package com.thevercet.sever.data.database

import androidx.room.*
import com.thevercet.sever.data.local.Directive
import kotlinx.coroutines.flow.Flow

@Dao
interface DirectiveDao {
    @Query("SELECT * FROM directives ORDER BY createdAt DESC")
    fun getAllDirectives(): Flow<List<Directive>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDirective(directive: Directive)

    @Update
    suspend fun updateDirective(directive: Directive)

    @Delete
    suspend fun deleteDirective(directive: Directive)

    @Query("DELETE FROM directives WHERE id = :id")
    suspend fun deleteDirectiveById(id: Int)

    @Query("SELECT * FROM directives WHERE id = :id")
    fun getDirectiveById(id: Int): Flow<Directive?>
}
