package org.siloserver.silo.network

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.KeyStore

/**
 * Shared encrypted SharedPreferences instance used by both [AndroidServerRegistry]
 * and [EncryptedTokenManagerImpl]. Wired as a Koin singleton so both classes
 * see the same handle — opening the file twice on cold start would mean two
 * separate Keystore lookups + decryption passes for the same content.
 */
const val SECURE_PREFS_NAME = "silo_secure_tokens"

fun createSecureSharedPrefs(context: Context): SharedPreferences {
    val appContext = context.applicationContext
    // [zidoo-fork] A lost or corrupt Keystore key (some boxes after a firmware
    // update) makes opening the file throw on every launch, so the app crashes
    // until its data is cleared. Try twice in case the Keystore was only busy,
    // then drop the file and the key and start signed out.
    repeat(2) {
        try {
            return openSecurePrefs(appContext)
        } catch (_: Exception) {
        }
    }
    appContext.deleteSharedPreferences(SECURE_PREFS_NAME)
    try {
        KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            .deleteEntry(MasterKey.DEFAULT_MASTER_KEY_ALIAS)
    } catch (_: Exception) {
    }
    return openSecurePrefs(appContext)
}

private fun openSecurePrefs(appContext: Context): SharedPreferences {
    val masterKey = MasterKey.Builder(appContext)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    return EncryptedSharedPreferences.create(
        appContext,
        SECURE_PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )
}
