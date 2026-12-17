package com.orionst.homebookkeeper.feature.auth.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val SESSION_KEY = "HomeBookKeeper.Auth"

internal class AndroidSessionVault(private val context: Context) : SessionVault {
    private val session = File(context.noBackupFilesDir, "session.bin")

    private fun secret(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply {
            load(null)
        }
        val existing = store.getKey(SESSION_KEY, null) as? SecretKey

        return if (existing != null) {
            existing
        } else {
            val spec = KeyGenParameterSpec.Builder(
                SESSION_KEY,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
            KeyGenerator.getInstance("AES", "AndroidKeyStore")
                .apply {
                    init(spec)
                }
                .generateKey()
        }
    }

    override suspend fun read(): String? = withContext(Dispatchers.IO) {
        if (session.exists()) {
            val bytes = session.readBytes()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secret(), GCMParameterSpec(128, bytes, 0, 12))
            cipher.doFinal(bytes, 12, bytes.size - 12).decodeToString()
        } else {
            null
        }
    }

    override suspend fun write(value: String?) = withContext(Dispatchers.IO) {
        if (value == null) {
            check(!session.exists() || session.delete())
        } else {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secret())

            val temporary = File(context.noBackupFilesDir, "session.tmp")
            temporary.writeBytes(cipher.iv + cipher.doFinal(value.encodeToByteArray()))
            check(temporary.renameTo(session))
        }
    }
}
