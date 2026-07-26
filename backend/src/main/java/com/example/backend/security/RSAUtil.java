package com.example.backend.security;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;

public class RSAUtil {

    private static final String KEY_FOLDER = "keys";

    /*
     * Generate a separate RSA-4096 key pair
     * for an individual user.
     */
    public static String[] generateKeyPair(Long userId) throws Exception {

        File userFolder =
                new File(KEY_FOLDER + "/user_" + userId);

        if (!userFolder.exists()) {
            userFolder.mkdirs();
        }

        String publicKeyPath =
                userFolder.getPath() + "/public.key";

        String privateKeyPath =
                userFolder.getPath() + "/private.key";


        KeyPairGenerator generator =
                KeyPairGenerator.getInstance("RSA");

        generator.initialize(
                4096,
                new SecureRandom()
        );

        KeyPair pair =
                generator.generateKeyPair();


        PublicKey publicKey =
                pair.getPublic();

        PrivateKey privateKey =
                pair.getPrivate();


        try (FileOutputStream fos =
                     new FileOutputStream(publicKeyPath)) {

            fos.write(publicKey.getEncoded());
        }


        try (FileOutputStream fos =
                     new FileOutputStream(privateKeyPath)) {

            fos.write(privateKey.getEncoded());
        }


        return new String[]{
                publicKeyPath,
                privateKeyPath
        };
    }


    /*
     * Load user's RSA public key
     */
    public static PublicKey loadPublicKey(
            String publicKeyPath) throws Exception {

        byte[] keyBytes =
                Files.readAllBytes(
                        Path.of(publicKeyPath)
                );

        KeyFactory keyFactory =
                KeyFactory.getInstance("RSA");


        return keyFactory.generatePublic(
                new X509EncodedKeySpec(keyBytes)
        );
    }


    /*
     * Load user's RSA private key
     */
    public static PrivateKey loadPrivateKey(
            String privateKeyPath) throws Exception {

        byte[] keyBytes =
                Files.readAllBytes(
                        Path.of(privateKeyPath)
                );

        KeyFactory keyFactory =
                KeyFactory.getInstance("RSA");


        return keyFactory.generatePrivate(
                new PKCS8EncodedKeySpec(keyBytes)
        );
    }


    /*
     * RSA encrypt AES key using
     * THIS USER'S public key.
     */
    public static String encryptAESKey(
            SecretKey secretKey,
            String publicKeyPath) throws Exception {

        PublicKey publicKey =
                loadPublicKey(publicKeyPath);


        Cipher cipher =
                Cipher.getInstance(
                        "RSA/ECB/OAEPWithSHA-256AndMGF1Padding"
                );

        OAEPParameterSpec oaepParams =
                new OAEPParameterSpec(
                        "SHA-256",
                        "MGF1",
                        MGF1ParameterSpec.SHA256,
                        PSource.PSpecified.DEFAULT
                );

        cipher.init(
                Cipher.ENCRYPT_MODE,
                publicKey,
                oaepParams
        );


        byte[] encryptedKey =
                cipher.doFinal(
                        secretKey.getEncoded()
                );


        return Base64
                .getEncoder()
                .encodeToString(encryptedKey);
    }


    /*
     * RSA decrypt AES key using
     * THIS USER'S private key.
     */
    public static SecretKey decryptAESKey(
            String encryptedAESKey,
            String privateKeyPath) throws Exception {

        PrivateKey privateKey =
                loadPrivateKey(privateKeyPath);


        Cipher cipher =
                Cipher.getInstance(
                        "RSA/ECB/OAEPWithSHA-256AndMGF1Padding"
                );

        OAEPParameterSpec oaepParams =
                new OAEPParameterSpec(
                        "SHA-256",
                        "MGF1",
                        MGF1ParameterSpec.SHA256,
                        PSource.PSpecified.DEFAULT
                );

        cipher.init(
                Cipher.DECRYPT_MODE,
                privateKey,
                oaepParams
        );


        byte[] decoded =
                Base64.getDecoder()
                        .decode(encryptedAESKey);


        byte[] aesKey =
                cipher.doFinal(decoded);


        return new SecretKeySpec(
                aesKey,
                "AES"
        );
    }
}