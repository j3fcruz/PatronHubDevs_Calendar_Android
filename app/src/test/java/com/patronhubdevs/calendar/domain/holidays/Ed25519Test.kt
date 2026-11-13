package com.patronhubdevs.calendar.domain.holidays

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Ed25519Test {
    private fun h(s: String) = TrustedKeys.unhex(s)

    // RFC 8032 section 7.1, test vectors 1 and 2.
    private val pk1 = "d75a980182b10ab7d54bfed3c964073a0ee172f3daa62325af021a68f707511a"
    private val sig1 = "e5564300c360ac729086e2cc806e828a84877f1eb8e5d974d873e065224901555fb8821590a33bacc61e39701cf9b46bd25bf5f0595bbe24655141438e7a100b"
    private val pk2 = "3d4017c3e843895a92b70aa74d1b7ebc9c982ccf2ec4968cc0cd55f12af4660c"
    private val sig2 = "92a009a9f0d4cab8720e820b5f642540a2b27b5416503f8fb3762223ebdb69da085ac1e43e15996e458f3613d0f11d8c387b2eaeb4302aeeb00d291612bb0c00"

    @Test fun `rfc 8032 vector 1 empty message verifies`() {
        assertTrue(Ed25519.verify(h(pk1), ByteArray(0), h(sig1)))
    }

    @Test fun `rfc 8032 vector 2 verifies`() {
        assertTrue(Ed25519.verify(h(pk2), h("72"), h(sig2)))
    }

    @Test fun `wrong message or wrong key is rejected`() {
        assertFalse(Ed25519.verify(h(pk2), h("73"), h(sig2)))
        assertFalse(Ed25519.verify(h(pk1), h("72"), h(sig2)))
    }

    @Test fun `any single bit flip in the signature is rejected`() {
        val sig = h(sig2)
        for (i in 0 until 64 step 7) {
            val bad = sig.copyOf(); bad[i] = (bad[i].toInt() xor 0x01).toByte()
            assertFalse("bit flip at byte $i", Ed25519.verify(h(pk2), h("72"), bad))
        }
    }

    @Test fun `malleable signature with s plus l is rejected`() {
        // L = 2^252 + 27742317777372353535851937790883648493, little-endian; add it to S of vector 1.
        val sig = h(sig1)
        val s = java.math.BigInteger(1, sig.copyOfRange(32, 64).reversedArray())
        val l = java.math.BigInteger.ONE.shiftLeft(252).add(java.math.BigInteger("27742317777372353535851937790883648493"))
        val sPlusL = s.add(l).toByteArray().let { b -> ByteArray(32) { i -> if (i < b.size) b[b.size - 1 - i] else 0 } }
        val malleable = sig.copyOf(); System.arraycopy(sPlusL, 0, malleable, 32, 32)
        assertFalse(Ed25519.verify(h(pk1), ByteArray(0), malleable))
    }

    @Test fun `wrong lengths and garbage keys never throw`() {
        assertFalse(Ed25519.verify(ByteArray(31), ByteArray(0), ByteArray(64)))
        assertFalse(Ed25519.verify(ByteArray(32), ByteArray(0), ByteArray(63)))
        assertFalse(Ed25519.verify(ByteArray(32) { 0xFF.toByte() }, ByteArray(0), ByteArray(64)))
        assertFalse(Ed25519.verify(h(pk1), ByteArray(0), ByteArray(64)))
    }
}
