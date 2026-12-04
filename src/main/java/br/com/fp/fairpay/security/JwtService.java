/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.fp.fairpay.security;

/**
 *
 * @author sesi3dib
 */
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

@Service
public class JwtService {

    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final long EXPIRACAO_SEGUNDOS = 86400L; // 24 horas

    @Value("${jwt.secret:FairPayChaveSecretaSuperSeguraParaAssinaturaJWT2026}")
    private String secret;

    public String gerarToken(String email) {
        long exp = Instant.now().getEpochSecond() + EXPIRACAO_SEGUNDOS;
        String emailLimpo = email.replace("\"", "");
        String payloadJson = "{\"sub\":\"" + emailLimpo + "\",\"exp\":" + exp + "}";

        String headerB64 = base64UrlEncode(HEADER_JSON.getBytes(StandardCharsets.UTF_8));
        String payloadB64 = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));
        String conteudo = headerB64 + "." + payloadB64;
        String assinaturaB64 = assinar(conteudo);

        return conteudo + "." + assinaturaB64;
    }

    public String validarEExtrairEmail(String token) {
        try {
            String[] partes = token.split("\\.");
            if (partes.length != 3) {
                return null;
            }

            String conteudo = partes[0] + "." + partes[1];
            String assinaturaEsperada = assinar(conteudo);

            if (!MessageDigest.isEqual(
                    assinaturaEsperada.getBytes(StandardCharsets.UTF_8),
                    partes[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }

            String payloadJson = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8);
            long exp = extrairExp(payloadJson);
            if (Instant.now().getEpochSecond() >= exp) {
                return null;
            }

            return extrairSub(payloadJson);
        } catch (Exception e) {
            return null;
        }
    }

    private String assinar(String dados) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] hash = mac.doFinal(dados.getBytes(StandardCharsets.UTF_8));
            return base64UrlEncode(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao assinar token JWT", e);
        }
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String extrairSub(String json) {
        String chave = "\"sub\":\"";
        int inicio = json.indexOf(chave);
        if (inicio < 0) {
            return null;
        }
        inicio += chave.length();
        int fim = json.indexOf("\"", inicio);
        return (fim > inicio) ? json.substring(inicio, fim) : null;
    }

    private long extrairExp(String json) {
        String chave = "\"exp\":";
        int inicio = json.indexOf(chave);
        if (inicio < 0) {
            return 0L;
        }
        inicio += chave.length();
        int fim = inicio;
        while (fim < json.length() && Character.isDigit(json.charAt(fim))) {
            fim++;
        }
        return Long.parseLong(json.substring(inicio, fim));
    }
}
