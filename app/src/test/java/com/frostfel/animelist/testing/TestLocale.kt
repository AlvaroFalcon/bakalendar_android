package com.frostfel.animelist.testing

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.robolectric.RuntimeEnvironment

object TestLocale {
    /** Puts the phone in a language, given as a resource qualifier ("es-rMX"), before opening a screen. */
    fun set(qualifier: String): Context {
        RuntimeEnvironment.setQualifiers("+$qualifier")
        return ApplicationProvider.getApplicationContext()
    }
}
