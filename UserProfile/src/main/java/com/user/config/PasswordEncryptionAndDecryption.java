package com.user.config;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * This class provides methods for encrypting and decrypting strings using
 * the RC4 stream cipher. It includes utilities for key initialization,
 * encryption, hash addition, and decryption.
 *
 * The class uses a predefined hexadecimal table and supports the split
 * encryption of long strings as well as padding when hashing is required.
 *
 * Note: The RC4 implementation within this class is custom and not
 * cryptographically secure; it should not be used for sensitive data or
 * production security purposes.
 */

public class PasswordEncryptionAndDecryption {
    private static final String HEX_TABLE =
            "0123456789ABCDEF" +
                    "1032547698BADCFE" +
                    "23016745AB89EFCD" +
                    "32107654BA98FEDC" +
                    "45670123CDEF89AB" +
                    "54761032DCFE98BA" +
                    "67452301EFCDAB89" +
                    "76543210FEDCBA98" +
                    "89ABCDEF01234567" +
                    "98BADCFE10325476" +
                    "AB89EFCD23016745" +
                    "BA98FEDC32107654" +
                    "CDEF89AB45670123" +
                    "DCFE98BA54761032" +
                    "EFCDAB8967452301" +
                    "FEDCBA9876543210";

    private static final int KEY_LIMIT = 10;
    private static int[] saveTable;
    private static String saveKey = "";
    private static final int[] rctable = new int[256];
    private static final int HASH_LIMIT = 32;

    /**
     * Encrypts the given input string using a custom encryption algorithm.
     * The method splits the input into chunks of up to 20 characters,
     * applies a hashing function with a predefined key to each chunk,
     * and concatenates the encrypted results into a single output string.
     *
     * @param inputString the input string to be encrypted. If the input is null or empty, the method returns an empty string.
     * @return the encrypted representation of the input string as a single concatenated string.
     */

    public static String encrypt(String inputString) {
        if (inputString == null || inputString.isEmpty()) {
            return ""; // Return an empty string if input is null or empty
        }

        String key = "1gf:dUR(DS=29q0+"; // Key used in the encryption
        StringBuilder encryptedString = new StringBuilder();

        int length = inputString.length();
        int counter = 0;

        while (counter < length) {
            // Extract a substring of up to 20 characters
            int end = Math.min(counter + 20, length);
            String substring = inputString.substring(counter, end);

            // Apply addHash logic to the substring
            encryptedString.append(addHash(key, substring));

            counter += 20;
        }

        return encryptedString.toString();
    }

    /**
     * Encrypts the given data string using the specified key string and returns
     * the resulting hexadecimal representation of the encrypted data. The method
     * applies the RC4 encryption algorithm, with the data string being padded
     * or truncated to a predefined length limit if necessary.
     *
     * @param keyString the key used to initialize the RC4 encryption algorithm.
     *                  It must be a non-null string.
     * @param dataString the data string to be encrypted. It must be a non-null
     *                   string and will be converted to binary values for processing.
     * @return a hexadecimal string representing the encrypted data. If the input
     *         strings are invalid or empty, it returns an appropriate processed output.
     */

    public static String addHash(String keyString, String dataString) {
        // Initialize RC4
        rc4Init(keyString, rctable);

        // Turn the data string into a series of binary integer byte values
        byte[] dataBytes = dataString.getBytes(StandardCharsets.UTF_8);
        int dlen = dataBytes.length;

        // If necessary, pad the data string with zeros
        if (dlen < HASH_LIMIT) {
            byte[] paddedData = new byte[HASH_LIMIT];
            System.arraycopy(dataBytes, 0, paddedData, 0, dlen);
            dataBytes = paddedData;
            dlen = HASH_LIMIT;
        }

        if (dlen > HASH_LIMIT) {
            dlen = HASH_LIMIT;
        }

        // Loop through the data string and encrypt the result
        int rccount = 0;
        int rcswap = 0;
        StringBuilder dataHex = new StringBuilder();

        for (int kloc = 0; kloc < dlen; kloc++) {
            rccount = (rccount + 1) % 256;
            int ktemp = rctable[rccount];
            rcswap = (rcswap + ktemp) % 256;

            // Swap values in rctable
            rctable[rccount] = rctable[rcswap];
            rctable[rcswap] = ktemp;

            ktemp = (ktemp + rctable[rccount]) % 256;

            // XOR and convert to hex
            int xoredValue = dataBytes[kloc] ^ rctable[ktemp];
            dataHex.append(String.format("%02X", xoredValue & 0xFF));
        }

        return dataHex.toString();
    }

