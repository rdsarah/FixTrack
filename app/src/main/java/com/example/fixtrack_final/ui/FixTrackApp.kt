package com.example.fixtrack_final.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.fixtrack_final.navigation.FixTrackNavGraph
import com.example.fixtrack_final.ui.theme.FixTrackTheme

@Composable
fun FixTrackApp() {
    val navController = rememberNavController()
    FixTrackTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { paddingValues ->
            FixTrackNavGraph(
                navController = navController,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}
