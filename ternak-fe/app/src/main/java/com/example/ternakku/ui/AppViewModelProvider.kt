package com.example.ternakku.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.TernakApp
import com.example.ternakku.ui.auth.LoginViewModel
import com.example.ternakku.ui.auth.RegisterViewModel
import com.example.ternakku.ui.hewan.detail.DetailViewModel
import com.example.ternakku.ui.hewan.form.FormViewModel
import com.example.ternakku.ui.hewan.list.ListViewModel

object AppViewModelProvider {

    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            LoginViewModel(
                authRepository = ternakApp().authRepository,
            )
        }
        initializer {
            RegisterViewModel(
                authRepository = ternakApp().authRepository,
            )
        }
        initializer {
            ListViewModel(
                hewanRepository = ternakApp().hewanRepository,
                authRepository = ternakApp().authRepository,
                sessionManager = ternakApp().sessionManager,
            )
        }
        initializer {
            DetailViewModel(
                savedStateHandle = createSavedStateHandle(),
                hewanRepository = ternakApp().hewanRepository,
            )
        }
        initializer {
            FormViewModel(
                savedStateHandle = createSavedStateHandle(),
                hewanRepository = ternakApp().hewanRepository,
            )
        }
    }
}

fun CreationExtras.ternakApp(): TernakApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApp
