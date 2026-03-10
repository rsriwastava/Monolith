package com.quantlab.core.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

public class CryptoUtil {
    private static final Logger LOGGER = LogManager.getLogger(CryptoUtil.class);

    public static String decryptData(String data) throws NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException, InvalidKeySpecException {
        LOGGER.info("Inside decryptData().. data: {}", data);
        String privateKeyString = new String("MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCFUzC5vjk/rlDNqzxP84y2iLpRcXd1fPB45IgUMpBa9kVIdPDwqnKDgUz6FeU2NgAc/cYeQig7vRzAoCzQS8jWwrQwcm1B7KCe4KzW0c7ZI7oWzFu9R7HMKGPnoEropXVRxDhVtXvxitQB9HqMHS50cGTUNZcUjY1JpAlTeeMZ0oio7bDHokfA+a5YlyWBkUBjEzjzYe1ODupoRicV4mqbXjKQsy+DWvmLxzzGGN9s7/CNlbD1nvdfOlsN9VCphQ4i9DJSHP4K9SHkl8YrWserAFOiKV1q5wKHOi2VFYKxc0GtednYXNCWfWwnQ6ParfgfB3kHBDEFHJCmXzD6ae8dAgMBAAECggEABPKRXFMyzKorVXaFRnJDRoLMZzlOtY1tXw8b/aPit31sFMRCLKwmk7q4oI8vclOOrYS9VWIfHBhoeL147EHjshSHm0SjyU5+p2avA0nF40jwHuh2fw+qCWl2S6InJXr+X4pojMWvU8dTFr97zLdIggmptDZI5Ppbw9/SeMaNJugbU+/rDRUuVhtgVJDlBI5kch/PlwLRcHVLTYOloT3ej3Xo5E2OKhjs1+kvlr5g3DbdozEoPkaJJEH2zRid/fgG+LoXiZkJXnX+UGCxPA1rh0OH8fHKA48s8whVsTtfs2sIBjJJ8vsBK1hfMw7Tz7eeC3z35kW2sCWmIEuTKEvwAQKBgQDTdBnjAdPDHQGJX/Rpq7c6BXdlosQiVdVZ+YXcKxOId4rJXvnAxb59uzSGp8R58ShebZd4MevKp0GcP3T41G3i28ec/UHSBMeelXLOzE7D+tVCuFhAOK/28mO8HO8itAlsnspyYMLLTIkqVlsifny/ntxVowbVELMSXbRH32frNQKBgQChaYnOFp/Xqa8LttKRKATd4+XAEgwPrWkrFZk5j34P5QocVGoD1HGl1P22IDpVNenm9gPBPsaavYobiYKLWYJwQFNK1nrcE7f1KjJFMAfZFwELSMrNeaszxR+hTe6ypLRq0qb3wS96g+WsZwK6xsdZ26QLeHOS6rFBBs3qYdcJSQKBgQC+AdPJIrkw2H2q/ehYlA6/Om5Bi/MGj255vThF0QdqV1EFBi0Sxh4YSQI4BcUNdmA6CexT+zfQEF9qkbMAbZKYibljHkfo+paNr+lMXlZg0KKVo6TZgJbOJpzsSmuwGWtmiYGNKdmgaRPQUWzvIA3k+lEvOqFHEAx5cm4vL1boCQKBgHx0Jme7tAUR9UC/9v0q8Q2xIT2F7LzNxTAOGDV0eQuCWthbEd7gF7x4TCL4GGIJDs8g0uZWI8W97NWsofYVzugEAPTMCLDVl1o17crA7Nwqy4hK2OuzKxjgnbG+qBQfwGg5Abo3vwbk2dqjFkyy5ZRYMNUTS3F0+bScrXpRc/7ZAoGBAM01y4Bi+nMjo85sWmV2zqImbSrg3GXMuq3+aepIOv22cdrjWefKLsNhdeQfPAWTXfh30iMEVzrtmnv2awqcWHF0qWVfloz0VPNivy2DA7PivH7uYyJPtebnrhTy9itFLVAkmyV2WmlTpDqd+uXtRmdvLn6yYHQ2iFO3pgm2xCUM").replaceAll("\\s", "");
      //  String privateKeyString = new String("MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDJ9jBkRmYo51A4wUmLW4ksd3A6C2B3e7XwR+vbtzBjwFh8NujZHTMkudw2HuFNJA/Q8/hOn3baibIJatQd3hzsaKCF5nBSjxng/2OHmuRXXO8Ua2HB45pZBybAXNnPMzv4Kt/zUww+acRYHqeneoD2WtKdo82+PtQXItPosTipRLVSywRoaekwavWyBBcumGwwMlqdSedP9Jd2JeRyBvq5twe9H5JE+RF3HYj2VlRwmkWU+fXdVB+cxLiJ2Hv0f6j6oJXjwWpxLdWxkyZPv/NEZKMjPL0oFAuUA7oIu/2EGEDizvPn4vDJAmZvRtGUaScFHVOQrZIZkbSu4X3AVBMxAgMBAAECggEAGYme3t8kBeIR+8s9IHkHpG7J6x0LKrCi9eoyQcstPD/TMInE8cdGc0tpNBK9jIKV2WcwK8jwP3wP3i76+Xffkmk8exIDe/0KWbARhtEoNH/U33EgoGLGXqGP3d0f0Zp558yMGvmSX8YCBN6DdqL/8abUYQiYeIj7Sp2lzBO0xXpnxyMK5F43LfO0TzkYiTrjvV7efqPha18GiUIUMBvPuhKM/hq21nNrUuXlQEdje1ckeMlENHWxL8gyDoL6JQeie9S6VbnS7Iqg7SnnJrHGvTKqA8E32bTKiCG0lt32RBZhD9Dc7TNskXEDnfBBqub49ZxRiw82YoWVeFHTjSx6EQKBgQD/6IjaR5WmXy3lwDx+Vg1l9UaZZypDV7yGvLxO30RHXm/R3hm2+a/TFORyvRBNVW1y0XJNTuHh1NrA6Fj81T8m5ApHPn9jv67R6O3Fi0bn+XEXJ1nfU1xiOsRoRVP+xbJ+4SHMtU7DRhJmx8BGwzSdsSczeLLz5HKSpUFUN4/NHQKBgQDKCLU0XyJuXppRATaJa7qpDXXYVWfFWxb7rZ+pdjdyFfq4bi8xC2TeLUxzitbDVoeetqAQLQRO+RTxVoXPIasZiUA07fjioaGxF8vESEJiGXNHFRYwn4hrsOkrv66j84rSxlXsOSXe1ZX6b2YuC1rI4pxpM+mlCvSQeoaeZdPGJQKBgHQi5aiaABJG859mxI1ZJC93RpjrtsRlFsvW72aj8GqrMvf9YZImcmLLAnoHz1QpRshqwQLQn7ZLURNm3quvYz+VEg0PEeUE4qOkn/Ocp4szKt2lICY3wJ9bqDLh86KVudHW/e3XAm2gaU13rYzvnftKoE29owkITe67TJCZvosJAoGAZ63QT/ACW2FxD+Dve9YtFFQ0BbDOcBku0jlnli90hLeC0uK4lRKj0OCuOx0k2Vmuf2R4/9QaQezRMoiUYpeElrY4nPECqEsKDzeG+lOavX0SC4hmus0j1SAUiL71gG2a8E+YCIHLTW+OZ9aDOV3aWPzyB4r8fBYDK6G1M9RNuYECgYAqmUwVxC8E0GUOVz+FTMbvLPRSs1/sZjAa1bzd9cS9pyuQkZNG5fK3Hx8MYVIMFsZ43+/JlZvRu5gVEOAobDZBrpWYinvaqQ9jZa8QKAFyYsMKrhyDIlb1tXaqrWSaY6HuFVWcs7yPOioG9XAroGZS9CrJlgXMl4zUNmt0croWIw==").replaceAll("\\s", "");
        byte[] keyBytes = Base64.getDecoder().decode(privateKeyString.getBytes(StandardCharsets.UTF_8));
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory fact = KeyFactory.getInstance("RSA");
        PrivateKey PRIVATE_KEY = fact.generatePrivate(keySpec);
        byte[] encryptedMessage = Base64.getDecoder().decode(data);
        Cipher decryptionCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        decryptionCipher.init(Cipher.DECRYPT_MODE, PRIVATE_KEY);
        byte[] decryptedMessage = decryptionCipher.doFinal(encryptedMessage);
        String decryptedData = new String(decryptedMessage);
        LOGGER.info("Decrypted string.. decryptedData: {}", decryptedData);
        return decryptedData;
    }

    public static String encryptData(String data) throws CryptoException {
        LOGGER.info("Inside encryptData().. Plain text length: {}", data.length());

        try {
            // Load the public key from an external source (e.g., environment variable)
            String privateKeyString = new String("MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCFUzC5vjk/rlDNqzxP84y2iLpRcXd1fPB45IgUMpBa9kVIdPDwqnKDgUz6FeU2NgAc/cYeQig7vRzAoCzQS8jWwrQwcm1B7KCe4KzW0c7ZI7oWzFu9R7HMKGPnoEropXVRxDhVtXvxitQB9HqMHS50cGTUNZcUjY1JpAlTeeMZ0oio7bDHokfA+a5YlyWBkUBjEzjzYe1ODupoRicV4mqbXjKQsy+DWvmLxzzGGN9s7/CNlbD1nvdfOlsN9VCphQ4i9DJSHP4K9SHkl8YrWserAFOiKV1q5wKHOi2VFYKxc0GtednYXNCWfWwnQ6ParfgfB3kHBDEFHJCmXzD6ae8dAgMBAAECggEABPKRXFMyzKorVXaFRnJDRoLMZzlOtY1tXw8b/aPit31sFMRCLKwmk7q4oI8vclOOrYS9VWIfHBhoeL147EHjshSHm0SjyU5+p2avA0nF40jwHuh2fw+qCWl2S6InJXr+X4pojMWvU8dTFr97zLdIggmptDZI5Ppbw9/SeMaNJugbU+/rDRUuVhtgVJDlBI5kch/PlwLRcHVLTYOloT3ej3Xo5E2OKhjs1+kvlr5g3DbdozEoPkaJJEH2zRid/fgG+LoXiZkJXnX+UGCxPA1rh0OH8fHKA48s8whVsTtfs2sIBjJJ8vsBK1hfMw7Tz7eeC3z35kW2sCWmIEuTKEvwAQKBgQDTdBnjAdPDHQGJX/Rpq7c6BXdlosQiVdVZ+YXcKxOId4rJXvnAxb59uzSGp8R58ShebZd4MevKp0GcP3T41G3i28ec/UHSBMeelXLOzE7D+tVCuFhAOK/28mO8HO8itAlsnspyYMLLTIkqVlsifny/ntxVowbVELMSXbRH32frNQKBgQChaYnOFp/Xqa8LttKRKATd4+XAEgwPrWkrFZk5j34P5QocVGoD1HGl1P22IDpVNenm9gPBPsaavYobiYKLWYJwQFNK1nrcE7f1KjJFMAfZFwELSMrNeaszxR+hTe6ypLRq0qb3wS96g+WsZwK6xsdZ26QLeHOS6rFBBs3qYdcJSQKBgQC+AdPJIrkw2H2q/ehYlA6/Om5Bi/MGj255vThF0QdqV1EFBi0Sxh4YSQI4BcUNdmA6CexT+zfQEF9qkbMAbZKYibljHkfo+paNr+lMXlZg0KKVo6TZgJbOJpzsSmuwGWtmiYGNKdmgaRPQUWzvIA3k+lEvOqFHEAx5cm4vL1boCQKBgHx0Jme7tAUR9UC/9v0q8Q2xIT2F7LzNxTAOGDV0eQuCWthbEd7gF7x4TCL4GGIJDs8g0uZWI8W97NWsofYVzugEAPTMCLDVl1o17crA7Nwqy4hK2OuzKxjgnbG+qBQfwGg5Abo3vwbk2dqjFkyy5ZRYMNUTS3F0+bScrXpRc/7ZAoGBAM01y4Bi+nMjo85sWmV2zqImbSrg3GXMuq3+aepIOv22cdrjWefKLsNhdeQfPAWTXfh30iMEVzrtmnv2awqcWHF0qWVfloz0VPNivy2DA7PivH7uYyJPtebnrhTy9itFLVAkmyV2WmlTpDqd+uXtRmdvLn6yYHQ2iFO3pgm2xCUM").replaceAll("\\s", "");
            if (privateKeyString == null || privateKeyString.isEmpty()) {
                throw new CryptoException("Public key environment variable is not set.");
            }
            byte[] keyBytes = Base64.getDecoder().decode(privateKeyString.getBytes(StandardCharsets.UTF_8));
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory fact = KeyFactory.getInstance("RSA");
            PrivateKey PRIVATE_KEY = fact.generatePrivate(keySpec);

            // Initialize the cipher for RSA encryption
            Cipher encryptionCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            encryptionCipher.init(Cipher.ENCRYPT_MODE, PRIVATE_KEY);

            // Encrypt the plain text
            byte[] encryptedMessage = encryptionCipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            String encryptedData = Base64.getEncoder().encodeToString(encryptedMessage);

            LOGGER.info("Encryption successful.");
            return encryptedData;
        } catch (NoSuchPaddingException | NoSuchAlgorithmException | InvalidKeyException |
                 IllegalBlockSizeException | BadPaddingException | InvalidKeySpecException e) {
            LOGGER.error("Error during encryption: {}", e.getMessage());
            throw new CryptoException("Encryption failed due to a cryptographic error.", e);
        } catch (IllegalArgumentException e) {
            LOGGER.error("Base64 decoding failed: {}", e.getMessage());
            throw new CryptoException("Base64 decoding failed. Invalid public key format.", e);
        } catch (Exception e) {
            LOGGER.error("Unexpected error: {}", e.getMessage());
            throw new CryptoException("Unexpected error during encryption.", e);
        }
    }

    /**
     * Custom exception for encryption/decryption errors.
     */
    public static class CryptoException extends Exception {
        public CryptoException(String message) {
            super(message);
        }

        public CryptoException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}


