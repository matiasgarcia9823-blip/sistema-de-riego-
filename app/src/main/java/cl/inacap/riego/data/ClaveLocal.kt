package cl.inacap.riego.data

import java.security.GeneralSecurityException
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object ClaveLocal {
    private const val ITERACIONES = 12_000
    private const val BITS = 256
    private val aleatorio = SecureRandom()

    fun nuevaSal(): String {
        val bytes = ByteArray(16)
        aleatorio.nextBytes(bytes)
        return aHex(bytes)
    }

    fun hash(clave: String, sal: String): String {
        val spec = PBEKeySpec(clave.toCharArray(), deHex(sal), ITERACIONES, BITS)
        try {
            val fabrica = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            return aHex(fabrica.generateSecret(spec).encoded)
        } finally {
            spec.clearPassword()
        }
    }

    fun coincide(clave: String, sal: String, hashGuardado: String): Boolean {
        return try {
            val calculado = hash(clave, sal)
            MessageDigest.isEqual(
                calculado.toByteArray(Charsets.UTF_8),
                hashGuardado.toByteArray(Charsets.UTF_8),
            )
        } catch (error: IllegalArgumentException) {
            false
        } catch (error: GeneralSecurityException) {
            false
        }
    }

    private fun aHex(bytes: ByteArray): String {
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun deHex(texto: String): ByteArray {
        require(texto.length % 2 == 0) { "sal" }
        return ByteArray(texto.length / 2) { indice ->
            texto.substring(indice * 2, indice * 2 + 2).toInt(16).toByte()
        }
    }
}
