package com.sahih.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sahih.i18n.tr

/** FR02.2: only three tabs, Home, Learn and Family. */
@Composable
fun SahihBottomBar(current: String?, onSelect: (String) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        val tabs = listOf(
            Triple("home", Icons.Filled.Home, tr("Utama", "Home")),
            Triple("learn", Icons.Filled.School, tr("Belajar", "Learn")),
            Triple("family", Icons.Filled.FamilyRestroom, tr("Keluarga", "Family")),
        )
        tabs.forEach { (route, icon, label) ->
            NavigationBarItem(
                selected = current == route,
                onClick = { onSelect(route) },
                icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp)) },
                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
            )
        }
    }
}
