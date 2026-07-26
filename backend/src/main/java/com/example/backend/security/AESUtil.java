package com.example.backend.security;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class AESUtil {

    private AESUtil() {
    }

    public static SecretKey generateKey() throws NoSuchAlgorithmException {

        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(256);

        return keyGenerator.generateKey();
    }

    public static void encryptFile(
            String inputFile,
            String outputFile,
            SecretKey secretKey) throws Exception {

        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);

        FileInputStream fis = new FileInputStream(inputFile);
        FileOutputStream fos = new FileOutputStream(outputFile);

        byte[] buffer = new byte[4096];
        int bytesRead;

        while ((bytesRead = fis.read(buffer)) != -1) {

            byte[] output = cipher.update(buffer, 0, bytesRead);

            if (output != null) {
                fos.write(output);
            }
        }

        byte[] outputBytes = cipher.doFinal();

        if (outputBytes != null) {
            fos.write(outputBytes);
        }

        fis.close();
        fos.close();
    }
    public static void decryptFile(
        String inputFile,
        String outputFile,
        SecretKey secretKey) throws Exception {

    Cipher cipher = Cipher.getInstance("AES");
    cipher.init(Cipher.DECRYPT_MODE, secretKey);

    FileInputStream fis = new FileInputStream(inputFile);
    FileOutputStream fos = new FileOutputStream(outputFile);

    byte[] buffer = new byte[4096];
    int bytesRead;

    while ((bytesRead = fis.read(buffer)) != -1) {

        byte[] output = cipher.update(buffer, 0, bytesRead);

        if (output != null) {
            fos.write(output);
        }
    }

    byte[] outputBytes = cipher.doFinal();

    if (outputBytes != null) {
        fos.write(outputBytes);
    }

    fis.close();
    fos.close();
}
}