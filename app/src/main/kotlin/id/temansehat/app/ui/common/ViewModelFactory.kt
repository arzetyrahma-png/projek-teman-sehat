package id.temansehat.app.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.temansehat.app.TemanSehatApp
import id.temansehat.app.di.AppContainer

/**
 * Membuat factory ViewModel yang mengambil objek dari [AppContainer].
 * Contoh: `viewModel(factory = appViewModelFactory { CheckupListViewModel(it.checkupRepository, it.clock) })`.
 *
 * Container diambil dari [TemanSehatApp.instance], bukan dari APPLICATION_KEY: penyimpan ViewModel
 * per layar dari Navigation 3 tidak mengisi kunci itu, sehingga aplikasi akan berhenti.
 */
inline fun <reified VM : ViewModel> appViewModelFactory(crossinline create: (AppContainer) -> VM): ViewModelProvider.Factory =
  viewModelFactory { initializer { create(TemanSehatApp.instance.container) } }
