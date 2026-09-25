package com.riccardoconverso.whereismycar.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.data.local.KnownCar

/**
 * Contenuto del dialog di scelta auto mostrato dal widget (activity trasparente).
 * Stateless: lo stato è gestito da [WidgetParkActivity].
 */
@Composable
fun WidgetCarPickerContent(
    cars: List<KnownCar>,
    hasLocationPermission: Boolean,
    isSaving: Boolean,
    onCarSelected: (KnownCar) -> Unit,
    onOpenApp: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when {
                    !hasLocationPermission -> MessageWithAction(
                        message = stringResource(R.string.widget_permission_missing),
                        actionLabel = stringResource(R.string.widget_open_app),
                        onAction = onOpenApp
                    )

                    cars.isEmpty() -> MessageWithAction(
                        message = stringResource(R.string.widget_no_cars),
                        actionLabel = stringResource(R.string.widget_open_app),
                        onAction = onOpenApp
                    )

                    else -> {
                        Text(
                            text = stringResource(R.string.widget_choose_car),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(12.dp))

                        if (isSaving) {
                            CircularProgressIndicator()
                        } else {
                            cars.forEach { car ->
                                OutlinedButton(
                                    onClick = { onCarSelected(car) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Text(car.localAlias)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = onDismiss) {
                                Text(stringResource(R.string.action_cancel))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageWithAction(
    message: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(16.dp))
    OutlinedButton(onClick = onAction) {
        Text(actionLabel)
    }
}
