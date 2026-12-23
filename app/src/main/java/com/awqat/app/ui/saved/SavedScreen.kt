package com.awqat.app.ui.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.awqat.app.AppContainer
import com.awqat.app.ui.calendar.CalendarContent
import com.awqat.app.ui.components.ScreenHeading
import com.awqat.app.ui.favourites.FavouritesContent
import com.awqat.app.ui.private_duas.PrivateDuasContent

/**
 * "Saved" hub: favourites, the private dua list and the private progress
 * calendar, each on-device only.
 */
@Composable
fun SavedScreen(
    container: AppContainer,
    onOpenEntry: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ScreenHeading(
            kicker = "Library",
            title = "Saved",
            subtitle = "Favourites, private duas and your quiet progress calendar.",
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 6.dp),
        )
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = tab == 0,
                onClick = { tab = 0 },
                label = { Text("Favourites") },
            )
            FilterChip(
                selected = tab == 1,
                onClick = { tab = 1 },
                label = { Text("Private duas") },
            )
            FilterChip(
                selected = tab == 2,
                onClick = { tab = 2 },
                label = { Text("Calendar") },
            )
        }
        when (tab) {
            0 -> FavouritesContent(container, onOpenEntry, Modifier.weight(1f))
            1 -> PrivateDuasContent(container, Modifier.weight(1f))
            else -> CalendarContent(container, Modifier.weight(1f))
        }
    }
}
