package com.riccardoconverso.whereismycar.nfc

/**
 * Formato del payload scritto sui tag NFC e intercettato dall'app.
 *
 * URI: `whereismycar://park?car={carId}` (vedi step 00, sezione 6).
 * Condiviso tra lo step 09 (scrittura) e lo step 10 (lettura).
 */
object NfcPayload {
    const val SCHEME = "whereismycar"
    const val HOST_PARK = "park"
    const val PARAM_CAR = "car"

    /**
     * Tipo MIME del record NDEF scritto sui tag dalla v0.2.5.
     *
     * A differenza di un URI con schema custom, un record MIME non passa dal
     * dispatcher dei link di Android 17 (che mostra la notifica "Apri") e
     * viene consegnato direttamente all'activity interessata.
     */
    const val MIME_TYPE = "application/vnd.whereismycar.park"

    /** Formato storico, ancora letto per compatibilità con i tag già scritti. */
    fun parkUri(carId: String): String = "$SCHEME://$HOST_PARK?$PARAM_CAR=$carId"
}
