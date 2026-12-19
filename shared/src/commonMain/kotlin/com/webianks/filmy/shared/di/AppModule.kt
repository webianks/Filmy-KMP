package com.webianks.filmy.shared.di

import com.webianks.filmy.core.data.di.dataModule
import com.webianks.filmy.core.database.di.databaseModule
import com.webianks.filmy.core.datastore.di.datastoreModule
import com.webianks.filmy.core.network.di.networkModule
import com.webianks.filmy.feature.account.data.di.accountDataModule
import com.webianks.filmy.feature.account.presentation.di.accountPresentationModule
import com.webianks.filmy.feature.browse.data.di.browseDataModule
import com.webianks.filmy.feature.details.data.di.detailsDataModule
import com.webianks.filmy.feature.details.presentation.di.detailsPresentationModule
import com.webianks.filmy.feature.browse.presentation.di.browsePresentationModule
import com.webianks.filmy.feature.people.data.di.peopleDataModule
import com.webianks.filmy.feature.people.presentation.di.peoplePresentationModule
import com.webianks.filmy.feature.search.data.di.searchDataModule
import com.webianks.filmy.feature.search.presentation.di.searchPresentationModule
import org.koin.core.module.Module
import org.koin.dsl.module

expect val platformAppModule: Module

val appModule = module {
    includes(
        platformAppModule,
        networkModule,
        databaseModule,
        datastoreModule,
        dataModule,
        searchDataModule,
        searchPresentationModule,
        peopleDataModule,
        peoplePresentationModule,
        browseDataModule,
        browsePresentationModule,
        accountDataModule,
        accountPresentationModule,
        detailsDataModule,
        detailsPresentationModule
    )
}
