package com.riccardoconverso.whereismycar.data.local

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Un'auto "conosciuta" da questo dispositivo (sua oppure condivisa con lui). */
data class KnownCar(
    val carId: String,
    val localAlias: String
)

/**
 * Persistenza locale (SharedPreferences) delle auto conosciute e dell'ultima
 * auto selezionata, come descritto in `steps/00-overview-and-conventions.md`,
 * sezione 4.
 *
 * Scelta: SharedPreferences (con serializzazione JSON via `org.json`) invece di
 * DataStore, perché è l'opzione più semplice che soddisfa i requisiti dell'MVP.
 */
class KnownCarsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Tutte le auto conosciute da questo dispositivo. */
    fun getKnownCars(): List<KnownCar> {
        val raw = prefs.getString(KEY_KNOWN_CARS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val carId = obj.getString(FIELD_CAR_ID)
                    add(
                        KnownCar(
                            carId = carId,
                            localAlias = obj.optString(FIELD_LOCAL_ALIAS).ifBlank { carId }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    /** Aggiunge (o sostituisce, per `carId`) un'auto alla lista locale. */
    fun addKnownCar(car: KnownCar) {
        saveKnownCars(getKnownCars().filterNot { it.carId == car.carId } + car)
    }

    fun saveKnownCars(cars: List<KnownCar>) {
        val array = JSONArray()
        cars.forEach { car ->
            array.put(
                JSONObject()
                    .put(FIELD_CAR_ID, car.carId)
                    .put(FIELD_LOCAL_ALIAS, car.localAlias)
            )
        }
        prefs.edit().putString(KEY_KNOWN_CARS, array.toString()).apply()
    }

    /** ID dell'ultima auto usata (per widget/NFC negli step successivi). */
    var lastSelectedCarId: String?
        get() = prefs.getString(KEY_LAST_SELECTED_CAR_ID, null)
        set(value) {
            prefs.edit().putString(KEY_LAST_SELECTED_CAR_ID, value).apply()
        }

    companion object {
        private const val PREFS_NAME = "whereismycar_prefs"
        private const val KEY_KNOWN_CARS = "knownCars"
        private const val KEY_LAST_SELECTED_CAR_ID = "lastSelectedCarId"
        private const val FIELD_CAR_ID = "carId"
        private const val FIELD_LOCAL_ALIAS = "localAlias"
    }
}
