package com.webianks.filmy.feature.people.presentation.di

import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.people.presentation.CastCrewViewModel
import com.webianks.filmy.feature.people.presentation.FilmographyViewModel
import com.webianks.filmy.feature.people.presentation.PeopleViewModel
import com.webianks.filmy.feature.people.presentation.PersonDetailsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val peoplePresentationModule: Module = module {
    viewModelOf(::PeopleViewModel)
    viewModel { (mediaId: Int, type: MediaType) -> CastCrewViewModel(mediaId, type, get()) }
    viewModel { (personId: Int) -> PersonDetailsViewModel(personId, get()) }
    viewModel { (personId: Int, type: MediaType) -> FilmographyViewModel(personId, type, get()) }
}
