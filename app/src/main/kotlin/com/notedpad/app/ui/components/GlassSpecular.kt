package com.notedpad.app.ui.components

import android.content.Context
import android.graphics.RuntimeShader
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// Default diagonal light angle (~-135 deg, top-start to bottom-end).
const val DEFAULT_GLASS_LIGHT_ANGLE_RAD = -2.3561945f

val LocalGlassLightAngle = staticCompositionLocalOf { DEFAULT_GLASS_LIGHT_ANGLE_RAD }

// Ported & adapted (MIT) from styropyr0/PrismalAGSL:
// rounded_rect_sdf.agsl + ambient_specular.agsl — restricted to rim stroke via drawOutline.
private const val AMBIENT_SPECULAR_AGSL = """
uniform float2 size;
uniform float4 cornerRadii;
uniform float2 lightDir;
uniform float falloff;
uniform float peakAlpha;
uniform float backAlpha;
uniform float baseAlpha;

float prismalCornerRadiusAt(float2 coord, float4 radii) {
    if (coord.x >= 0.0) {
        if (coord.y <= 0.0) return radii.y;
        else return radii.z;
    } else {
        if (coord.y <= 0.0) return radii.x;
        else return radii.w;
    }
}

float2 prismalGradSdRoundRect(float2 coord, float2 halfSize, float radius) {
    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
    if (cornerCoord.x >= 0.0 || cornerCoord.y >= 0.0) {
        float2 clamped = max(cornerCoord, 0.0);
        float len = length(clamped);
        if (len > 0.0001) {
            return sign(coord) * (clamped / len);
        }
    }
    float gradX = step(cornerCoord.y, cornerCoord.x);
    return sign(coord) * float2(gradX, 1.0 - gradX);
}

half4 main(float2 coord) {
    float2 halfSize = max(size * 0.5, float2(1.0));
    float2 centeredCoord = coord - halfSize;
    float radius = min(prismalCornerRadiusAt(centeredCoord, cornerRadii), min(halfSize.x, halfSize.y));
    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 grad = prismalGradSdRoundRect(centeredCoord, halfSize, gradRadius);
    float d = dot(grad, lightDir);
    float front = pow(max(d, 0.0), falloff);
    float back = pow(max(-d, 0.0), falloff + 0.5);
    float a = clamp(baseAlpha + front * (peakAlpha - baseAlpha) + back * (backAlpha - baseAlpha), 0.0, 1.0);
    return half4(a, a, a, a);
}
"""

/**
 * Provides a single lifecycle-aware light angle driven by device tilt.
 *
 * Adapted (Apache-2.0) from suqi8/coui `DeviceTilt.android.kt` with `SENSOR_DELAY_UI`
 * and angle quantization to avoid unnecessary draw churn.
 */
@Composable
fun ProvideGlassTiltLight(
    reducedMotion: Boolean,
    baseAngleRad: Float = DEFAULT_GLASS_LIGHT_ANGLE_RAD,
    maxDeltaRad: Float = 0.42f,
    smoothing: Float = 0.14f,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val angleState = remember(baseAngleRad) { mutableFloatStateOf(baseAngleRad) }

    DisposableEffect(context, lifecycleOwner, reducedMotion, baseAngleRad, maxDeltaRad, smoothing) {
        if (reducedMotion || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            angleState.floatValue = baseAngleRad
            return@DisposableEffect onDispose {}
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sensorManager == null || sensor == null) {
            angleState.floatValue = baseAngleRad
            return@DisposableEffect onDispose {}
        }

        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var smoothRoll = 0f
        var initialized = false
        var registered = false
        val quantStep = 0.02f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientation)
                // orientation[2] = roll in radians; clamp softly so specular stays calm.
                val targetRoll = orientation[2].coerceIn(-1.0f, 1.0f)
                smoothRoll = if (!initialized) {
                    initialized = true
                    targetRoll
                } else {
                    smoothRoll + (targetRoll - smoothRoll) * smoothing
                }
                val rawAngle = baseAngleRad + (smoothRoll * maxDeltaRad)
                val quantized = (rawAngle / quantStep).roundToInt() * quantStep
                if (abs(quantized - angleState.floatValue) >= quantStep) {
                    angleState.floatValue = quantized
                }
            }

            override fun onAccuracyChanged(s: Sensor?, a: Int) = Unit
        }

        fun register() {
            if (!registered) {
                sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
                registered = true
            }
        }

        fun unregister() {
            if (registered) {
                sensorManager.unregisterListener(listener)
                registered = false
                initialized = false
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> register()
                Lifecycle.Event.ON_STOP -> unregister()
                else -> Unit
            }
        }
        val lifecycle = lifecycleOwner.lifecycle
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            register()
        }

        onDispose {
            lifecycle.removeObserver(observer)
            unregister()
        }
    }

    CompositionLocalProvider(
        LocalGlassLightAngle provides angleState.floatValue,
        content = content,
    )
}

