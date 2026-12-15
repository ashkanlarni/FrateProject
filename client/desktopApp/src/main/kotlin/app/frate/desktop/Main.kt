package app.frate.desktop

import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import app.frate.Fixture
import app.frate.ui.FrateApp
import app.frate.ui.FrateStore
import org.jetbrains.skia.Image
import java.awt.Dimension
import javax.swing.JFileChooser

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Frate",
        state = rememberWindowState(width = 420.dp, height = 880.dp),
    ) {
        window.minimumSize = Dimension(390, 700)
        val store = remember { FrateStore(Fixture.repository(), ::pickPhoto) }
        FrateApp(store)
    }
}

private fun pickPhoto(): ImageBitmap? {
    val chooser = JFileChooser()
    chooser.dialogTitle = "Photo"
    if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return null
    return try {
        Image.makeFromEncoded(chooser.selectedFile.readBytes()).toComposeImageBitmap()
    } catch (_: Exception) {
        null
    }
}