    /**
     * Initializes the RC4 encryption table based on the provided key string.
     * This method processes the key string into binary integer values, initializes
     * an RC4 state table, and performs permutation of the table using the key data.
     * It also caches the key and table for potential reuse.
     *
     * @param keyString the key string to initialize the RC4 encryption table.
     *                  It is used to generate the permutation sequence for the table.
     *                  The key string must not be null or empty and is truncated to a predefined limit.
     * @param rcTable   an integer array representing the RC4 state table.
     *                  This table is populated and modified in the method to contain the final RC4 permutation state.
     */

    public static void rc4Init(String keyString, int[] rcTable) {
        int[] dataInt = new int[1024];
        int slen = keyString.length();
        int dlen = 0;

        // Check for key match with previous initialization
        if (keyString.substring(0, Math.min(KEY_LIMIT, slen)).equals(saveKey)) {
            System.arraycopy(saveTable, 0, rcTable, 0, saveTable.length);
            return;
        }

        // Turn the key string into binary integer byte values
        slen = Math.min(slen, KEY_LIMIT);
        for (int kloc = 0; kloc < slen; kloc++) {
            int ktemp = keyString.charAt(kloc);

            if (ktemp < 256) {
                dataInt[dlen++] = ktemp;
            } else if (ktemp < 256 * 256) {
                dataInt[dlen + 1] = ktemp % 256;
                ktemp /= 256;
                dataInt[dlen] = ktemp % 256;
                dlen += 2;
            } else if (ktemp < 256 * 256 * 256) {
                dataInt[dlen + 2] = ktemp % 256;
                ktemp /= 256;
                dataInt[dlen + 1] = ktemp % 256;
                ktemp /= 256;
                dataInt[dlen] = ktemp % 256;
                dlen += 3;
            } else {
                dataInt[dlen + 3] = ktemp % 256;
                ktemp /= 256;
                dataInt[dlen + 2] = ktemp % 256;
                ktemp /= 256;
                dataInt[dlen + 1] = ktemp % 256;
                ktemp /= 256;
                dataInt[dlen] = ktemp % 256;
                dlen += 4;
            }
        }

        // Initialize the RC4 state table
        for (int rccount = 0; rccount < 256; rccount++) {
            rcTable[rccount] = rccount;
        }

        int rcswap = 0;
        int kloc = 0;

        for (int rccount = 0; rccount < 256; rccount++) {
            int ktemp = rcTable[rccount];
            rcswap = (rcswap + ktemp + dataInt[kloc]) % 256;

            // Swap values in the table
            rcTable[rccount] = rcTable[rcswap];
            rcTable[rcswap] = ktemp;

            kloc = (kloc + 1) % dlen;
        }

        // Save the table and key for reuse
        saveTable = Arrays.copyOf(rcTable, rcTable.length);
        saveKey = keyString.substring(0, Math.min(KEY_LIMIT, keyString.length()));
    }

    /**
     * Decrypts an encrypted hexadecimal string using the provided key through the RC4 decryption algorithm.
     * The method converts the encrypted hex string back into bytes, initializes RC4 with the key,
     * and applies the RC4 decryption process to the data. The decrypted bytes are then
     * converted into a trimmed UTF-8 encoded string.
     *
     * @param encryptedString the hexadecimal string representing the encrypted data.
     *                        If null or empty, the method will return an empty string.
     * @param key             the key used to initialize the RC4 decryption algorithm.
     *                        This key must not be null or empty.
     * @return the decrypted string, converted as UTF-8, or an empty string if the input is null or empty.
     */

    public static String decrypt(String encryptedString, String key) {
        if (encryptedString == null || encryptedString.isEmpty()) {
            return ""; // Return an empty string if input is null or empty
        }

        // Initialize RC4 with the same key
        rc4Init(key, rctable);

        // Convert the encrypted hex string back to bytes
        int dataLength = encryptedString.length() / 2;
        byte[] encryptedBytes = new byte[dataLength];
        for (int i = 0; i < dataLength; i++) {
            int index = i * 2;
            encryptedBytes[i] = (byte) Integer.parseInt(encryptedString.substring(index, index + 2), 16);
        }

        // Decrypt the data bytes
        int rccount = 0;
        int rcswap = 0;
        byte[] decryptedBytes = new byte[dataLength];

        for (int kloc = 0; kloc < dataLength; kloc++) {
            rccount = (rccount + 1) % 256;
            int ktemp = rctable[rccount];
            rcswap = (rcswap + ktemp) % 256;

            // Swap values in rctable
            rctable[rccount] = rctable[rcswap];
            rctable[rcswap] = ktemp;

            ktemp = (ktemp + rctable[rccount]) % 256;

            // XOR the encrypted byte with the RC4 keystream
            decryptedBytes[kloc] = (byte) (encryptedBytes[kloc] ^ rctable[ktemp]);
        }

        // Convert decrypted bytes back to a string
        return new String(decryptedBytes, StandardCharsets.UTF_8).trim();
    }

}