package uz.mansur.speedmeter.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import uz.mansur.speedmeter.data.AppDatabase
import uz.mansur.speedmeter.data.UsageRepository

class StatsViewModel(database: AppDatabase) : ViewModel() {

    private val repo = UsageRepository(database.usageDao())

    val today = repo.observeToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val recentDays = repo.observeRecentDays(30)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val monthly = repo.observeMonthly(12)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

class StatsViewModelFactory(private val db: AppDatabase) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        StatsViewModel(db) as T
}
