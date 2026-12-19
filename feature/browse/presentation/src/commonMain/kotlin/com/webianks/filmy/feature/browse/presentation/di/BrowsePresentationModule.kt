package com.webianks.filmy.feature.browse.presentation.di

import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.browse.presentation.DiscoverViewModel
import com.webianks.filmy.feature.browse.presentation.MoviesViewModel
import com.webianks.filmy.feature.browse.presentation.ShowsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val browsePresentationModule: Module = module {
    viewModelOf(::MoviesViewModel)
    viewModelOf(::ShowsViewModel)
    viewModel { (type: MediaType, keywordId: Int?, keywordName: String?) ->
        DiscoverViewModel(type, keywordId, keywordName, get())
    }
}
