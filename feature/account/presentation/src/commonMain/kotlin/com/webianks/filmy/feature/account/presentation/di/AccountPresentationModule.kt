package com.webianks.filmy.feature.account.presentation.di

import com.webianks.filmy.feature.account.presentation.CollectionsViewModel
import com.webianks.filmy.feature.account.presentation.ListDetailsViewModel
import com.webianks.filmy.feature.account.presentation.LoginViewModel
import com.webianks.filmy.feature.account.presentation.MyListsViewModel
import com.webianks.filmy.feature.account.presentation.OnboardingViewModel
import com.webianks.filmy.feature.account.presentation.SettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val accountPresentationModule: Module = module {
    viewModelOf(::LoginViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::CollectionsViewModel)
    viewModelOf(::MyListsViewModel)
    viewModel { (listId: Int) -> ListDetailsViewModel(listId, get(), get()) }
}
