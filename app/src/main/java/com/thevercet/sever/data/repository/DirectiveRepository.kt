package com.thevercet.sever.data.repository

import com.thevercet.sever.data.database.DailyReportDao
import com.thevercet.sever.data.database.DirectiveDao
import com.thevercet.sever.data.local.DailyReport
import com.thevercet.sever.data.local.Directive
import kotlinx.coroutines.flow.Flow

class DirectiveRepository(
    private val directiveDao: DirectiveDao,
    private val dailyReportDao: DailyReportDao
) {

    fun getAllDirectives(): Flow<List<Directive>> = directiveDao.getAllDirectives()

    fun getDirectiveById(id: Int): Flow<Directive?> = directiveDao.getDirectiveById(id)

    fun getReportsForDirective(directiveId: Int): Flow<List<DailyReport>> =
        dailyReportDao.getReportsForDirective(directiveId)

    fun getAllReports(): Flow<List<DailyReport>> = dailyReportDao.getAllReports()

    suspend fun getReportsForDirectiveSnapshot(directiveId: Int): List<DailyReport> =
        dailyReportDao.getReportsForDirectiveSnapshot(directiveId)

    suspend fun getAllReportsSnapshot(): List<DailyReport> =
        dailyReportDao.getAllReportsSnapshot()

    suspend fun getReportForCycle(directiveId: Int, cycleDate: Long): DailyReport? =
        dailyReportDao.getReportForCycle(directiveId, cycleDate)

    suspend fun insertDailyReport(report: DailyReport): Long =
        dailyReportDao.insertReport(report)

    suspend fun insertDailyReports(reports: List<DailyReport>) {
        if (reports.isNotEmpty()) {
            dailyReportDao.insertReports(reports)
        }
    }

    suspend fun addDirective(directive: Directive): Int {
        return directiveDao.insertDirective(directive).toInt()
    }

    suspend fun getAllDirectivesSnapshot(): List<Directive> = directiveDao.getAllDirectivesSnapshot()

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
