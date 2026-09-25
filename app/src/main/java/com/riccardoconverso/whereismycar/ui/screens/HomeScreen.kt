package com.riccardoconverso.whereismycar.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.ui.theme.WhereIsMyCarTheme

/**
 * Schermata placeholder dello step 02: mostra solo il nome dell'app centrato.
 * Verrà sostituita dalla schermata reale nello step 04.
 */
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    WhereIsMyCarTheme {
        HomeScreen()
    }
}
