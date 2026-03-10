package com.healthauto.service

import androidx.car.app.CarAppService
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator

/**
 * HealthCarAppService
 *
 * This is THE entry point for Android Auto. The Auto host binds to this service
 * when the user opens the app on their car's head unit. It creates a [Session]
 * which in turn creates the first [Screen] the user sees.
 *
 * Registered in AndroidManifest.xml with:
 *   <action android:name="androidx.car.app.CarAppService" />
 */
class HealthCarAppService : CarAppService() {

    /**
     * Controls which Auto hosts are trusted. ALLOW_DEFAULTS_HOST_VALIDATOR
     * trusts Google's signed Auto host — this is correct for production.
     * During development with the Desktop Head Unit (DHU) emulator, use
     * HostValidator.ALLOW_ALL_HOSTS_VALIDATOR instead.
     */
    override fun createHostValidator(): HostValidator =
        HostValidator.ALLOW_DEFAULTS_HOST_VALIDATOR

    /**
     * Called once per connection from the Auto host.
     * Returns a new [HealthSession] which manages the screen stack.
     */
    override fun onCreateSession(): Session = HealthSession()
}
