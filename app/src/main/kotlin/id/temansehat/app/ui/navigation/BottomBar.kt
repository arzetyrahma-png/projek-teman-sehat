package id.temansehat.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import id.temansehat.app.R

/** Lima tujuan di bilah navigasi bawah, urut seperti di desain. */
enum class Tab(val route: TopLevelRoute, @StringRes val label: Int, val icon: ImageVector) {
  HOME(Home, R.string.nav_home, Icons.Outlined.Home),
  MEDICINE(Medicines, R.string.nav_medicine, Icons.Outlined.Medication),
  CHECKUP(Checkups, R.string.nav_checkup, Icons.Outlined.EventAvailable),
  NOTES(Notes, R.string.nav_notes, Icons.Outlined.EditNote),
  MORE(More, R.string.nav_more, Icons.Outlined.Menu),
}

/** Bilah navigasi bawah. Label selalu tampil, tidak hanya ikon. */
@Composable
fun BottomBar(selected: TopLevelRoute, onSelect: (Tab) -> Unit) {
  Column {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
      Tab.entries.forEach { tab ->
        NavigationBarItem(
          selected = tab.route == selected,
          onClick = { onSelect(tab) },
          icon = { Icon(tab.icon, contentDescription = null) },
          label = { Text(stringResource(tab.label), style = MaterialTheme.typography.labelMedium) },
          alwaysShowLabel = true,
          colors =
            NavigationBarItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.primary,
              selectedTextColor = MaterialTheme.colorScheme.onSurface,
              indicatorColor = MaterialTheme.colorScheme.primaryContainer,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
      }
    }
  }
}
