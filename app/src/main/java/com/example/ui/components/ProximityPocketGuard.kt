package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.GraphiteBg
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SkyBlue

@Composable
fun rememberProximityCovered(enabled: Boolean): Boolean {
    val context = LocalContext.current
    var isCovered by remember(enabled) { mutableStateOf(false) }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            isCovered = false
            return@DisposableEffect onDispose {}
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val proximitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        if (sensorManager == null || proximitySensor == null) {
            return@DisposableEffect onDispose {}
        }
        val threshold = proximitySensor.maximumRange.coerceAtMost(5f)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val distance = event?.values?.firstOrNull() ?: return
                isCovered = distance < threshold
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        runCatching {
            sensorManager.registerListener(listener, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        onDispose {
            runCatching { sensorManager.unregisterListener(listener) }
        }
    }
    return isCovered
}

@Composable
fun PocketGuardOverlay(
    visible: Boolean,
    onUnlockOverride: (() -> Unit)? = null
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GraphiteBg.copy(alpha = 0.94f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {} // Swallow accidental pocket touches
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(GraphiteCard)
                    .border(1.dp, CornflowerBlue.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(CornflowerBlue.copy(alpha = 0.2f))
                        .border(1.dp, SkyBlue.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Защита от случайного нажатия",
                        tint = SkyBlue,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Режим «В кармане»",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = PureWhite
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Датчик приближения закрыт. Кнопки экрана вызова временно заблокированы от случайных нажатий.",
                    fontSize = 13.sp,
                    color = Color(0xFFD6DEEC),
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
                if (onUnlockOverride != null) {
                    Spacer(Modifier.height(18.dp))
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CornflowerBlue)
                            .clickable { onUnlockOverride() }
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Разблокировать",
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
