package com.thevercet.sever.data.repository

import com.thevercet.sever.data.database.DirectiveDao
import com.thevercet.sever.data.local.Directive
import kotlinx.coroutines.flow.Flow

class DirectiveRepository(private val directiveDao: DirectiveDao) {
    
    fun getAllDirectives(): Flow<List<Directive>> = directiveDao.getAllDirectives()

    fun getDirectiveById(id: Int): Flow<Directive?> = directiveDao.getDirectiveById(id)

    suspend fun addDirective(directive: Directive) {
        directiveDao.insertDirective(directive)
    }

    suspend fun updateDirective(directive: Directive) {
        directiveDao.updateDirective(directive)
    }

    suspend fun deleteDirective(directive: Directive) {
        directiveDao.deleteDirective(directive)
    }

    suspend fun deleteDirectiveById(id: Int) {
        directiveDao.deleteDirectiveById(id)
    }
}