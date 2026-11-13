package com.patronhubdevs.calendar.domain.holidays

import java.math.BigInteger
import java.security.MessageDigest

/**
 * Ed25519 signature VERIFICATION (RFC 8032), dependency-free so it works on every supported API level
 * (the platform provider only offers Ed25519 from Android 13). Verification handles public data only,
 * so variable-time arithmetic is acceptable. Signing is deliberately absent: private keys never
 * exist in the app. Correctness is pinned by RFC 8032 vectors and by signatures produced by an
 * independent implementation (see Ed25519Test).
 */
object Ed25519 {
    private val ONE = BigInteger.ONE
    private val P: BigInteger = ONE.shiftLeft(255).subtract(BigInteger.valueOf(19))
    private val L: BigInteger = ONE.shiftLeft(252).add(BigInteger("27742317777372353535851937790883648493"))
    private val D: BigInteger = BigInteger.valueOf(-121665).multiply(BigInteger.valueOf(121666).modInverse(P)).mod(P)
    private val SQRT_M1: BigInteger = BigInteger.valueOf(2).modPow(P.subtract(ONE).shiftRight(2), P)

    private class Pt(val x: BigInteger, val y: BigInteger)

    private val IDENTITY = Pt(BigInteger.ZERO, ONE)
    private val BASE: Pt by lazy {
        val y = BigInteger.valueOf(4).multiply(BigInteger.valueOf(5).modInverse(P)).mod(P)
        Pt(requireNotNull(recoverX(y, 0)), y)
    }

    private fun recoverX(y: BigInteger, sign: Int): BigInteger? {
        if (y >= P) return null
        val y2 = y.multiply(y).mod(P)
        val u = y2.subtract(ONE).mod(P)
        val v = D.multiply(y2).add(ONE).mod(P)
        val xx = u.multiply(v.modInverse(P)).mod(P)
        var x = xx.modPow(P.add(BigInteger.valueOf(3)).shiftRight(3), P)
        if (x.multiply(x).subtract(xx).mod(P).signum() != 0) x = x.multiply(SQRT_M1).mod(P)
        if (x.multiply(x).subtract(xx).mod(P).signum() != 0) return null
        if (x.signum() == 0 && sign == 1) return null
        if (x.testBit(0) != (sign == 1)) x = P.subtract(x)
        return x
    }

    private fun add(a: Pt, b: Pt): Pt {
        val x1x2 = a.x.multiply(b.x).mod(P)
        val y1y2 = a.y.multiply(b.y).mod(P)
        val dxy = D.multiply(x1x2).mod(P).multiply(y1y2).mod(P)
        val xNum = a.x.multiply(b.y).add(b.x.multiply(a.y)).mod(P)
        val yNum = y1y2.add(x1x2).mod(P)
        val x3 = xNum.multiply(ONE.add(dxy).mod(P).modInverse(P)).mod(P)
        val y3 = yNum.multiply(ONE.subtract(dxy).mod(P).modInverse(P)).mod(P)
        return Pt(x3, y3)
    }

    private fun mul(p: Pt, k: BigInteger): Pt {
        var result = IDENTITY
        var addend = p
        for (i in 0 until k.bitLength()) {
            if (k.testBit(i)) result = add(result, addend)
            addend = add(addend, addend)
        }
        return result
    }

    private fun littleEndian(bytes: ByteArray): BigInteger = BigInteger(1, bytes.reversedArray())

    private fun decode(bytes: ByteArray): Pt? {
        val copy = bytes.copyOf()
        val sign = (copy[31].toInt() ushr 7) and 1
        copy[31] = (copy[31].toInt() and 0x7F).toByte()
        val y = littleEndian(copy)
        val x = recoverX(y, sign) ?: return null
        return Pt(x, y)
    }

    /** True only for a valid, canonical signature of [message] under [publicKey]. Never throws on bad input. */
    fun verify(publicKey: ByteArray, message: ByteArray, signature: ByteArray): Boolean {
        if (publicKey.size != 32 || signature.size != 64) return false
        val rBytes = signature.copyOfRange(0, 32)
        val s = littleEndian(signature.copyOfRange(32, 64))
        if (s >= L) return false // reject malleable (non-canonical) signatures
        val a = decode(publicKey) ?: return false
        val r = decode(rBytes) ?: return false
        val digest = MessageDigest.getInstance("SHA-512")
        digest.update(rBytes)
        digest.update(publicKey)
        digest.update(message)
        val h = littleEndian(digest.digest()).mod(L)
        val left = mul(BASE, s)
        val right = add(r, mul(a, h))
        return left.x == right.x && left.y == right.y
    }
}
