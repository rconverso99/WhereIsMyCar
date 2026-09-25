package com.riccardoconverso.whereismycar.data

import com.google.firebase.firestore.FirebaseFirestore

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
 * NOTA: questo è lo **scheletro** creato nello step 03. L'implementazione reale
 * arriva nello step 04 (funzionalità core). Qui sono presenti solo le firme dei
 * metodi che serviranno, così i tipi condivisi sono già definiti.
 */
class FirestoreCarRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    @Suppress("unused") // usata a partire dallo step 04
    private val cars = firestore.collection(COLLECTION)

    /**
     * Crea un nuovo documento auto con `carId` = UUID v4 generato client-side.
     * @return il `carId` appena creato.
     */
    suspend fun createCar(name: String): String =
        TODO("Implementato nello step 04")

    /**
     * Sovrascrive interamente il campo `lastPosition` del documento indicato
     * (nessuno storico: ogni salvataggio rimpiazza il precedente).
     */
    suspend fun updateLastPosition(carId: String, position: CarPosition) {
        TODO("Implementato nello step 04")
    }

    /**
     * Legge una singola auto per ID.
     * @return l'auto, oppure `null` se il documento non esiste.
     */
    suspend fun getCar(carId: String): Car? =
        TODO("Implementato nello step 04")

    companion object {
        const val COLLECTION = "cars"
        const val FIELD_NAME = "name"
        const val FIELD_LAST_POSITION = "lastPosition"
        const val FIELD_CREATED_AT = "createdAt"
    }
}
