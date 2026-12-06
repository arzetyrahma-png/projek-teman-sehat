package id.temansehat.app.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.temansehat.app.TemanSehatApp
import id.temansehat.app.di.AppContainer

inline fun <reified VM : ViewModel> appViewModelFactory(crossinline create: (AppContainer) -> VM): ViewModelProvider.Factory =
  viewModelFactory { initializer { create(TemanSehatApp.instance.container) } }
