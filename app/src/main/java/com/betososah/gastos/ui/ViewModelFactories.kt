package com.betososah.gastos.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.betososah.gastos.GastosApplication
import com.betososah.gastos.di.AppContainer
import com.betososah.gastos.ui.dashboard.DashboardViewModel
import com.betososah.gastos.ui.entry.EntryViewModel
import com.betososah.gastos.ui.history.HistoryViewModel
import com.betososah.gastos.ui.labels.LabelsViewModel
import com.betososah.gastos.ui.stats.StatsViewModel

private fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GastosApplication).container

object GastosViewModelFactories {
    val dashboard = viewModelFactory {
        initializer { DashboardViewModel(container().expenseRepository) }
    }
    val history = viewModelFactory {
        initializer { HistoryViewModel(container().expenseRepository) }
    }
    val entry = viewModelFactory {
        initializer {
            val c = container()
            EntryViewModel(c.expenseRepository, c.categoryRepository, c.frequencyRepository)
        }
    }
    val stats = viewModelFactory {
        initializer {
            val c = container()
            StatsViewModel(c.expenseRepository, c.frequencyRepository)
        }
    }
    val labels = viewModelFactory {
        initializer {
            val c = container()
            LabelsViewModel(c.categoryRepository, c.frequencyRepository)
        }
    }
}
