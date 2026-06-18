package com.btb.tash.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.btb.tash.engine.Card
import com.btb.tash.ui.theme.CardBlack
import com.btb.tash.ui.theme.CardRed
import com.btb.tash.ui.theme.CardWhite

/** A face-up playing card. [enabled] dims and disables it when it isn't a legal move. */
@Composable
fun PlayingCardView(
    card: Card,
    modifier: Modifier = Modifier,
    width: Dp = 56.dp,
    enabled: Boolean = true,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val height = width * 1.4f
    val ink = if (card.isRed) CardRed else CardBlack
    val border = if (selected) BorderStroke(3.dp, com.btb.tash.ui.theme.Gold)
    else BorderStroke(1.dp, Color(0x33000000))

    Surface(
        modifier = modifier
            .size(width, height)
            .alpha(if (enabled) 1f else 0.4f)
            .then(if (onClick != null && enabled) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(width * 0.14f),
        color = CardWhite,
        border = border,
        shadowElevation = if (selected) 8.dp else 3.dp,
    ) {
        Box(Modifier.fillMaxSize().padding(width * 0.08f)) {
            Column(Modifier.align(Alignment.TopStart)) {
                Text(
                    text = card.rank.short,
                    color = ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = (width.value * 0.30f).sp,
                )
                Text(
                    text = card.suit.symbol,
                    color = ink,
                    fontSize = (width.value * 0.26f).sp,
                )
            }
            Text(
                text = card.suit.symbol,
                color = ink,
                fontSize = (width.value * 0.5f).sp,
                modifier = Modifier.align(Alignment.Center),
            )
            Text(
                text = card.rank.short,
                color = ink,
                fontWeight = FontWeight.Bold,
                fontSize = (width.value * 0.30f).sp,
                modifier = Modifier.align(Alignment.BottomEnd),
            )
        }
    }
}

/** A face-down card back, used for hidden hands and the bluff pile. */
@Composable
fun CardBackView(
    modifier: Modifier = Modifier,
    width: Dp = 56.dp,
) {
    val height = width * 1.4f
    Surface(
        modifier = modifier.size(width, height),
        shape = RoundedCornerShape(width * 0.14f),
        color = Color(0xFF7A1F1F),
        border = BorderStroke(2.dp, CardWhite),
        shadowElevation = 3.dp,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(width * 0.12f)
                .background(
                    Brush.linearGradient(listOf(Color(0xFF9E2A2A), Color(0xFF5C1414))),
                    RoundedCornerShape(width * 0.08f),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text("♠", color = Color(0x55FFFFFF), fontSize = (width.value * 0.5f).sp)
        }
    }
}
