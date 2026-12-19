package tech.salroid.filmy.data.local.model

import org.junit.Assert.assertEquals
import org.junit.Test
import tech.salroid.filmy.di.AppModule

class ReviewResponseTest {

    private val json = AppModule.provideJson()

    @Test
    fun `reviews decode with TMDB's decimal and missing author ratings`() {
        val response = json.decodeFromString<ReviewResponse>(
            """{"id":157336,"page":1,"results":[
                {"author":"Reno","author_details":{"name":"","username":"Reno","avatar_path":null,"rating":8.0},"content":"Good","id":"a"},
                {"author":"Ann","author_details":{"username":"ann","rating":7.5},"content":"Fine","id":"b"},
                {"author":"Bo","author_details":{"username":"bo","rating":null},"content":"Ok","id":"c"}
            ],"total_pages":2,"total_results":25}"""
        )

        assertEquals(listOf("a", "b", "c"), response.results.map { it.id })
        assertEquals(listOf(8.0, 7.5, null), response.results.map { it.authorDetails?.rating })
    }
}
