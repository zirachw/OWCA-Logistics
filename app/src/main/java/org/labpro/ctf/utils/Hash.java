package org.labpro.ctf.utils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// Made with love by k4tou - Converted to Java
public class Hash {

    // Left rotation for 64-bit integers
    private static long l64(long a, int n) {
        return ((a << n) | (a >>> (64 - n))) & 0xFFFFFFFFFFFFFFFFL;
    }

    // Convert 5x5 state matrix to byte array
    private static byte[] stateToBytes(long[][] stateMatrix) {
        // this is a 5x5 matrix of 64-bit words
        // each word is 8 bytes, so we need 5 * 5 * 8 = 200 bytes

        byte[] result = new byte[200];
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                long val = stateMatrix[x][y];
                int idx = 8 * (x + 5 * y);
                for (int i = 0; i < 8; i++) {
                    result[idx + i] = (byte) ((val >>> (8 * i)) & 0xFF);
                }
            }
        }
        return result;
    }

    // Convert byte array to 5x5 state matrix
    private static long[][] bytesToState(byte[] bytesArray) {
        // same like state but matrix

        long[][] matrix = new long[5][5];
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                long val = 0;
                int idx = 8 * (x + 5 * y);
                for (int i = 0; i < 8; i++) {
                    if (idx + i < bytesArray.length) {
                        val |= ((long) (bytesArray[idx + i] & 0xFF)) << (8 * i);
                    }
                }
                matrix[x][y] = val;
            }
        }
        return matrix;
    }

    // Keccak permutation function
    private static long[][] permute(long[][] stateMatrix) {
        // permutation (indeed)

        // Rounds (hmm, why i used this?)
        long[] RC = {
            0x0000000000000001L, 0x0000000000008082L, 0x800000000000808AL, 0x8000000080008000L,
            0x000000000000808BL, 0x0000000080000001L, 0x8000000080008081L, 0x8000000000008009L,
            0x000000000000008AL, 0x0000000000000088L, 0x0000000080008009L, 0x000000008000000AL,
            0x000000008000808BL, 0x800000000000008BL, 0x8000000000008089L, 0x8000000000008003L,
            0x8000000000008002L, 0x8000000000000080L, 0x000000000000800AL, 0x800000008000000AL,
            0x8000000080008081L, 0x8000000000008080L, 0x0000000080000001L, 0x8000000080008008L
        };

        // Rotation offsets
        int[][] R = {
            {0, 36, 3, 41, 18},
            {1, 44, 10, 45, 2},
            {62, 6, 43, 15, 61},
            {28, 55, 25, 21, 56},
            {27, 20, 39, 8, 14}
        };

        // Deep copy of state matrix
        long[][] A = new long[5][5];
        for (int i = 0; i < 5; i++) {
            System.arraycopy(stateMatrix[i], 0, A[i], 0, 5);
        }

        // 24 rounds
        for (int roundIdx = 0; roundIdx < 24; roundIdx++) {
            // θ (Theta)
            long[] C = new long[5];
            for (int x = 0; x < 5; x++) {
                C[x] = A[x][0] ^ A[x][1] ^ A[x][2] ^ A[x][3] ^ A[x][4];
            }

            long[] D = new long[5];
            for (int x = 0; x < 5; x++) {
                D[x] = C[Math.floorMod(x - 1, 5)] ^ l64(C[(x + 1) % 5], 1);
            }

            for (int x = 0; x < 5; x++) {
                for (int y = 0; y < 5; y++) {
                    A[x][y] ^= D[x];
                }
            }

            // ρ (Rho) and π (Pi)
            long[][] B = new long[5][5];
            for (int x = 0; x < 5; x++) {
                for (int y = 0; y < 5; y++) {
                    B[y][(2 * x + 3 * y) % 5] = l64(A[x][y], R[x][y]);
                }
            }

            // χ (Chi)
            for (int x = 0; x < 5; x++) {
                for (int y = 0; y < 5; y++) {
                    A[x][y] = B[x][y] ^ ((~B[(x + 1) % 5][y]) & B[(x + 2) % 5][y]);
                }
            }

            // ι (Iota)
            A[0][0] ^= RC[roundIdx];
        }

        return A;
    }

    // Main encryption/hashing function
    public static String encrypt(String inputData) {
        return encrypt(inputData.getBytes(StandardCharsets.UTF_8));
    }

    public static String encrypt(byte[] inputData) {
        // Constants
        final int RATE = 136; // Rate in bytes (1088 bits)
        final int OUTPUT_LEN = 16; // Output size in bytes (256 bits)
        final byte SUFFIX = 0x01; // Suffix

        long[][] state = new long[5][5];

        // Create padded data
        List<Byte> paddedDataList = new ArrayList<>();
        for (byte b : inputData) {
            paddedDataList.add(b);
        }
        paddedDataList.add(SUFFIX);

        int padLen = RATE - (paddedDataList.size() % RATE);
        if (padLen == 1) {
            paddedDataList.add((byte) 0x80);
        } else {
            for (int i = 0; i < padLen - 1; i++) {
                paddedDataList.add((byte) 0x00);
            }
            paddedDataList.add((byte) 0x80);
        }

        // Convert list to array
        byte[] paddedData = new byte[paddedDataList.size()];
        for (int i = 0; i < paddedDataList.size(); i++) {
            paddedData[i] = paddedDataList.get(i);
        }

        // Process blocks
        for (int i = 0; i < paddedData.length; i += RATE) {
            int blockSize = Math.min(RATE, paddedData.length - i);
            byte[] block = new byte[blockSize];
            System.arraycopy(paddedData, i, block, 0, blockSize);

            byte[] stateBytes = stateToBytes(state);
            for (int j = 0; j < block.length; j++) {
                stateBytes[j] ^= block[j];
            }
            state = bytesToState(stateBytes);

            state = permute(state);
        }

        // Squeezing phase, so we can hash long string with consistent len
        List<Byte> outputList = new ArrayList<>();

        while (outputList.size() < OUTPUT_LEN) {
            byte[] stateBytes = stateToBytes(state);
            int bytesToAdd = Math.min(RATE, OUTPUT_LEN - outputList.size());
            for (int i = 0; i < bytesToAdd; i++) {
                outputList.add(stateBytes[i]);
            }

            if (outputList.size() < OUTPUT_LEN) {
                state = permute(state);
            }
        }

        // Convert to hex string
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < OUTPUT_LEN; i++) {
            result.append(String.format("%02x", outputList.get(i) & 0xFF));
        }

        return result.toString();
    }

    public static void main(String[] args) {
        String inputData = "refkiganteng888";

        System.out.println("Data length: " + inputData.length());
        String hashValue = encrypt(inputData);
        System.out.println("Hash sign: " + hashValue);
    }
}
