package com.riccardoconverso.whereismycar.widget

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.riccardoconverso.whereismycar.MainActivity
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.data.FirestoreCarRepository
import com.riccardoconverso.whereismycar.data.local.KnownCar
import com.riccardoconverso.whereismycar.data.local.KnownCarsStore
import com.riccardoconverso.whereismycar.data.location.LocationProvider
import com.riccardoconverso.whereismycar.ui.theme.WhereIsMyCarTheme
import kotlinx.coroutines.launch

/**
 * Activity con tema trasparente (stile dialog) aperta dal widget.
 *
 * Mostra la lista di `knownCars`; al tap su un'auto recupera la posizione e la
 * salva su Firestore (riusa [FirestoreCarRepository] e [LocationProvider], la
 * stessa logica dell'app), mostra un Toast e si chiude.
 */
class WidgetParkActivity : ComponentActivity() {

    private val knownCarsStore by lazy { KnownCarsStore(applicationContext) }
    private val carRepository = FirestoreCarRepository()
    private val locationProvider by lazy { LocationProvider(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Chiude il "dialog" toccando fuori (vedi anche il tema).
        setFinishOnTouchOutside(true)

        val cars = knownCarsStore.getKnownCars()
        val hasLocationPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        setContent {
            WhereIsMyCarTheme {
                var isSaving by remember { mutableStateOf(false) }
                WidgetCarPickerContent(
                    cars = cars,
                    hasLocationPermission = hasLocationPermission,
                    isSaving = isSaving,
                    onCarSelected = { car ->
                        if (!isSaving) {
                            isSaving = true
                            parkCar(car)
                        }
                    },
                    onOpenApp = { openMainApp() },
                    onDismiss = { finish() }
                )
            }
        }
    }

    private fun parkCar(car: KnownCar) {
        lifecycleScope.launch {
            try {
                val position = locationProvider.getCurrentPosition()
                carRepository.updateLastPosition(car.carId, position)
                toast(getString(R.string.widget_position_saved, car.localAlias))
            } catch (e: Exception) {
                toast(getString(R.string.widget_save_failed))
            } finally {
                finish()
            }
        }
    }

    /** Apre l'app principale (per configurare un'auto o concedere il permesso). */
    private fun openMainApp() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        )
        finish()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
