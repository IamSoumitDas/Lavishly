package com.soumit.lavishly.data.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceCryptoTest {

    @Test
    fun hashPin_usesUniqueSaltAndVerifiesCorrectPin() {
        val first = DeviceCrypto.hashPin("4829")
        val second = DeviceCrypto.hashPin("4829")

        assertNotEquals(first.saltBase64, second.saltBase64)
        assertNotEquals(first.hashBase64, second.hashBase64)

        assertTrue(DeviceCrypto.verifyPin("4829", first.hashBase64, first.saltBase64))
        assertTrue(DeviceCrypto.verifyPin("4829", second.hashBase64, second.saltBase64))
    }

    @Test
    fun verifyPin_rejectsWrongOrEmptyInputs() {
        val result = DeviceCrypto.hashPin("1357")

        assertFalse(DeviceCrypto.verifyPin("1358", result.hashBase64, result.saltBase64))
        assertFalse(DeviceCrypto.verifyPin("", result.hashBase64, result.saltBase64))
        assertFalse(DeviceCrypto.verifyPin("1357", "", result.saltBase64))
        assertFalse(DeviceCrypto.verifyPin("1357", result.hashBase64, ""))
        assertFalse(DeviceCrypto.verifyPin("1357", "not_base64!!", result.saltBase64))
    }
}
