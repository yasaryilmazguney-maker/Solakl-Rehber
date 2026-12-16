package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.SolakliTab
import com.example.ui.SolakliViewModel
import com.example.ui.components.KaradenizAtmosphereBackground
import com.example.ui.components.MountainWaveEmblem
import com.example.ui.screens.HistoryVillagesScreen
import com.example.ui.screens.HomeShowcaseScreen
import com.example.ui.screens.RegionalGuideScreen
import com.example.ui.screens.RomeikaDictionaryScreen
import com.example.ui.screens.StoriesMusicScreen
import com.example.ui.theme.SolakliRehberTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI, ViewModel, or AI calls
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )

        // Full-screen immersive display with transient swipe-to-reveal system bars
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }

        setContent {
            SolakliRehberTheme(darkTheme = false) {
                SolakliAppRoot()
            }
        }
    }
}

private fun SolakliTab.icon(selected: Boolean): ImageVector = when (this) {
    SolakliTab.DICTIONARY -> if (selected) Icons.Filled.Translate else Icons.Outlined.Translate
    SolakliTab.HISTORY -> if (selected) Icons.Filled.HistoryEdu else Icons.Outlined.HistoryEdu
    SolakliTab.STORIES -> if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
    SolakliTab.GUIDE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolakliAppRoot(
    viewModel: SolakliViewModel = viewModel()
) {
    val showEntrance by viewModel.showEntranceShowcase.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()

    // Return cleanly to the illustrated Entrance Showcase when pressing Back on any sub-tab
    BackHandler(enabled = !showEntrance) {
        viewModel.openEntranceShowcase()
    }

    KaradenizAtmosphereBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            val topBarTitle = if (showEntrance) {
                "Solaklı Vadisi"
            } else {
                when (selectedTab) {
                    SolakliTab.DICTIONARY -> "Romeika & Sözlük"
                    SolakliTab.HISTORY -> "Tarih & Köy Geçmişi"
                    SolakliTab.STORIES -> "Fıkralar, Hikayeler & Ezgi"
                    SolakliTab.GUIDE -> "Bölge Rehberi & Muhabbet"
                }
            }

            if (useNavigationRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = Color.White,
                        header = {
                            IconButton(
                                onClick = { viewModel.openEntranceShowcase() },
                                modifier = Modifier
                                    .padding(top = 12.dp)
                                    .size(48.dp)
                                    .testTag("nav_rail_home_btn")
                            ) {
                                Icon(
                                    imageVector = if (showEntrance) Icons.Filled.Home else Icons.Outlined.Home,
                                    contentDescription = "Ana vitrine dön",
                                    tint = if (showEntrance) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        SolakliTab.entries.forEach { tab ->
                            val isSelected = !showEntrance && selectedTab == tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { viewModel.openTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon(isSelected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_rail_${tab.route}"),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        topBar = {
                            SolakliTopBar(
                                title = topBarTitle,
                                isHome = showEntrance,
                                onHomeClick = { viewModel.openEntranceShowcase() }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            SolakliScreenContent(
                                showEntrance = showEntrance,
                                selectedTab = selectedTab,
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    topBar = {
                        SolakliTopBar(
                            title = topBarTitle,
                            isHome = showEntrance,
                            onHomeClick = { viewModel.openEntranceShowcase() }
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = Color.White,
                            tonalElevation = 2.dp
                        ) {
                            SolakliTab.entries.forEach { tab ->
                                val isSelected = !showEntrance && selectedTab == tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.openTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon(isSelected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("bottom_tab_${tab.route}"),
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    SolakliScreenContent(
                        showEntrance = showEntrance,
                        selectedTab = selectedTab,
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SolakliTopBar(
    title: String,
    isHome: Boolean,
    onHomeClick: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = MaterialTheme.colorScheme.onBackground
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MountainWaveEmblem(
                    modifier = Modifier.size(26.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Dernekpazarı • Çaykara • Of",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        },
        actions = {
            if (!isHome) {
                IconButton(
                    onClick = onHomeClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("top_bar_home_showcase_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = "Giriş vitrinine dön",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    )
}

@Composable
private fun SolakliScreenContent(
    showEntrance: Boolean,
    selectedTab: SolakliTab,
    viewModel: SolakliViewModel,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = if (showEntrance) null else selectedTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = modifier,
        label = "solakli_screen_transition"
    ) { activeTab ->
        when (activeTab) {
            null -> HomeShowcaseScreen(
                viewModel = viewModel,
                onNavigateToTab = { viewModel.openTab(it) }
            )
            SolakliTab.DICTIONARY -> RomeikaDictionaryScreen(viewModel = viewModel)
            SolakliTab.HISTORY -> HistoryVillagesScreen(viewModel = viewModel)
            SolakliTab.STORIES -> StoriesMusicScreen(viewModel = viewModel)
            SolakliTab.GUIDE -> RegionalGuideScreen(viewModel = viewModel)
        }
    }
}
