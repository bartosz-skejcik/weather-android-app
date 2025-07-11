package pl.paczesny.weather.presentation.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import pl.paczesny.weather.domain.location.FavoriteCategory

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FavoriteCategoryFab(
    currentCategory: FavoriteCategory,
    onCategorySelected: (FavoriteCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }

    // Handle back button to close the menu
    BackHandler(fabMenuExpanded) { fabMenuExpanded = false }

    // Get all categories except the current one
    val otherCategories = FavoriteCategory.entries.filter { it != currentCategory }

    FloatingActionButtonMenu(
        modifier = modifier,
        expanded = fabMenuExpanded,
        button = {
            ToggleFloatingActionButton(
                modifier = Modifier.semantics {
                    traversalIndex = -1f
                    stateDescription = if (fabMenuExpanded) "Expanded" else "Collapsed"
                    contentDescription = "Toggle favorite category menu"
                },
                checked = fabMenuExpanded,
                onCheckedChange = { fabMenuExpanded = !fabMenuExpanded },
//                containerColor = getCategoryColor(currentCategory),
//                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                val imageVector by remember {
                    derivedStateOf {
                        if (checkedProgress > 0.5f) Icons.Filled.Close else getCategoryIcon(currentCategory)
                    }
                }
                Icon(
                    painter = rememberVectorPainter(imageVector),
                    contentDescription = null,
                    modifier = Modifier.animateIcon({ checkedProgress }),
                )
            }
        },
    ) {
        otherCategories.forEachIndexed { i, category ->
            FloatingActionButtonMenuItem(
                modifier = Modifier.semantics {
                    isTraversalGroup = true
                    // Add a custom a11y action to allow closing the menu when focusing
                    // the last menu item, since the close button comes before the first
                    // menu item in the traversal order.
                    if (i == otherCategories.size - 1) {
                        customActions = listOf(
                            CustomAccessibilityAction(
                                label = "Close menu",
                                action = {
                                    fabMenuExpanded = false
                                    true
                                },
                            )
                        )
                    }
                },
                onClick = {
                    onCategorySelected(category)
                    fabMenuExpanded = false
                },
                icon = {
                    Icon(
                        imageVector = getCategoryIcon(category),
                        contentDescription = null,
                        tint = getCategoryColor(category)
                    )
                },
                text = { Text(text = stringResource(category.displayNameRes)) },
            )
        }
    }
}

@Composable
private fun getCategoryColor(category: FavoriteCategory): androidx.compose.ui.graphics.Color {
    return when (category) {
        FavoriteCategory.DEFAULT -> MaterialTheme.colorScheme.primary
        FavoriteCategory.HOME -> MaterialTheme.colorScheme.primary
        FavoriteCategory.FAMILY -> MaterialTheme.colorScheme.secondary
        FavoriteCategory.VACATION -> MaterialTheme.colorScheme.tertiary
    }
}

private fun getCategoryIcon(category: FavoriteCategory): ImageVector {
    return when (category) {
        FavoriteCategory.DEFAULT -> Icons.Default.Star
        FavoriteCategory.HOME -> Icons.Default.Home
        FavoriteCategory.FAMILY -> Icons.Default.People
        FavoriteCategory.VACATION -> Icons.Default.Place
    }
}
