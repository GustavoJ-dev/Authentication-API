package com.gestaoescalas.auth.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Configura os componentes responsáveis pela geração e validação
 * de tokens JWT utilizando o algoritmo RSA.
 *
 * <p>Carrega as chaves criptográficas a partir dos arquivos PEM
 * definidos nas configurações da aplicação e disponibiliza os
 * componentes necessários para assinar e validar tokens.</p>
 *
 * @see JwtEncoder
 * @see JwtDecoder
 * @see RSAPrivateKey
 * @see RSAPublicKey
 */
@Configuration
public class JwtConfig {

    @Value("${app.jwt.private-key}")
    private String privateKeyPath;

    @Value("${app.jwt.public-key}")
    private String publicKeyPath;

    /**
     * Carrega a chave privada RSA a partir do arquivo PEM configurado.
     *
     * <p>Remove os cabeçalhos do arquivo, decodifica seu conteúdo
     * em Base64 e converte os bytes para o formato de chave privada
     * PKCS#8.</p>
     *
     * @return chave privada RSA utilizada para assinar os tokens JWT.
     * @throws Exception caso ocorra algum erro na leitura do arquivo
     * ou na conversão da chave.
     */
    @Bean
    public RSAPrivateKey rsaPrivateKey() throws Exception {

        String pem = Files.readString(Path.of(privateKeyPath));

        String content = pem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "");

        byte[] keyBytes = Base64.getMimeDecoder().decode(content);

        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);

        return (RSAPrivateKey) KeyFactory
                .getInstance("RSA")
                .generatePrivate(spec);
    }

    /**
     * Carrega a chave pública RSA a partir do arquivo PEM configurado.
     *
     * <p>Remove os cabeçalhos do arquivo, decodifica seu conteúdo
     * em Base64 e converte os bytes para o formato X.509.</p>
     *
     * @return chave pública RSA utilizada para validar as assinaturas JWT.
     * @throws Exception caso ocorra algum erro na leitura do arquivo
     * ou na conversão da chave.
     */
    @Bean
    public RSAPublicKey rsaPublicKey() throws Exception{

        String pem = Files.readString(Path.of(publicKeyPath));

        String content = pem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "");

        byte[] keyBytes = Base64.getMimeDecoder().decode(content);

        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);

        return (RSAPublicKey) KeyFactory
                .getInstance("RSA")
                .generatePublic(spec);
    }

    /**
     * Configura o componente responsável por gerar e assinar tokens JWT.
     *
     * <p>Associa a chave pública e a chave privada em uma estrutura RSA,
     * disponibilizando-a como fonte de chaves para o codificador Nimbus.</p>
     *
     * @param privateKey chave privada RSA utilizada na assinatura dos tokens.
     * @param publicKey chave pública RSA associada à chave privada.
     * @return codificador responsável por gerar tokens JWT assinados.
     */

    @Bean
    public JwtEncoder jwtEncoder(RSAPrivateKey privateKey, RSAPublicKey publicKey){

        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .build();

        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(rsaKey));

        return new NimbusJwtEncoder(jwkSource);
    }

    /**
     * Configura o componente responsável por decodificar e validar
     * tokens JWT utilizando a chave pública RSA e as propriedades
     * de validação configuradas na aplicação.
     *
     * <p>Além de verificar a assinatura do token, aplica os validadores
     * padrão do Spring Security e valida se o emissor (issuer) corresponde
     * ao configurado em {@link JwtProperties}.</p>
     *
     * @param publicKey chave pública RSA utilizada para verificar
     *                   a assinatura dos tokens.
     * @param jwtProperties propriedades utilizadas na validação dos tokens,
     *                      incluindo o emissor esperado.
     * @return decodificador responsável por verificar a assinatura
     *         e validar os tokens JWT recebidos.
     */
    @Bean
    public JwtDecoder jwtDecoder(RSAPublicKey publicKey, JwtProperties jwtProperties){

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(publicKey).build();

        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(
                jwtProperties.issuer()
        );

        decoder.setJwtValidator(issuerValidator);

        return decoder;
    }
}
