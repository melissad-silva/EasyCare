package br.edu.ifpr.pgua.eic.tads.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class SenhaUtils {

    private SenhaUtils() {
    }

    public static String hashSenha(String senha) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(senha.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo de hash de senha indisponivel.", e);
        }
    }

    public static boolean senhaValida(String senha) {
        return senha != null && senha.trim().length() >= 6;
    }
}
