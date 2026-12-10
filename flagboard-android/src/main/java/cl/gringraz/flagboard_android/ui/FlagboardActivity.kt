package cl.gringraz.flagboard_android.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.Scaffold
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import cl.gringraz.flagboard_android.ui.theme.FlagboardTheme

internal class FlagboardActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Same edge-to-edge behavior on every API level, regardless of the host app's targetSdk.
        // Dark style = light status bar icons over the black top bar.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        setContent {
            val textState = remember { mutableStateOf(TextFieldValue("")) }
            FlagboardTheme {
                Scaffold(
                    topBar = { AppTopBar(context = this) },
                    // Insets are handled explicitly: top by AppTopBar, bottom by FlagList,
                    // horizontal (cutout / side navigation bar) by the content Box.
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                ) {
                    Box(
                        modifier = Modifier
                            .padding(it)
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    ) {
                        Column {
                            SearchView(textState)
                            FlagList(textState)
                        }
                    }
                }
            }
        }
    }

    internal companion object {
        fun openFlagBoard(context: Context?) {
            if (context != null) {
                val intent = Intent(context, FlagboardActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(intent)
            }
        }
    }
}
