package com.riccardoconverso.whereismycar

import com.riccardoconverso.whereismycar.nfc.NfcPayload
import org.junit.Assert.assertEquals
import org.junit.Test

class NfcPayloadTest {

    @Test
    fun parkUri_hasExpectedFormat() {
        assertEquals(
            "whereismycar://park?car=abc-123",
            NfcPayload.parkUri("abc-123")
        )
    }
}
