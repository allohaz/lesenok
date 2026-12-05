package com.vocab.app

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

private const val FOX_N = 55
/** Лис: крутится пальцем и по нажатию, дышит, подпрыгивает при bounceKey. */
@Composable
fun FoxMascot(modifier: Modifier = Modifier, height: Dp = 200.dp, interactive: Boolean = true, bounceKey: Int = 0) {
    val scope = rememberCoroutineScope()
    val angle = remember { Animatable(0f) }
    val jump = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "fox")
    val breath by inf.animateFloat(
        0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse), label = "b"
    )
    LaunchedEffect(bounceKey) {
        if (bounceKey > 0) {
            jump.snapTo(0f)
            jump.animateTo(1f, tween(170))
            jump.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
        }
    }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val ids = remember { IntArray(FOX_N) { ctx.resources.getIdentifier("fox_r" + it.toString().padStart(2, '0'), "drawable", ctx.packageName) } }
    val ang = ((angle.value % 360f) + 360f) % 360f
    val pos = ang / 360f * FOX_N
    val i0 = pos.toInt() % FOX_N
    val i1 = (i0 + 1) % FOX_N
    val frac = pos - pos.toInt()
    var idleHop by remember { mutableStateOf(0) }
    LaunchedEffect(interactive) {
        if (!interactive) return@LaunchedEffect
        kotlinx.coroutines.delay(4000)
        while (true) {
            jump.animateTo(0.55f, tween(160)); jump.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
            kotlinx.coroutines.delay(5000L + (idleHop++ % 3) * 1500L)
        }
    }
    val w = height * 0.74f
    Box(
        modifier.size(w, height)
            .then(
                if (interactive) Modifier
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dx ->
                            scope.launch { angle.snapTo(angle.value - dx * 0.5f) }
                        }
                    }
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        scope.launch {
                            launch { jump.animateTo(1f, tween(140)); jump.animateTo(0f, spring(Spring.DampingRatioMediumBouncy)) }
                            angle.animateTo(angle.value + 360f, tween(1300, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                        }
                    }
                else Modifier
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            Modifier.align(Alignment.BottomCenter).width(w * 0.55f).height(height * 0.05f)
                .graphicsLayer { alpha = 0.18f - 0.08f * jump.value }
                .clip(CircleShape).background(Color.Black)
        )
        val lay: androidx.compose.ui.graphics.GraphicsLayerScope.() -> Unit = {
            transformOrigin = TransformOrigin(0.5f, 1f)
            val b = sin(breath * Math.PI).toFloat()
            scaleY = 1f + 0.025f * b + 0.12f * jump.value
            scaleX = 1f - 0.012f * b - 0.05f * jump.value
            translationY = -size.height * 0.18f * jump.value
        }
        Image(
            painterResource(ids[i0]), null, contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().graphicsLayer { lay() }
        )
        if (frac > 0.05f) Image(
            painterResource(ids[i1]), null, contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().graphicsLayer { lay(); alpha = frac }
        )
    }
}
