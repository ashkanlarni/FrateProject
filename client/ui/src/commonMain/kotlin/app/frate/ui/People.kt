package app.frate.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SearchScreen(store: FrateStore) {
    val colors = LocalFrateColors.current
    var query by remember { mutableStateOf("") }
    val people = store.search(query)
    Column(Modifier.fillMaxSize()) {
        LineField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Name",
            style = FrateType.title,
            modifier = Modifier.inset().padding(top = 28.dp),
        )
        Spacer(Modifier.height(20.dp))
        people.forEach { person ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Quiet({ store.open(Screen.Profile(person.id)) }, modifier = Modifier.weight(1f)) {
                    Ink(person.name, FrateType.name)
                }
                Quiet({ store.toggleFollow(person.id, !person.following) }) {
                    Ink(if (person.following) "Following" else "Follow", FrateType.meta, color = if (person.following) colors.mute else colors.ink)
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(store: FrateStore, userId: String) {
    val colors = LocalFrateColors.current
    val profile = store.profile(userId)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 36.dp)) {
        item {
            Quiet({ store.back() }, modifier = Modifier.inset().padding(top = 18.dp, bottom = 16.dp)) {
                Ink("Back", FrateType.meta)
            }
            Row(
                Modifier.inset().fillMaxWidth().padding(bottom = 28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Ink(profile.person.name, FrateType.title, modifier = Modifier.weight(1f))
                if (!profile.person.isSelf) {
                    Quiet({ store.toggleFollow(profile.person.id, !profile.person.following) }) {
                        Ink(
                            if (profile.person.following) "Following" else "Follow",
                            FrateType.meta,
                            color = if (profile.person.following) colors.mute else colors.ink,
                        )
                    }
                }
            }
            if (profile.posts.isEmpty()) {
                Ink("No posts yet.", FrateType.body, Modifier.inset(), color = colors.mute)
            }
        }
        items(profile.posts, key = { it.id }) { post ->
            PostCard(
                post = post,
                photos = store.photos,
                onOpen = { store.open(Screen.Post(post.id)) },
                onAuthor = {},
            )
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun YouScreen(store: FrateStore) {
    val colors = LocalFrateColors.current
    val profile = store.profile(store.viewerId())
    val trend = store.trend()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 36.dp)) {
        Ink(profile.person.name, FrateType.title, Modifier.inset().padding(top = 28.dp))
        Spacer(Modifier.height(28.dp))
        Ink("PRIVATE", FrateType.label, Modifier.inset(), color = colors.mute)
        Spacer(Modifier.height(8.dp))
        Ink("How your work is landing.", FrateType.meta, Modifier.inset(), color = colors.mute)
        Spacer(Modifier.height(18.dp))
        if (trend.series.isEmpty()) {
            Ink("Your scores appear once a post has 5 ratings.", FrateType.body, Modifier.inset(), color = colors.mute)
        } else {
            trend.series.groupBy { it.categoryTitle }.forEach { (category, axes) ->
                Ink(category.uppercase(), FrateType.label, Modifier.inset().padding(bottom = 12.dp), color = colors.mute)
                axes.forEach { series ->
                    Column(Modifier.inset().padding(bottom = 18.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Ink(series.label, FrateType.body)
                            if (series.points.size >= 2) {
                                Ink(formatDelta(series.points.last() - series.points.first()), FrateType.meta, color = colors.mute)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            series.points.forEachIndexed { index, point ->
                                val bar = 8.dp + 28.dp * (point / 5f)
                                Box(
                                    Modifier
                                        .width(8.dp)
                                        .height(bar)
                                        .background(if (index == series.points.lastIndex) colors.ink else colors.line),
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Ink("YOUR POSTS", FrateType.label, Modifier.inset().padding(bottom = 16.dp), color = colors.mute)
        profile.posts.forEach { post ->
            PostCard(
                post = post,
                photos = store.photos,
                onOpen = { store.open(Screen.Post(post.id)) },
                onAuthor = {},
            )
            Spacer(Modifier.height(40.dp))
        }
        Spacer(Modifier.height(8.dp))
        Quiet({ store.toggleDark() }, modifier = Modifier.inset().padding(bottom = 12.dp)) {
            Ink(if (store.dark) "Use light paper" else "Use dark paper", FrateType.meta, color = colors.mute)
        }
    }
}
