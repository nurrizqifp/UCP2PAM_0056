package com.example.ternakku.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.R
import com.example.ternakku.ui.theme.Hay
import com.example.ternakku.ui.theme.Ink
import com.example.ternakku.ui.theme.InkSoft
import com.example.ternakku.ui.theme.Mono
import com.example.ternakku.ui.theme.Moss
import com.example.ternakku.ui.theme.Ochre
import com.example.ternakku.ui.theme.Paper
import com.example.ternakku.ui.theme.Pasture
import com.example.ternakku.ui.theme.Rule
import com.example.ternakku.ui.theme.Serif

private val SoldGrayBg = Color(0xFFE0DED7)
private val SoldTagGray = Color(0xFFC8C5BC)
private val SoldGrassGray = Color(0xFFB5B2A8)

@DrawableRes
fun jenisIcon(jenis: String): Int {
    val normalized = jenis.trim().lowercase()
    return when {
        "kambing" in normalized -> R.drawable.ic_ternak_kambing
        "domba" in normalized -> R.drawable.ic_ternak_domba
        "kerbau" in normalized -> R.drawable.ic_ternak_kerbau
        "ayam" in normalized -> R.drawable.ic_ternak_ayam
        "bebek" in normalized || "itik" in normalized -> R.drawable.ic_ternak_bebek
        else -> R.drawable.ic_ternak_sapi
    }
}

@Composable
fun EarTag(
    lotNumber: Int,
    isTerjual: Boolean = false,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val bgColor = if (isTerjual) SoldTagGray else Ochre
    val textColor = if (isTerjual) InkSoft else Ink
    val borderColor = if (isTerjual) InkSoft.copy(alpha = 0.45f) else Ink.copy(alpha = 0.45f)

    if (compact) {
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(2.dp))
                .background(bgColor)
                .border(1.dp, borderColor, RoundedCornerShape(2.dp))
                .padding(horizontal = 5.dp, vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Paper)
                    .border(0.75.dp, borderColor, CircleShape),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "#%03d".format(lotNumber),
                fontFamily = Mono,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                color = textColor,
            )
        }
    } else {
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(2.dp))
                .background(bgColor)
                .border(1.dp, borderColor, RoundedCornerShape(2.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Paper)
                    .border(0.75.dp, borderColor, CircleShape),
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = "LOT #%03d".format(lotNumber),
                fontFamily = Mono,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = textColor,
            )
        }
    }
}

@Composable
fun AnimalPanel(
    jenis: String,
    lotNumber: Int? = null,
    isTerjual: Boolean = false,
    hangTag: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val stallBg = if (isTerjual) SoldGrayBg else Hay
    val plankColor = if (isTerjual) InkSoft.copy(alpha = 0.14f) else Rule.copy(alpha = 0.65f)
    val grassFill = if (isTerjual) SoldGrassGray else Moss.copy(alpha = 0.48f)
    val grassTop = if (isTerjual) InkSoft.copy(alpha = 0.4f) else Pasture
    val grayscaleFilter = if (isTerjual) {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    } else {
        null
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(2.dp))
            .background(stallBg)
            .border(1.dp, Rule, RoundedCornerShape(2.dp)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val plankGap = 18.dp.toPx()
            var x = plankGap
            while (x < size.width) {
                drawLine(
                    color = plankColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
                x += plankGap
            }

            val grassHeight = (size.height * 0.16f).coerceIn(8.dp.toPx(), 24.dp.toPx())
            val grassY = size.height - grassHeight
            drawRect(
                color = grassFill,
                topLeft = Offset(0f, grassY),
                size = Size(size.width, grassHeight),
            )
            drawLine(
                color = grassTop,
                start = Offset(0f, grassY),
                end = Offset(size.width, grassY),
                strokeWidth = 1.25.dp.toPx(),
            )
        }

        Image(
            painter = painterResource(id = jenisIcon(jenis)),
            contentDescription = "Ilustrasi $jenis",
            contentScale = ContentScale.Fit,
            colorFilter = grayscaleFilter,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
        )

        if (hangTag && lotNumber != null) {
            EarTag(
                lotNumber = lotNumber,
                isTerjual = isTerjual,
                compact = true,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp),
            )
        }
    }
}

@Composable
fun FenceLine(
    modifier: Modifier = Modifier,
    color: Color = Rule,
    postColor: Color = InkSoft,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp),
    ) {
        val strokeRail = 1.5.dp.toPx()
        val strokePost = 2.dp.toPx()
        val rail1Y = size.height * 0.34f
        val rail2Y = size.height * 0.72f

        drawLine(
            color = color,
            start = Offset(0f, rail1Y),
            end = Offset(size.width, rail1Y),
            strokeWidth = strokeRail,
        )
        drawLine(
            color = color,
            start = Offset(0f, rail2Y),
            end = Offset(size.width, rail2Y),
            strokeWidth = strokeRail,
        )

        val step = 34.dp.toPx()
        var x = 8.dp.toPx()
        while (x < size.width - 4.dp.toPx()) {
            drawLine(
                color = postColor.copy(alpha = 0.75f),
                start = Offset(x, 1.dp.toPx()),
                end = Offset(x, size.height - 1.dp.toPx()),
                strokeWidth = strokePost,
            )
            x += step
        }
    }
}

@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .rotate(-7f)
            .clip(RoundedCornerShape(2.dp))
            .background(Hay)
            .border(1.5.dp, Ink, RoundedCornerShape(2.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "TK",
            fontFamily = Serif,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp,
            color = Ink,
            letterSpacing = (-0.5).sp,
        )
    }
}
