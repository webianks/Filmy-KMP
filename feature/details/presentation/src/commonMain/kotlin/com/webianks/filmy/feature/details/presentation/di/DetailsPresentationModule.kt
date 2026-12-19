package com.webianks.filmy.feature.details.presentation.di

import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.details.presentation.FranchiseViewModel
import com.webianks.filmy.feature.details.presentation.GalleryViewModel
import com.webianks.filmy.feature.details.presentation.MediaDetailsViewModel
import com.webianks.filmy.feature.details.presentation.SeasonViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val detailsPresentationModule: Module = module {
    viewModel { (id: Int, type: MediaType) ->
        MediaDetailsViewModel(id, type, get(), get(), get(), get(), get(), get())
    }
    viewModel { (showId: Int, seasonNumber: Int) -> SeasonViewModel(showId, seasonNumber, get(), get()) }
    viewModel { (id: Int, type: MediaType) -> GalleryViewModel(id, type, get()) }
    viewModel { (franchiseId: Int) -> FranchiseViewModel(franchiseId, get()) }
}
