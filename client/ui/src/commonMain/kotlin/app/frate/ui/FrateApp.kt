package app.frate.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp

@Composable
fun FrateApp(store: FrateStore) {
    val colors = if (store.dark) DarkFrateColors else LightFrateColors
    CompositionLocalProvider(LocalFrateColors provides colors) {
        Column(
            Modifier
                .fillMaxSize()
                .background(colors.paper)
                .onPreviewKeyEvent { event ->
                    if (event.key == Key.Escape && event.type == KeyEventType.KeyUp && store.stack.size > 1) {
                        store.back()
                        true
                    } else {
                        false
                    }
                },
        ) {
            Box(Modifier.weight(1f)) {
                when (val screen = store.screen) {
                    Screen.Feed -> FeedScreen(store)
                    Screen.Search -> SearchScreen(store)
                    Screen.Upload -> UploadScreen(store)
                    Screen.You -> YouScreen(store)
                    is Screen.Post -> PostScreen(store, screen.id)
                    is Screen.Profile -> ProfileScreen(store, screen.userId)
                }
            }
            val notice = store.notice
            if (notice != null) {
                Ink(notice, FrateType.meta, Modifier.padding(horizontal = 24.dp, vertical = 8.dp), color = colors.accent)
            }
            val tab = store.screen
            if (tab is Screen.Feed || tab is Screen.Search || tab is Screen.Upload || tab is Screen.You) {
                BottomBar(tab, store::tab)
            }
        }
    }
}
