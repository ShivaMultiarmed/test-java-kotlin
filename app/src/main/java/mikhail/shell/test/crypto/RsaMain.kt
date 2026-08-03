package mikhail.shell.test.crypto

import java.math.BigInteger
import java.security.SecureRandom
import java.util.Random
import kotlin.math.ceil
import kotlin.math.min

private const val bitLength = 1024

fun ByteArray.pad(length: Int): ByteArray {
    if (size == length) return this
    val paddedArray = ByteArray(length)
    if (length > size) {
        System.arraycopy(this, 0, paddedArray, length - size, size)
    } else {
        System.arraycopy(this, size - length, paddedArray, 0, length)
    }
    return paddedArray
}

class RsaEncryptor(random: Random) {
    val module: BigInteger
    private val phi: BigInteger
    init {
        val (p,q) = random.generateModulus()
        module = p * q
        phi = (p - BigInteger.ONE) * (q - BigInteger.ONE)
    }
    lateinit var otherModule: BigInteger
    private val cipherBlockSize = ceil(module.bitLength().toFloat() / 8).toInt()
    private val secretKey: BigInteger
    init {
        var s = BigInteger.probablePrime(bitLength, random)
        while (s.gcd(phi) != BigInteger.ONE) {
            s = BigInteger.probablePrime(bitLength, random)
        }
        secretKey = s
    }
    val publicKey = secretKey.modInverse(phi)
    val publicKeyBytes = publicKey.toByteArray()
    private val maxByteCount = (module.bitLength() - 1) / 8
    lateinit var otherPublicKey: BigInteger
    fun encrypt(bytes: ByteArray): ByteArray {
        if (bytes.isEmpty()) {
            return bytes
        }
        val result = mutableListOf<Byte>()
        var i = 0
        while (i < bytes.size) {
            val end = min(i + maxByteCount, bytes.size)
            var number = bytes.slice(i until end)
                .toByteArray()
                .let { BigInteger(1, it) }
            i = end
            while (number >= module) {
                i--
                number = number shr 8
            }
            encrypt(number)
                .toByteArray()
                .pad(cipherBlockSize)
                .toTypedArray()
                .let {
                    result += it
                }
        }
        return result.toByteArray()
    }

    private fun encrypt(number: BigInteger): BigInteger {
        return number.modPow(otherPublicKey, otherModule)
    }

    fun decrypt(bytes: ByteArray): ByteArray {
        val result = mutableListOf<Byte>()
        for (i in 0 until bytes.size step cipherBlockSize) {
            val cryptoMessage = bytes.copyOfRange(i, i + cipherBlockSize).let {
                BigInteger(1, it)
            }
            result += decrypt(cryptoMessage).toByteArray().let {
                if (it[0] == 0.toByte()) {
                    it.copyOfRange(1, it.size)
                } else {
                    it
                }
            }.toList()
        }
        return result.toByteArray()
    }

    private fun decrypt(number: BigInteger): BigInteger {
        return number.modPow(secretKey, module)
    }
}

fun Random.generateModulus(): Pair<BigInteger, BigInteger> {
    var p: BigInteger
    var q: BigInteger
    do {
        p = generateFactor()
        q = generateFactor()
    } while (p == q)
    return p to q
}

private fun Random.generateFactor(): BigInteger {
    var factor : BigInteger
    do {
        factor = BigInteger.probablePrime(bitLength / 2, this)
    } while (factor[0] != 1 || factor[1] != 1)
    return factor
}

operator fun BigInteger.get(bitIndex: Int): Int {
    require(bitIndex in 0 until bitLength())
    return if (testBit(bitLength() - 1 - bitIndex)) 1 else 0
}

fun main() {
    val random: Random = SecureRandom()
    val a = RsaEncryptor(random)
    val b = RsaEncryptor(random)
    a.otherModule = b.module
    b.otherModule = a.module
    a.otherPublicKey = b.publicKey
    b.otherPublicKey = a.publicKey
    val message = """
        Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since 1966, when designers at Letraset and James Mosley, the librarian at St Bride Printing Library in London, took a 1914 Cicero translation and scrambled it to make dummy text for Letraset's Body Type sheets. It has survived not only many decades, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised thanks to these sheets and more recently with desktop publishing software like Aldus PageMaker and Microsoft Word including versions of Lorem Ipsum.
    """.trimIndent()
        .encodeToByteArray()
    val encryptedMessage = a.encrypt(message)
    val decryptedMessage = b.decrypt(encryptedMessage).decodeToString()
    println(decryptedMessage)
}