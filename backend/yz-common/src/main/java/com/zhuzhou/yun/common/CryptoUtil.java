package com.zhuzhou.yun.common;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * AES-256-GCM：身份证与手机号加密入库；主密钥来自环境变量 YZ_CRYPTO_KEY。
 * <p>解密支持密钥轮换：主密钥解不开时，依次回退到 {@code YZ_CRYPTO_KEY_LEGACY}（逗号分隔）与内置开发密钥，
 * 避免更换密钥后历史数据直接 500；新数据一律用主密钥加密。</p>
 */
public final class CryptoUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    /** 内置开发密钥：仅用于本地，且只参与解密回退。 */
    private static final String DEV_KEY = "yunzhuzhou-local-dev-key-32bytes!";
    private static final byte[] PRIMARY = toKey(resolvePrimary());
    private static final List<byte[]> LEGACY = resolveLegacy();
    /** 密文最短长度：12 字节 IV + 16 字节 tag + 1 字节数据，Base64 后约 44 位。 */
    private static final int MIN_CIPHER_LENGTH = 40;

    private CryptoUtil() {}

    private static String resolvePrimary() {
        String key = System.getenv("YZ_CRYPTO_KEY");
        if (key == null || key.trim().isEmpty()) return DEV_KEY;
        return key.trim();
    }

    private static List<byte[]> resolveLegacy() {
        List<byte[]> keys = new ArrayList<>();
        String legacy = System.getenv("YZ_CRYPTO_KEY_LEGACY");
        if (legacy != null) {
            for (String item : legacy.split(",")) {
                String k = item.trim();
                if (k.isEmpty()) continue;
                byte[] bytes = toKey(k);
                if (!java.util.Arrays.equals(bytes, PRIMARY)) keys.add(bytes);
            }
        }
        byte[] dev = toKey(DEV_KEY);
        if (!java.util.Arrays.equals(dev, PRIMARY)
                && keys.stream().noneMatch(k -> java.util.Arrays.equals(k, dev))) {
            keys.add(dev);
        }
        return keys;
    }

    private static byte[] toKey(String key) {
        byte[] bytes = key.getBytes(StandardCharsets.UTF_8);
        byte[] fixed = new byte[32];
        System.arraycopy(bytes, 0, fixed, 0, Math.min(bytes.length, 32));
        return fixed;
    }

    public static String encrypt(String plain) {
        if (plain == null || plain.isEmpty()) return plain;
        try {
            byte[] iv = new byte[12];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(PRIMARY, "AES"), new GCMParameterSpec(128, iv));
            byte[] cipherText = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            byte[] payload = new byte[iv.length + cipherText.length];
            System.arraycopy(iv, 0, payload, 0, iv.length);
            System.arraycopy(cipherText, 0, payload, iv.length, cipherText.length);
            return Base64.getEncoder().encodeToString(payload);
        } catch (Exception e) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "敏感字段加密失败");
        }
    }

    /**
     * 解密：短于 40 位视为历史明文直接返回；否则先试主密钥，再试历史密钥。
     * 全部失败才抛异常（说明数据被其他密钥加密或已损坏）。
     */
    public static String decrypt(String cipherText) {
        if (cipherText == null || cipherText.isEmpty()) return cipherText;
        if (cipherText.length() < MIN_CIPHER_LENGTH) return cipherText;
        byte[] payload;
        try {
            payload = Base64.getDecoder().decode(cipherText);
        } catch (IllegalArgumentException e) {
            return cipherText; // 非 Base64 的历史明文
        }
        if (payload.length < 29) return cipherText;

        String plain = tryDecrypt(payload, PRIMARY);
        if (plain != null) return plain;
        for (byte[] key : LEGACY) {
            plain = tryDecrypt(payload, key);
            if (plain != null) return plain;
        }
        throw new BizException(ErrorCode.INTERNAL_ERROR, "敏感字段解密失败");
    }

    private static String tryDecrypt(byte[] payload, byte[] key) {
        try {
            byte[] iv = new byte[12];
            System.arraycopy(payload, 0, iv, 0, 12);
            byte[] data = new byte[payload.length - 12];
            System.arraycopy(payload, 12, data, 0, data.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(data), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 展示脱敏：身份证 4302**********1234；手机号 138****8000。
     * 解密后长度不足时原样返回，避免 substring 越界（历史脏数据或非标准号码）。
     */
    public static String mask(String value, boolean idCard) {
        if (value == null || value.isEmpty()) return value;
        String plain;
        try {
            plain = decrypt(value);
        } catch (Exception e) {
            return "—"; // 无法解密时不明文回显，避免把密文当号码展示
        }
        if (plain == null || plain.isEmpty()) return value;
        if (idCard) {
            if (plain.length() < 8) return plain;
            return plain.substring(0, 4) + "**********" + plain.substring(plain.length() - 4);
        }
        if (plain.length() < 7) return plain;
        return plain.substring(0, 3) + "****" + plain.substring(plain.length() - 4);
    }
}
