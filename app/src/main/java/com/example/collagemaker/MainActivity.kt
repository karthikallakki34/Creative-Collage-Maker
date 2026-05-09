package com.example.collagemaker

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF10131A)
                ) {
                    HackerCollageScreen(this)
                }
            }
        }
    }
}

@Composable
fun HackerCollageScreen(context: Context) {

    var spacing by remember {
        mutableFloatStateOf(8f)
    }

    var radius by remember {
        mutableFloatStateOf(20f)
    }

    var backgroundColor by remember {
        mutableStateOf(Color(0xFF10131A))
    }

    val textLayers = remember {
        mutableStateListOf(
            "MEMORIES ❤️"
        )
    }

    val images = listOf(
        R.drawable.img1,
        R.drawable.img2,
        R.drawable.img3,
        R.drawable.img4
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(12.dp)
    ) {

        Text(
            text = "Canvas Craft",
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Hacker Mode",
            color = Color.LightGray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp)
                .clip(RoundedCornerShape(radius.dp))
                .background(backgroundColor)
        ) {

            FourGridCollage(
                images = images,
                spacing = spacing.dp,
                radius = radius.dp
            )

            textLayers.forEach { text ->

                DraggableText(text)
            }
        }

        Text(
            text = "Spacing",
            color = Color.White,
            modifier = Modifier.padding(top = 16.dp)
        )

        Slider(
            value = spacing,
            onValueChange = {
                spacing = it
            },
            valueRange = 0f..40f
        )

        Text(
            text = "Radius",
            color = Color.White
        )

        Slider(
            value = radius,
            onValueChange = {
                radius = it
            },
            valueRange = 0f..60f
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),

            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            ColorButton(Color.Black) {
                backgroundColor = Color.Black
            }

            ColorButton(Color.DarkGray) {
                backgroundColor = Color.DarkGray
            }

            ColorButton(Color(0xFF1E3A8A)) {
                backgroundColor = Color(0xFF1E3A8A)
            }

            ColorButton(Color(0xFF7C3AED)) {
                backgroundColor = Color(0xFF7C3AED)
            }
        }

        Button(
            onClick = {

            },
            modifier = Modifier
                .padding(top = 20.dp)
                .align(Alignment.CenterHorizontally)
        ) {

            Icon(Icons.Default.Save, contentDescription = null)

            Text(
                text = " Save Collage"
            )
        }
    }
}

@Composable
fun FourGridCollage(
    images: List<Int>,
    spacing: androidx.compose.ui.unit.Dp,
    radius: androidx.compose.ui.unit.Dp
) {

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {

            EditableImage(
                imageRes = images[0],
                radius = radius,
                modifier = Modifier.weight(1f)
            )

            EditableImage(
                imageRes = images[1],
                radius = radius,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {

            EditableImage(
                imageRes = images[2],
                radius = radius,
                modifier = Modifier.weight(1f)
            )

            EditableImage(
                imageRes = images[3],
                radius = radius,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun EditableImage(
    imageRes: Int,
    radius: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {

    var scale by remember {
        mutableFloatStateOf(1f)
    }

    var rotation by remember {
        mutableFloatStateOf(0f)
    }

    var offset by remember {
        mutableStateOf(Offset.Zero)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(radius))
            .background(Color.DarkGray)
            .pointerInput(Unit) {

                detectTransformGestures { _, pan, zoom, rotate ->

                    scale *= zoom
                    rotation += rotate
                    offset += pan
                }
            }
    ) {

        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,

            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {

                    scaleX = scale
                    scaleY = scale

                    rotationZ = rotation

                    translationX = offset.x
                    translationY = offset.y
                }
        )
    }
}

@Composable
fun DraggableText(text: String) {

    var offset by remember {
        mutableStateOf(Offset(100f, 100f))
    }

    Text(
        text = text,
        color = Color.White,
        fontSize = 26.sp,

        modifier = Modifier
            .offset {

                IntOffset(
                    offset.x.roundToInt(),
                    offset.y.roundToInt()
                )
            }

            .background(
                Color.Black.copy(alpha = 0.5f),
                RoundedCornerShape(10.dp)
            )

            .padding(10.dp)

            .pointerInput(Unit) {

                detectDragGestures { change, dragAmount ->

                    change.consume()

                    offset += dragAmount
                }
            }
    )
}

@Composable
fun ColorButton(
    color: Color,
    onClick: () -> Unit
) {

    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = Modifier.size(50.dp)
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color)
        )
    }
}