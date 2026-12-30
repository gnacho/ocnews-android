package app.ocnews.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import kotlinx.coroutines.delay

private const val MENU_ANIM_MS = 120

// Dropdown menu in a full-screen modal window.
//
// Every way of closing it (a tap outside the card, the system back gesture, a tap
// on the card that is not an item) collapses it with the same fade and scale
// animation, and nothing underneath reacts: the tap or the back press never
// reaches the screen behind, which stays exactly as it was.
@Composable
fun AppMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    topOffset: Dp = 0.dp,
    endPadding: Dp = 8.dp,
    maxWidth: Dp = 320.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    // The window stays mounted while the card animates out.
    var mounted by remember { mutableStateOf(false) }
    // Drives the enter/exit animation. It is internal on purpose, so the exit
    // animation always plays even if the caller switches other state at the same
    // time (opening a screen, changing a setting...).
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(expanded) {
        if (expanded) {
            mounted = true
            visible = false
            // Give the window one frame so the enter animation is visible.
            withFrameNanos { }
            visible = true
        } else if (mounted) {
            visible = false
            delay(MENU_ANIM_MS.toLong())
            mounted = false
        }
    }
    if (!mounted) return

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = false,
            // Back is handled by the dialog window itself: it only collapses the
            // menu and never reaches the screen behind.
            dismissOnBackPress = true,
        ),
    ) {
        val view = LocalView.current
        SideEffect {
            // No dim behind the menu: it is a dropdown, not a dialog.
            (view.parent as? DialogWindowProvider)?.window?.setDimAmount(0f)
        }
        Box(Modifier.fillMaxSize()) {
            // Scrim: consumes every tap outside the card and only collapses the menu.
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
                    .pointerInput(Unit) {
                        detectTapGestures { onDismissRequest() }
                    },
            )
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(MENU_ANIM_MS)) +
                    scaleIn(tween(MENU_ANIM_MS), initialScale = 0.9f, transformOrigin = TransformOrigin(1f, 0f)),
                exit = fadeOut(tween(MENU_ANIM_MS)) +
                    scaleOut(tween(MENU_ANIM_MS), targetScale = 0.9f, transformOrigin = TransformOrigin(1f, 0f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    // topOffset is already in root coordinates (the caller
                    // measures the anchor with positionInRoot), so no extra
                    // status bar inset goes on top: it doubled the gap.
                    .padding(top = topOffset, end = endPadding),
            ) {
                Surface(
                    modifier = modifier.widthIn(max = maxWidth),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 3.dp,
                    shadowElevation = 6.dp,
                ) {
                    Column(
                        modifier = Modifier
                            // Hug the longest label instead of filling the whole
                            // 320dp card: the menu rows fill the width they are
                            // given, so without a fixed intrinsic width the card
                            // leaves a wide empty area to the right of the text.
                            // The label padding stays the same on both sides.
                            .width(IntrinsicSize.Max)
                            // A tap on the card itself, outside its items, also
                            // collapses the menu. Item clicks consume the tap first.
                            // The detector goes before the padding so the padded
                            // area counts as part of the card.
                            .pointerInput(Unit) {
                                detectTapGestures { onDismissRequest() }
                            }
                            .padding(vertical = 4.dp),
                        content = content,
                    )
                }
            }
        }
    }
}
