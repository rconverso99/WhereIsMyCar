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

    fun parkUri(carId: String): String = "$SCHEME://$HOST_PARK?$PARAM_CAR=$carId"
}
