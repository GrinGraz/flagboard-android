package cl.gringraz.flagboard_android.ui

import android.content.Context
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.gringraz.flagboard_android.R
import cl.gringraz.flagboard_android.data.models.FeatureFlag
import cl.gringraz.flagboard_android.data.models.Param
import cl.gringraz.flagboard_android.presentation.FlagboardInternal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale

@Composable
internal fun AppTopBar(context: Context) {
    TopAppBar(
        // Black background extends behind the status bar; content is laid out below it.
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        backgroundColor = Color.Black,
        contentColor = Color.White,
        title = { Text(text = "Flagboard") },
        navigationIcon = {
            IconButton(onClick = { (context as ComponentActivity).finish() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            }
        }
    )
}

@Composable
internal fun FlagList(textState: MutableState<TextFieldValue>) {
    val context = LocalContext.current
    var flags: List<FeatureFlag> by remember { mutableStateOf(emptyList()) }
    var isInitialLoading by remember { mutableStateOf(true) }
    var toggleCount by remember { mutableIntStateOf(0) }
    val searchedText = textState.value.text
    LaunchedEffect(searchedText) {
        var loaded: List<FeatureFlag>
        do {
            val startCount = toggleCount
            loaded = withContext(Dispatchers.Default) { FlagboardInternal.getFlags() }
        } while (startCount != toggleCount)
        flags = loaded
        isInitialLoading = false
    }
    val filteredList: List<FeatureFlag> by remember(textState) {
        derivedStateOf {
            val query = textState.value.text
            if (query.isEmpty()) flags
            else flags.filter { filter(it.param.key.value, query) }
        }
    }
    val onBooleanChange: (String, Boolean) -> Unit = remember {
        { key, checked ->
            FlagboardInternal.save(key, checked)
            toggleCount++
            flags = flags.map { flag ->
                if (flag is FeatureFlag.BooleanFlag && flag.param.key.value == key) {
                    FeatureFlag.BooleanFlag(flag.param.copy(value = checked))
                } else {
                    flag
                }
            }
        }
    }
    if (isInitialLoading) {
        InitialLoader()
        return
    }
    // The list scrolls behind the navigation bar, but the last item can always be scrolled above
    // it (and above the keyboard while searching).
    val bottomInset = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
        .asPaddingValues()
        .calculateBottomPadding()
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 8.dp + bottomInset),
    ) {
        itemsIndexed(
            items = filteredList,
            key = { _, item -> item.param.key.value },
            contentType = { _, item -> item::class },
        ) { index, item ->
            when (item) {
                is FeatureFlag.BooleanFlag -> ItemRow(
                    param = item.param,
                    onCheckedChange = { checked -> onBooleanChange(item.param.key.value, checked) },
                )
                is FeatureFlag.NumberFlag  -> ItemRow(param = item.param, onRowClick = {
                    context.showToast(item.param.value.toString())
                })
                is FeatureFlag.JsonFlag    -> ItemRow(param = item.param, onRowClick = {
                    context.showToast(item.param.value.toString())
                })
                is FeatureFlag.StringFlag  -> ItemRow(param = item.param, onRowClick = {
                    context.showToast(item.param.value)
                })
                is FeatureFlag.UnknownFlag -> ItemRow(param = item.param, onRowClick = {
                    context.showToast(item.param.value.toString())
                })
            }
            if (index < filteredList.lastIndex) Divider(color = Color.LightGray, thickness = 0.5.dp)
        }
    }
}

private const val LOADER_DELAY_MS = 200L

@Composable
private fun InitialLoader() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(LOADER_DELAY_MS)
        visible = true
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (visible) CircularProgressIndicator()
    }
}

fun filter(flagName: String, term: String): Boolean {
    return flagName.lowercase(Locale.getDefault()).contains(term.lowercase(Locale.getDefault()))
}

@Suppress("UNCHECKED_CAST")
@Composable
internal fun ItemRow(
    modifier: Modifier = Modifier,
    param: Param<*>,
    onRowClick: () -> Unit = {},
    onCheckedChange: (Boolean) -> Unit = {},
) {
    val rowModifier = modifier
        .fillMaxWidth()
        .clickable(onClick = onRowClick)
        .padding(PaddingValues(vertical = 12.dp))

    Row(modifier = rowModifier, verticalAlignment = Alignment.CenterVertically) {
        AddIcon(param = param)
        Text(text = param.key.value, fontSize = 16.sp, modifier = Modifier
            .weight(1f)
            .padding(start = 12.dp))
        if ((param.value as? Boolean) != null) {
            AddSwitch(param = param as Param<Boolean>, onCheckedChange = onCheckedChange)
        }
    }
}



@Composable
fun SearchView(state: MutableState<TextFieldValue>) {
    TextField(
        value = state.value,
        onValueChange = { value ->
            state.value = value
        },
        modifier = Modifier
            .fillMaxWidth(),
        textStyle = TextStyle(color = Color.White, fontSize = 18.sp),
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = "",
                modifier = Modifier
                    .padding(15.dp)
                    .size(24.dp)
            )
        },
        trailingIcon = {
            if (state.value != TextFieldValue("")) {
                IconButton(
                    onClick = {
                        state.value =
                            TextFieldValue("") // Remove text from TextField when you press the 'X' icon
                    }
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "",
                        modifier = Modifier
                            .padding(15.dp)
                            .size(24.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = RectangleShape, // The TextFiled has rounded corners top left and right by default
        colors = TextFieldDefaults.textFieldColors(
            textColor = Color.White,
            cursorColor = Color.White,
            leadingIconColor = Color.White,
            trailingIconColor = Color.White,
            backgroundColor = Color.DarkGray,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        )
    )
}

@Composable
private fun AddSwitch(param: Param<Boolean>, onCheckedChange: (Boolean) -> Unit) {
    Switch(checked = param.value, onCheckedChange = onCheckedChange)
}

@Composable
private fun AddIcon(param: Param<*>) {
    val icon = when (param.value) {
        is Boolean    -> R.drawable.ic_boolean
        is String     -> R.drawable.ic_abc
        is Int        -> R.drawable.ic_number
        is JSONObject -> R.drawable.ic_json
        else          -> R.drawable.ic_number
    }
    Icon(painter = painterResource(id = icon), contentDescription = null)
}

private fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
