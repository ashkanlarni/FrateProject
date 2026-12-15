package app.frate.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.graphics.ImageBitmap
import app.frate.Draft
import app.frate.FrateRepository
import app.frate.Person
import app.frate.PostView
import app.frate.Profile
import app.frate.SkillTrend
import app.frate.WeeklyPrompt

sealed interface Screen {
    data object Feed : Screen
    data object Search : Screen
    data object Upload : Screen
    data object You : Screen
    data class Post(val id: String) : Screen
    data class Profile(val userId: String) : Screen
}

class FrateStore(
    private val repository: FrateRepository,
    val pickPhoto: () -> ImageBitmap?,
) {
    private var generation by mutableStateOf(0)
    var stack by mutableStateOf(listOf<Screen>(Screen.Feed))
        private set
    var dark by mutableStateOf(false)
    var notice by mutableStateOf<String?>(null)
        private set
    val photos: SnapshotStateMap<String, ImageBitmap> = androidx.compose.runtime.mutableStateMapOf()

    val screen: Screen get() = stack.last()

    fun tab(screen: Screen) {
        stack = listOf(screen)
        notice = null
    }

    fun open(screen: Screen) {
        stack = stack + screen
        notice = null
    }

    fun back() {
        if (stack.size > 1) stack = stack.dropLast(1)
        notice = null
    }

    fun toggleDark() {
        dark = !dark
    }

    fun feed(): List<PostView> = watch { repository.feed() }

    fun post(id: String): PostView = watch { repository.post(id) }

    fun profile(userId: String): Profile = watch { repository.profile(userId) }

    fun search(query: String): List<Person> = watch { repository.search(query) }

    fun viewerId(): String = watch { repository.viewerId }

    fun prompt(): WeeklyPrompt = watch { repository.prompt }

    fun trend(): SkillTrend = watch { repository.skillTrend() }

    fun toggleFollow(userId: String, following: Boolean) = change { repository.setFollowing(userId, following) }

    fun rate(postId: String, scores: Map<String, Float>) = change { repository.rate(postId, scores) }

    fun comment(postId: String, body: String, axisKey: String?) = change { repository.comment(postId, body, axisKey) }

    fun publish(draft: Draft, bitmap: ImageBitmap?) {
        try {
            val id = repository.publish(draft)
            val upload = draft.artwork as? app.frate.Artwork.Upload
            if (bitmap != null && upload != null) photos[upload.id] = bitmap
            generation++
            open(Screen.Post(id))
        } catch (error: IllegalStateException) {
            notice = error.message
        }
    }

    fun newImageId(): String = "img-${++imageSequence}"

    private var imageSequence = 0

    private fun <T> watch(block: () -> T): T {
        if (generation < 0) return block()
        return block()
    }

    private fun change(block: () -> Unit) {
        try {
            block()
            generation++
            notice = null
        } catch (error: IllegalStateException) {
            notice = error.message
        }
    }
}
