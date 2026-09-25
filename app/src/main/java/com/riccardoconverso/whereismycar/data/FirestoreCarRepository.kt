package com.riccardoconverso.whereismycar.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import java.util.UUID

/**
 * Modello dati di un'auto, mappato sul documento Firestore `cars/{carId}`
 * descritto in `steps/00-overview-and-conventions.md`.
 */
data class Car(
    val id: String,
    val name: String,
    val lastPosition: CarPosition?,
    val createdAt: Long
)

/** Ultima posizione GPS salvata per un'auto. */
data class CarPosition(
    val lat: Double,
    val lng: Double,
    val timestamp: Long,
    val accuracy: Double?
)

/**
 * Repository della collezione Firestore `cars`.
 *
 * Ogni salvataggio **sovrascrive** il campo `lastPosition` (nessuno storico),
 * coerentemente con le regole di sicurezza in `firestore.rules`.
 */
class FirestoreCarRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val cars = firestore.collection(COLLECTION)

    /**
     * Crea un nuovo documento auto con `carId` = UUID v4 generato client-side
     * (non indovinabile: è questo che fa da "segreto" senza login).
     * @return il `carId` appena creato.
     */
    suspend fun createCar(name: String): String = withTimeout(NETWORK_TIMEOUT_MS) {
        val carId = UUID.randomUUID().toString()
        val data = mapOf(
            FIELD_NAME to name,
            FIELD_LAST_POSITION to null,
            FIELD_CREATED_AT to System.currentTimeMillis()
        )
        cars.document(carId).set(data).await()
        carId
    }

    /** Sovrascrive interamente il campo `lastPosition` del documento indicato. */
    suspend fun updateLastPosition(carId: String, position: CarPosition) {
        withTimeout(NETWORK_TIMEOUT_MS) {
            val lastPosition = mapOf(
                FIELD_LAT to position.lat,
                FIELD_LNG to position.lng,
                FIELD_TIMESTAMP to position.timestamp,
                FIELD_ACCURACY to position.accuracy
            )
            cars.document(carId).update(FIELD_LAST_POSITION, lastPosition).await()
        }
    }

    /**
     * Legge una singola auto per ID.
     * @return l'auto, oppure `null` se il documento non esiste.
     */
    suspend fun getCar(carId: String): Car? =
        cars.document(carId).get().await().toCar()

    /**
     * Osserva in tempo reale un'auto tramite `addSnapshotListener`: emette il
     * valore aggiornato (o `null` se il documento non esiste) ad ogni modifica,
     * anche se la scrittura arriva da un altro dispositivo/entry point.
     */
    fun observeCar(carId: String): Flow<Car?> = callbackFlow {
        val registration = cars.document(carId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toCar())
        }
        awaitClose { registration.remove() }
    }

    private fun DocumentSnapshot.toCar(): Car? {
        if (!exists()) return null
        val name = getString(FIELD_NAME) ?: return null
        val createdAt = getLong(FIELD_CREATED_AT) ?: 0L
        val lastPosition = (get(FIELD_LAST_POSITION) as? Map<*, *>)?.toCarPosition()
        return Car(id = id, name = name, lastPosition = lastPosition, createdAt = createdAt)
    }

    private fun Map<*, *>.toCarPosition(): CarPosition? {
        val lat = (this[FIELD_LAT] as? Number)?.toDouble() ?: return null
        val lng = (this[FIELD_LNG] as? Number)?.toDouble() ?: return null
        val timestamp = (this[FIELD_TIMESTAMP] as? Number)?.toLong() ?: return null
        val accuracy = (this[FIELD_ACCURACY] as? Number)?.toDouble()
        return CarPosition(lat = lat, lng = lng, timestamp = timestamp, accuracy = accuracy)
    }

    companion object {
        /**
         * Oltre questo limite le scritture falliscono, così l'UI non resta
         * bloccata se Firestore è irraggiungibile (offline).
         */
        private const val NETWORK_TIMEOUT_MS = 15_000L

        const val COLLECTION = "cars"
        const val FIELD_NAME = "name"
        const val FIELD_LAST_POSITION = "lastPosition"
        const val FIELD_CREATED_AT = "createdAt"
        const val FIELD_LAT = "lat"
        const val FIELD_LNG = "lng"
        const val FIELD_TIMESTAMP = "timestamp"
        const val FIELD_ACCURACY = "accuracy"
    }
}
