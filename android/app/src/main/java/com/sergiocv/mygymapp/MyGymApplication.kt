package com.sergiocv.mygymapp

import android.app.Application
import android.os.Build
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder

/**
 * Se crea antes que cualquier pantalla y vive mientras viva el proceso de la app.
 * Guarda el [AppContainer] para que todas las pantallas compartan las mismas dependencias.
 *
 * También configura Coil (las imágenes): como implementa SingletonImageLoader.Factory,
 * Coil le pide aquí su ImageLoader la primera vez que carga una imagen.
 */
class MyGymApplication : Application(), SingletonImageLoader.Factory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    /** Coil sin decodificador de GIF solo enseña el primer fotograma. Aquí se le añade. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                // Android 9+ trae un decodificador animado propio, más eficiente; antes, el de Coil.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(AnimatedImageDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
}
