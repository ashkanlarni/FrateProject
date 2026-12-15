package app.frate.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FeedScreen(store: FrateStore) {
    val colors = LocalFrateColors.current
    val prompt = store.prompt()
    val posts = store.feed()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 36.dp)) {
        item {
            Column(Modifier.inset().padding(top = 28.dp, bottom = 28.dp)) {
                Ink("Frate", FrateType.name)
                Spacer(Modifier.height(22.dp))
                Ink(prompt.kicker.uppercase(), FrateType.label, color = colors.mute)
                Spacer(Modifier.height(6.dp))
                Ink(prompt.title, FrateType.title)
            }
        }
        if (posts.isEmpty()) {
            item {
                Ink(
                    "Follow someone to fill the feed.",
                    FrateType.body,
                    Modifier.inset(),
                    color = colors.mute,
                )
            }
        }
        items(posts, key = { it.id }) { post ->
            PostCard(
                post = post,
                photos = store.photos,
                onOpen = { store.open(Screen.Post(post.id)) },
                onAuthor = { store.open(Screen.Profile(post.authorId)) },
            )
            Spacer(Modifier.height(40.dp))
        }
    }
}
