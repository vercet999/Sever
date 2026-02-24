package com.thevercet.sever.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.thevercet.sever.domain.model.AppInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.InputStreamReader
import javax.inject.Inject

@HiltViewModel
class AppDrawerViewModel @Inject constructor(application: Application) : AndroidViewModel(application) {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _selectedApps = MutableStateFlow<Set<AppInfo>>(emptySet())
    val selectedApps = _selectedApps.asStateFlow()

    private val _monitoredApps = MutableStateFlow<List<String>>(emptyList())

    private val appCategories = mutableMapOf<String, String>()


    val filteredApps = combine(_searchQuery, _apps, _monitoredApps) { query, apps, monitored ->
        val monitoredPackageNames = monitored.toSet()
        val allApps = apps.filter { it.packageName !in monitoredPackageNames }
        if (query.isBlank()) {
            allApps
        } else {
            allApps.filter { it.name.contains(query, ignoreCase = true) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            loadAppCategories()
            loadInstalledApps()
        }
    }

    fun setMonitoredApps(monitoredApps: List<String>) {
        _monitoredApps.value = monitoredApps
    }

    private fun loadAppCategories() {
        try {
            val inputStream = getApplication<Application>().assets.open("app_categories.json")
            val reader = InputStreamReader(inputStream)
            val type = object : TypeToken<Map<String, String>>() {}.type
            val categories: Map<String, String> = Gson().fromJson(reader, type)
            appCategories.putAll(categories)
        } catch (e: Exception) {
            // Handle exception
        }
    }

    private fun loadInstalledApps() {
        val pm = getApplication<Application>().packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val allApps = pm.queryIntentActivities(intent, 0)
        val appList = mutableListOf<AppInfo>()
        for (resolveInfo in allApps) {
            val packageName = resolveInfo.activityInfo.packageName
            val category = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ApplicationInfo.getCategoryTitle(getApplication(), resolveInfo.activityInfo.applicationInfo.category)?.toString()
            } else {
                null
            }

            val app = AppInfo(
                name = resolveInfo.loadLabel(pm).toString(),
                icon = resolveInfo.loadIcon(pm),
                packageName = packageName,
                category = category ?: appCategories[packageName] ?: "General"
            )
            appList.add(app)
        }
        _apps.value = appList.sortedBy { it.name }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onAppToggled(app: AppInfo) {
        _selectedApps.value = if (_selectedApps.value.contains(app)) {
            _selectedApps.value - app
        } else {
            _selectedApps.value + app
        }
    }
}