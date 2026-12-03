package aisd.q15_math;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

public class Main {
    public static void main(String[] args) {
        // ==========================================================================
        System.out.println("=== GCD Example ===");

        long a = 84, b = 30;

        System.out.println("a: " + a);
        System.out.println("b: " + b);
        System.out.println("Iterative GCD: " + Demo.gcd(a, b));
        System.out.println("Recursive GCD: " + Demo.gcdRecursive(a, b));

        // ==========================================================================
        System.out.println("=== Extended GCD Example ===");

        long[] result = Demo.extendedGcd(a, b);

        System.out.println("[gcd, x, y]: " + Arrays.toString(result));
        System.out.println("ax + by: " + (a * result[1] + b * result[2]));

        // ==========================================================================
        System.out.println("=== Modular Inverse Example ===");

        long val = 17, m = 43;

        System.out.println("Value: " + val);
        System.out.println("Modulus: " + m);

        long inverse = Demo.modInverse(val, m);

        System.out.println("Inverse: " + inverse);
        System.out.println("Verification: " + (val * inverse % m));

        // ==========================================================================
        System.out.println("=== Fermat Modular Inverse Example ===");

        long fermatInverse = Demo.modInverseFermat(val, m);

        System.out.println("Inverse: " + fermatInverse);
        System.out.println("Verification: " + (val * fermatInverse % m));

        // ==========================================================================
        System.out.println("=== Fast Power Example ===");

        long base = 3, exponent = 10;

        System.out.println("Base: " + base);
        System.out.println("Exponent: " + exponent);
        System.out.println("Power: " + Demo.power(base, exponent));

        // ==========================================================================
        System.out.println("=== Modular Fast Power Example ===");

        System.out.println("Base: " + base);
        System.out.println("Exponent: " + exponent);
        System.out.println("Modulus: " + m);
        System.out.println("Modular power: " + Demo.modPower(base, exponent, m));

        // ==========================================================================
        System.out.println("=== Diffie-Hellman Example ===");

        long p = 23, g = 5;
        long alicePrivate = 6;
        long bobPrivate = 15;

        System.out.println("p: " + p);
        System.out.println("g: " + g);

        System.out.println("Alice's private key: " + alicePrivate);
        System.out.println("Bob's private key: " + bobPrivate);

        long A = Demo.dhPublicKey(g, alicePrivate, p);
        long B = Demo.dhPublicKey(g, bobPrivate, p);

        System.out.println("Alice's public key: " + A);
        System.out.println("Bob's public key: " + B);

        long aliceSecret = Demo.dhSharedSecret(B, alicePrivate, p);
        long bobSecret = Demo.dhSharedSecret(A, bobPrivate, p);

        System.out.println("Alice's shared secret: " + aliceSecret);
        System.out.println("Bob's shared secret: " + bobSecret);
        System.out.println("Expected shared secret: 2");
        System.out.println("Secrets match: " + (aliceSecret == bobSecret));

        // ==========================================================================
        System.out.println("=== XOR Encryption Demo ===");

        String message = "GOOD GOBLIN IS A DEAD GOBLIN NOW LETS MAKE THOSE GOBLINS GOOD";

        System.out.println("Alice's message: " + message);

        // Alice encrypts the message
        byte[] encrypted = message.getBytes(StandardCharsets.UTF_8);

        for (int i = 0; i < encrypted.length; i++) {
            encrypted[i] ^= (byte) aliceSecret;
        }

        System.out.println("Alice sends: " + HexFormat.of().formatHex(encrypted));

        // Intruder intercepts the message
        System.out.println("Message intercepted: " +
                new String(encrypted, StandardCharsets.UTF_8));

        // Bob decrypts the message
        byte[] decrypted = encrypted.clone();

        for (int i = 0; i < decrypted.length; i++) {
            decrypted[i] ^= (byte) bobSecret;
        }

        String received = new String(decrypted, StandardCharsets.UTF_8);

        System.out.println("Bob received: " + received);
        System.out.println("Messages match: " + message.equals(received));
    }
}

class Demo {
    // Iterative Euclidean algorithm
    public static long gcd(long a, long b) {
        while (a != 0) {
            long r = b % a;
            b = a;
            a = r;
        }

        return b;
    }

    // Recursive Euclidean algorithm
    public static long gcdRecursive(long a, long b) {
        return (a==0) ? b : gcdRecursive(b%a, a);
    }

    // Extended Euclidean algorithm
    // Returns [gcd(a, b), x, y]
    public static long[] extendedGcd(long a, long b) {
        if (a == 0) return new long[]{b, 0, 1};

        long[] downstream = extendedGcd(b%a, a);
        return new long[]{
                downstream[0],
                downstream[2] - (b / a) * downstream[1],
                downstream[1]
        };
    }

    // Modular inverse using the extended Euclidean algorithm
    public static long modInverse(long a, long m) {
        long[] gcdOut = extendedGcd(a, m);
        if (gcdOut[0] != 1) throw new NoSuchElementException("a^-1 does not exist");

        return (gcdOut[1] % m + m) % m;
    }

    // Modular inverse using Fermat's little theorem
    // Assumes m is prime
    public static long modInverseFermat(long a, long m) {
        return modPower(a, m - 2, m);
    }

    // Fast exponentiation
    public static long power(long val, long p) {
        if (p == 0) return 1;
        
        if (p % 2 == 0) return power(val * val, p / 2);
        else return val * power(val * val, p / 2);
    }

    // Modular fast exponentiation
    public static long modPower(long val, long p, long m) {
        if (m == 1) return 0;

        val = (val % m + m) % m;

        if (p == 0) return 1;

        if (p % 2 == 0) return modPower((val * val) % m, p / 2, m) % m;
        else return (val % m) * modPower((val * val) % m, p / 2, m) % m;
    }

    // Diffie-Hellman public key
    public static long dhPublicKey(long g, long privateKey, long p) {
        return modPower(g, privateKey, p);
    }

    // Diffie-Hellman shared secret
    public static long dhSharedSecret(long publicKey, long privateKey, long p) {
        return modPower(publicKey, privateKey, p);
    }
}