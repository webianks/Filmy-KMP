package com.webianks.filmy.feature.search.presentation.di

import com.webianks.filmy.feature.search.presentation.SearchViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val searchPresentationModule: Module = module {
    viewModelOf(::SearchViewModel)
}
