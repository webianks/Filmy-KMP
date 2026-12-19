package com.webianks.filmy.shared.di

import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.core.datastore.SessionStore
import com.webianks.filmy.core.domain.crash_reporting.CrashReporter
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.lists.UserListsRepository
import com.webianks.filmy.core.domain.session.SessionRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.network.RequestLocale
import com.webianks.filmy.core.network.TmdbConfig
import com.webianks.filmy.feature.search.domain.RecentSearchesRepository
import com.webianks.filmy.feature.search.domain.SearchRepository
import com.webianks.filmy.feature.search.presentation.SearchViewModel
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.account.domain.AccountSettingsRepository
import com.webianks.filmy.feature.account.domain.AuthRepository
import com.webianks.filmy.feature.account.domain.OnboardingRepository
import com.webianks.filmy.feature.account.presentation.CollectionsViewModel
import com.webianks.filmy.feature.account.presentation.ListDetailsViewModel
import com.webianks.filmy.feature.account.presentation.LoginViewModel
import com.webianks.filmy.feature.account.presentation.MyListsViewModel
import com.webianks.filmy.feature.account.presentation.OnboardingViewModel
import com.webianks.filmy.feature.account.presentation.SettingsViewModel
import com.webianks.filmy.feature.browse.domain.BrowseRepository
import com.webianks.filmy.feature.details.domain.DetailsRepository
import com.webianks.filmy.feature.details.domain.RatingsRepository
import com.webianks.filmy.feature.details.presentation.FranchiseViewModel
import com.webianks.filmy.feature.details.presentation.GalleryViewModel
import com.webianks.filmy.feature.details.presentation.MediaDetailsViewModel
import com.webianks.filmy.feature.details.presentation.SeasonViewModel
import com.webianks.filmy.feature.browse.presentation.DiscoverViewModel
import com.webianks.filmy.feature.browse.presentation.MoviesViewModel
import com.webianks.filmy.feature.browse.presentation.ShowsViewModel
import com.webianks.filmy.feature.people.domain.PeopleRepository
import com.webianks.filmy.feature.people.presentation.CastCrewViewModel
import com.webianks.filmy.feature.people.presentation.FilmographyViewModel
import com.webianks.filmy.feature.people.presentation.PeopleViewModel
import com.webianks.filmy.feature.people.presentation.PersonDetailsViewModel
import io.ktor.client.HttpClient
import org.koin.core.parameter.parametersOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.koinApplication

// Resolves everything the app binds, so a missing binding fails here instead of at runtime.
// Nothing is read or written: Room, DataStore and Ktor only touch disk or network when used.
fun assertCoreGraphResolves(platform: KoinAppDeclaration = {}) {
    val app = koinApplication {
        platform()
        modules(appModule)
    }
    try {
        with(app.koin) {
            get<CrashReporter>()
            get<HttpClient>()
            get<RequestLocale>()
            get<TmdbConfig>()
            get<FilmyPreferences>()
            get<SessionStore>()
            get<LibraryRepository>()
            get<SessionRepository>()
            get<UserListsRepository>()
            get<AccountSyncRepository>()
            get<SearchRepository>()
            get<RecentSearchesRepository>()
            get<SearchViewModel>()
            get<PeopleRepository>()
            get<PeopleViewModel>()
            get<CastCrewViewModel> { parametersOf(1399, MediaType.TV) }
            get<PersonDetailsViewModel> { parametersOf(287) }
            get<FilmographyViewModel> { parametersOf(287, MediaType.MOVIE) }
            get<BrowseRepository>()
            get<MoviesViewModel>()
            get<ShowsViewModel>()
            get<DiscoverViewModel> { parametersOf(MediaType.TV, null, null) }
            get<AuthRepository>()
            get<AccountSettingsRepository>()
            get<OnboardingRepository>()
            get<LoginViewModel>()
            get<SettingsViewModel>()
            get<CollectionsViewModel>()
            get<MyListsViewModel>()
            get<ListDetailsViewModel> { parametersOf(1) }
            get<DetailsRepository>()
            get<RatingsRepository>()
            get<MediaDetailsViewModel> { parametersOf(550, MediaType.MOVIE) }
            get<SeasonViewModel> { parametersOf(1399, 1) }
            get<GalleryViewModel> { parametersOf(550, MediaType.MOVIE) }
            get<FranchiseViewModel> { parametersOf(10) }
        }
    } finally {
        app.close()
    }
}
