package com.thevercet.sever.data.repository

import com.thevercet.sever.data.database.DirectiveDao
import com.thevercet.sever.data.local.DirectiveEntity
import kotlinx.coroutines.flow.Flow

class DirectiveRepository(private val directiveDao: DirectiveDao) {
    val allDirectives: Flow<List<DirectiveEntity>> = directiveDao.getAllDirectives()

    suspend fun insert(directive: DirectiveEntity) {
        directiveDao.insertDirective(directive)
    }

    suspend fun update(directive: DirectiveEntity) {
        directiveDao.updateDirective(directive)
    }

    suspend fun delete(directive: DirectiveEntity) {
        directiveDao.deleteDirective(directive)
    }

    suspend fun getDirectiveById(id: Int): DirectiveEntity? {
        return directiveDao.getDirectiveById(id)
    }
}
