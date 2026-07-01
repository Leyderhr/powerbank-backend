package com.dudu.powerbank.protocol.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class MD5Generator {

    public static String generateSignature(String deviceId, String simMobile, String simUUID, String uuid) {
        // Aseguramos que los valores nulos se conviertan en cadenas vacías
        simMobile = simMobile == null ? "" : simMobile;
        simUUID = simUUID == null ? "" : simUUID;

        // Construimos la cadena en el formato exacto
        String raw = String.format("deviceId=%s|simMobile=%s|simUUID=%s|uuid=%s", deviceId, simMobile, simUUID, uuid);

        return md5(raw);
    }

    private static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error generando MD5", e);
        }
    }
}