@Composable
fun Modifier.glassSpecularBorder(
    shape: CornerBasedShape,
    width: Dp = 0.5.dp,
    peakAlpha: Float = 0.16f,
    backAlpha: Float = 0.09f,
    baseAlpha: Float = 0.04f,
): Modifier {
    val shader = rememberGlassRimShader()
    val angle = LocalGlassLightAngle.current
    return this.drawWithContent {
        drawContent()
        drawOutline(
            outline = shape.createOutline(size, layoutDirection, this),
            brush = buildGlassRimBrush(
                shaderHolder = shader,
                shape = shape,
                size = size,
                density = this,
                lightAngleRad = angle,
                peakAlpha = peakAlpha,
                backAlpha = backAlpha,
                baseAlpha = baseAlpha,
            ),
            style = Stroke(width = width.toPx()),
        )
    }
}

@Composable
internal fun rememberGlassRimShader(): Any? = remember {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        createAmbientSpecularShader()
    } else {
        null
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createAmbientSpecularShader(): RuntimeShader = RuntimeShader(AMBIENT_SPECULAR_AGSL)

internal fun buildGlassRimBrush(
    shaderHolder: Any?,
    shape: CornerBasedShape,
    size: Size,
    density: Density,
    lightAngleRad: Float,
    peakAlpha: Float,
    backAlpha: Float,
    baseAlpha: Float,
): Brush {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shaderHolder is RuntimeShader && size.width > 0f && size.height > 0f) {
        return updateAmbientSpecularBrush(
            shader = shaderHolder,
            shape = shape,
            size = size,
            density = density,
            lightAngleRad = lightAngleRad,
            peakAlpha = peakAlpha,
            backAlpha = backAlpha,
            baseAlpha = baseAlpha,
        )
    }
    return Brush.linearGradient(
        0f to Color.White.copy(alpha = peakAlpha),
        0.38f to Color.White.copy(alpha = baseAlpha),
        0.62f to Color.White.copy(alpha = baseAlpha),
        1f to Color.White.copy(alpha = backAlpha),
        start = Offset.Zero,
        end = Offset(size.width, size.height),
    )
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun updateAmbientSpecularBrush(
    shader: RuntimeShader,
    shape: CornerBasedShape,
    size: Size,
    density: Density,
    lightAngleRad: Float,
    peakAlpha: Float,
    backAlpha: Float,
    baseAlpha: Float,
): Brush {
    val maxR = size.minDimension * 0.5f
    val tl = shape.topStart.toPx(size, density).coerceIn(0f, maxR)
    val tr = shape.topEnd.toPx(size, density).coerceIn(0f, maxR)
    val br = shape.bottomEnd.toPx(size, density).coerceIn(0f, maxR)
    val bl = shape.bottomStart.toPx(size, density).coerceIn(0f, maxR)
    shader.setFloatUniform("size", size.width, size.height)
    shader.setFloatUniform("cornerRadii", tl, tr, br, bl)
    shader.setFloatUniform("lightDir", cos(lightAngleRad), sin(lightAngleRad))
    shader.setFloatUniform("falloff", 1.85f)
    shader.setFloatUniform("peakAlpha", peakAlpha)
    shader.setFloatUniform("backAlpha", backAlpha)
    shader.setFloatUniform("baseAlpha", baseAlpha)
    return ShaderBrush(shader)
}
