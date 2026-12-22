package com.ailo.langile.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ailo.langile.ui.components.AiloBottomBar
import com.ailo.langile.ui.components.AiloTopBar
import com.ailo.langile.ui.navigation.AppTab
import com.ailo.langile.ui.screens.HomeScreen
import com.ailo.langile.ui.screens.HrScreen
import com.ailo.langile.ui.screens.LoginScreen
import com.ailo.langile.ui.screens.RequestsScreen
import com.ailo.langile.ui.screens.ScheduleScreen
import com.ailo.langile.ui.theme.Cream

@Composable
fun AiloApp() {
    var loggedIn by rememberSaveable { mutableStateOf(false) }
    var tab by rememberSaveable { mutableStateOf(AppTab.Home) }

    if (!loggedIn) {
        LoginScreen(onLogin = { loggedIn = true })
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Cream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            AiloTopBar(
                onBrandClick = { tab = AppTab.Home },
                onProfileClick = { tab = AppTab.Hr },
            )
        },
        bottomBar = {
            AiloBottomBar(current = tab, onSelected = { tab = it })
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (tab) {
                AppTab.Home -> HomeScreen(
                    onSeeAllSchedule = { tab = AppTab.Schedule },
                    onFreeDay = { tab = AppTab.Requests },
                    onSwapShift = { tab = AppTab.Requests },
                )

                AppTab.Schedule -> ScheduleScreen()
                AppTab.Requests -> RequestsScreen(onBackHome = { tab = AppTab.Home })
                AppTab.Hr -> HrScreen(onBackHome = { tab = AppTab.Home })

            }
        }
    }
}
