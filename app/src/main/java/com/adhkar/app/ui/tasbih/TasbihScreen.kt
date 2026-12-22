package com.adhkar.app.ui.tasbih

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Digital tasbih: a free counter with optional 33 / 100 rounds. Purely
 * local and private; nothing is recorded or scored.
 */
@Composable
fun TasbihScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    var target: Int? by rememberSaveable { mutableStateOf(33) }
    var count by rememberSaveable { mutableStateOf(0) }
    var rounds by rememberSaveable { mutableStateOf(0) }
    val haptics = LocalHapticFeedback.current

    fun bump() {
        val t = target
        if (t != null && count + 1 >= t) {
            count = 0
            rounds += 1
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        } else {
            count += 1
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Tasbih", style = MaterialTheme.typography.titleLarge)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = target == 33,
                    onClick = { target = 33; count = 0; rounds = 0 },
                    label = { Text("33") },
                )
                FilterChip(
                    selected = target == 100,
                    onClick = { target = 100; count = 0; rounds = 0 },
                    label = { Text("100") },
                )
                FilterChip(
                    selected = target == null,
                    onClick = { target = null; count = 0; rounds = 0 },
                    label = { Text("Free") },
                )
            }

            Spacer(Modifier.height(28.dp))

            Surface(
                onClick = { bump() },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .size(240.dp)
                    .semantics {
                        contentDescription = "Tasbih counter. Current count $count." +
                            if (target != null) " Target $target." else ""
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = count.toString(),
                            fontSize = 76.sp,
                            fontWeight = FontWeight.Light,
                        )
                        Text(
                            text = target?.let { "of $it" } ?: "tap to count",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            if (target != null) {
                Text(
                    "Rounds completed: $rounds",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(
                "Tap the circle to count. Counts stay on this device only.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = {
                    count = 0
                    rounds = 0
                },
                enabled = count > 0 || rounds > 0,
            ) {
                Text("Reset")
            }
        }
    }
}
