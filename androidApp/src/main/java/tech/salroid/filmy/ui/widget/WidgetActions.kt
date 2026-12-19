package tech.salroid.filmy.ui.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.model.MediaType
import org.koin.mp.KoinPlatform

val movieIdKey = ActionParameters.Key<Int>("movie_id")
val movieTypeKey = ActionParameters.Key<Int>("movie_type")

/**
 * Marks a watchlist widget item as watched and drops it from the watchlist -
 * for this widget, "watched" means the item is done and should leave the
 * to-watch queue it's being shown in.
 */
class MarkWatchedAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val id = parameters[movieIdKey] ?: return
        val type = parameters[movieTypeKey] ?: return

        val koin = KoinPlatform.getKoin()
        val library = koin.get<LibraryRepository>()
        val accountSync = koin.get<AccountSyncRepository>()

        val existing = library.getItem(id, if (type == 1) MediaType.TV else MediaType.MOVIE) ?: return
        val updated = existing.copy(watched = true, watchlist = false)
        library.save(updated)

        val pushed = accountSync.pushItemState(updated, previous = existing)
        if (!pushed) {
            library.save(existing)
        }
    }
}
