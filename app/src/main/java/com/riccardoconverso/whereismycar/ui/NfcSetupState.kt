package com.riccardoconverso.whereismycar.ui

/**
 * Stato delle autorizzazioni di sistema che influenzano l'avvio dell'app da
 * un tag NFC. L'app può solo controllarle e aprire le impostazioni: la
 * concessione è sempre in mano all'utente.
 */
data class NfcSetupState(
    val nfcAvailable: Boolean = false,
    val launchPreferenceSupported: Boolean = false,
    val launchPreferenceAllowed: Boolean = true,
    val batteryOptimizationEnabled: Boolean = false
) {
    /** Android 16+: l'app non è nella lista "Avvio tramite NFC". */
    val needsLaunchPreference: Boolean
        get() = nfcAvailable && launchPreferenceSupported && !launchPreferenceAllowed

    /** La batteria limita l'app: su Xiaomi può causare lo stato "stopped". */
    val needsBatteryOptimization: Boolean
        get() = nfcAvailable && batteryOptimizationEnabled

    val needsAttention: Boolean
        get() = needsLaunchPreference || needsBatteryOptimization
}
