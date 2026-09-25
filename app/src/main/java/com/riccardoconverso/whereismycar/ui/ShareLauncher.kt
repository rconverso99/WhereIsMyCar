package com.riccardoconverso.whereismycar.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.data.local.KnownCar

/**
 * Genera il link di condivisione di un'auto e apre lo share sheet di sistema.
 *
 * Formato (step 00, sezione 5):
 * `whereismycar://join?car={carId}&name={urlEncodedName}`
 */
object ShareLauncher {

    /** Costruisce l'URI di condivisione per l'auto indicata. */
    fun buildShareUri(car: KnownCar): Uri =
        Uri.Builder()
            .scheme("whereismycar")
            .authority("join")
            .appendQueryParameter("car", car.carId)
            .appendQueryParameter("name", car.localAlias)
            .build()

    /** Apre lo share sheet di sistema con il link dell'auto. */
    fun share(context: Context, car: KnownCar) {
        val uri = buildShareUri(car)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, context.getString(R.string.share_message, uri.toString()))
        }
        val chooser = Intent.createChooser(sendIntent, context.getString(R.string.share_title)).apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(chooser)
    }
}
