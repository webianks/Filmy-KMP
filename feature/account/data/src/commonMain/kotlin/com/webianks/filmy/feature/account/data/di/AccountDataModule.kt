package com.webianks.filmy.feature.account.data.di

import com.webianks.filmy.feature.account.data.DataStoreAccountSettingsRepository
import com.webianks.filmy.feature.account.data.KtorAuthRepository
import com.webianks.filmy.feature.account.data.KtorOnboardingRepository
import com.webianks.filmy.feature.account.domain.AccountSettingsRepository
import com.webianks.filmy.feature.account.domain.AuthRepository
import com.webianks.filmy.feature.account.domain.OnboardingRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val accountDataModule: Module = module {
    single<AuthRepository> { KtorAuthRepository(get(), get(), get()) }
    single<AccountSettingsRepository> { DataStoreAccountSettingsRepository(get()) }
    single<OnboardingRepository> { KtorOnboardingRepository(get()) }
}
