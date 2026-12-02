package aisd.q14_dft;

import java.util.Arrays;
import java.util.stream.IntStream;

public class Main {
    public static void main(String[] args) {
        // ==========================================================================
        System.out.println("=== Discrete Fourier Transform Example ===");

        Complex[] values = {
                new Complex(1, 0),
                new Complex(2, 0),
                new Complex(3, 0),
                new Complex(4, 0)
        };

        System.out.println("Input: " + Arrays.toString(values));

        Complex[] dft = FourierTransform.dft(values);
        System.out.println("DFT: " + Arrays.toString(dft));

        // ==========================================================================
        System.out.println("=== Fast Fourier Transform Example ===");

        Complex[] fft = FourierTransform.fft(values);
        System.out.println("FFT: " + Arrays.toString(fft));

        // ==========================================================================
        System.out.println("=== Inverse FFT Example ===");

        Complex[] restored = FourierTransform.inverseFft(fft);
        System.out.println("Restored: " + Arrays.toString(restored));

        // ==========================================================================
        System.out.println("=== Polynomial Multiplication Example ===");

        int[] third = {2, -1, 3, -7, 1};
        int[] fourth = {-2, 0, 1};

        System.out.println("A: " + Arrays.toString(third));
        System.out.println("B: " + Arrays.toString(fourth));
        System.out.println("A * B: " +
                Arrays.toString(Polynomial.multiply(third, fourth)));
    }
}

record Complex(double real, double imaginary) {
    public static final Complex ZERO = new Complex(0, 0);
    public static final Complex ONE = new Complex(1, 0);

    public Complex add(Complex other) {
        return new Complex(
                this.real + other.real,
                this.imaginary + other.imaginary
        );
    }

    public Complex subtract(Complex other) {
        return new Complex(
                this.real - other.real,
                this.imaginary - other.imaginary
        );
    }

    public Complex multiply(Complex other) {
        return new Complex(
                this.real * other.real - this.imaginary * other.imaginary,
                this.imaginary * other.real + this.real * other.imaginary
        );
    }

    public Complex divide(double divisor) {
        return new Complex(this.real / divisor, this.imaginary / divisor);
    }

    public Complex conjugate() {
        return new Complex(this.real, -this.imaginary);
    }

    public static Complex fromAngle(double angle) {
        return new Complex(Math.cos(angle), Math.sin(angle));
    }

    @Override
    public String toString() {
        double realPart = Math.abs(real) < 1e-10 ? 0 : real;
        double imaginaryPart = Math.abs(imaginary) < 1e-10 ? 0 : imaginary;

        return String.format(
                java.util.Locale.ROOT,
                "%.4f%+.4fi", realPart, imaginaryPart
        );
    }
}

class FourierTransform {

    public static Complex[] dft(Complex[] values) {
        int size = values.length;
        Complex[] result = new Complex[size];

        for (int k = 0; k < size; k++) {
            result[k] = Complex.ZERO;

            for (int j = 0; j < size; j++) {
                double angle = -2 * Math.PI * j * k / size;

                result[k] = result[k].add(Complex.fromAngle(angle).multiply(values[j]));
            }
        }

        return result;
    }

    public static Complex[] fft(Complex[] values) {
        int size = values.length;
        if (size == 0 || Integer.bitCount(size) != 1) {
            throw new IllegalArgumentException(
                    "Size must be a positive power of two"
            );
        }

        // Base case
        if (size == 1) return values;

        Complex[] even = new Complex[size / 2];
        Complex[] odd = new Complex[size / 2];

        // Split elements by index parity
        for (int i = 0; i < size / 2; i++) {
            even[i] = values[2 * i];
            odd[i] = values[2 * i + 1];
        }

        // Recursive FFT of both arrays
        Complex[] resultEven = fft(even);
        Complex[] resultOdd = fft(odd);

        Complex[] result = new Complex[size];

        // Combine results
        for (int k = 0; k < size / 2; k++) {
            double angle = -2 * Math.PI * k / size;
            Complex rotatedOdd = Complex.fromAngle(angle).multiply(resultOdd[k]);

            result[k] = resultEven[k].add(rotatedOdd);
            result[size / 2 + k] = resultEven[k].subtract(rotatedOdd);
        }

        return result;
    }

    public static Complex[] inverseFft(Complex[] values) {
        Complex[] result = fft(values);
        int size = values.length;
        if (size == 1) return values;

        result[0] = result[0].divide(size);
        result[size / 2] = result[size/2].divide(size);

        for (int k = 1; k < size / 2; k++) {
            Complex temp = result[k];
            result[k] = result[size - k].divide(size);
            result[size - k] = temp.divide(size);
        }

        return result;
    }
}

class Polynomial {
    public static long[] multiply(int[] first, int[] second) {
        if (first.length == 0 || second.length == 0) {
            return new long[0];
        }

        // Pad arrays
        int resultLength = first.length + second.length - 1;

        int size = (resultLength <= 1)
                ? 1
                : Integer.highestOneBit(resultLength - 1) << 1;

        Complex[] firstPadded = new Complex[size];
        Complex[] secondPadded = new Complex[size];

        for (int i = 0; i < size; i++) {
            firstPadded[i] = i < first.length ? new Complex(first[i], 0) : Complex.ZERO;
            secondPadded[i] = i < second.length ? new Complex(second[i], 0) : Complex.ZERO;
        }

        // Perform FFT on both arrays
        Complex[] fftFirst = FourierTransform.fft(firstPadded);
        Complex[] fftSecond = FourierTransform.fft(secondPadded);

        // Multiply pointwise
        Complex[] fftResult = IntStream.range(0, size)
                .mapToObj(i -> fftFirst[i].multiply(fftSecond[i]))
                .toArray(Complex[]::new);

        // Perform inverse FFT
        Complex[] result = FourierTransform.inverseFft(fftResult);

        // Extract and round coefficients
        return Arrays.stream(result)
                .limit(resultLength)
                .mapToLong(c -> Math.round(c.real()))
                .toArray();
    }
}