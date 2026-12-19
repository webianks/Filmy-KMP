package com.webianks.filmy.feature.account.data

import com.webianks.filmy.core.data.network.safeCall
import com.webianks.filmy.feature.account.domain.OnboardingRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException

// The shared client only adds TMDB's token and locale for TMDB's own host, so it can ask ipwho.is too.
internal class KtorOnboardingRepository(private val client: HttpClient) : OnboardingRepository {

    override suspend fun trendingPosterPaths(): List<String> =
        safeCall { client.get("trending/movie/day").body<TrendingPageDto>() }
            .results.mapNotNull { it.posterPath?.takeIf { path -> path.isNotBlank() } }

    override suspend fun detectCountry(): String? = try {
        client.get(IP_LOOKUP_URL).body<IpLocationDto>()
            .takeIf { it.success }
            ?.countryCode?.trim()?.uppercase()
            ?.takeIf { code -> code.length == 2 && code.all(Char::isLetter) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val IP_LOOKUP_URL = "https://ipwho.is/"
    }
}
