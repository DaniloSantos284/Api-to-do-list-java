package com.danilo.api_gestao_de_projetos.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


// JwtUtil implementa toda a lógica por trás do uso do jwt (criar, validar e extrair informações)
@Component
public class JwtUtil {

    /*
        - secret key (chave secreta para "assinar" o token, sem a chave não da para gerar tokens)

        - Keys.secretKeyFor(SignatureAlgorithm.HS256) - Gera uma chave secreta com o algorithm HS256
        (sem isso qualquer um poderia falsificar ‘tokens’)
    */
    private final Key secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    //  JWT_EXPIRATION - Tempo que o 'token' é valido, senão seriam validos para sempre que comprometeria a segurança
    private static final long JWT_EXPIRATION = 86400000; // 24 Horas

    // Essa função extrai o nome do token (getSubject = dono do 'token')
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Retorna a data de expiração do token (quando ele não será mais válido)
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Essa função é genérica, pode trazer qualquer info do token (data, expiração, dono..)
    public <T> T extractClaim(String token, Function<Claims , T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /*
        - Local de decodificação do token
        - setSigningKey(secretKey) - Só quem tem a chave secreta pode abrir
        .getBody() - retorna os dados internos (os 'Claims')
    */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Verifica se o token está expirado, compara a data de expiração com a data atual, se expirou retorna (true)
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /*
        - Essa função cria um novo token para o usuario que acabou de logar
        - Claims - informações extras, mas está vazio (<>)
        userDetails.getUsername() - o nome do usuário vai ser o subject do token
    */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, userDetails.getUsername());
    }


    /*
        - Criação real do token:
            .setClaims(claims) - adiciona dados extras (exemplo: "role = admin")
            .setSubject(subject) - define o dono do token (usuário)
            .setIssuedAt(new Date(...)) - data de emissão (quando foi criado)
            .setExpiration(new Date(...) - data de expiração
            .signWith(secretKey...) - Assina o token para ninguém falsificar
            .compact() - Transforma tudo em uma String JWT (exemplo: exemplo: "eyJhbGciOiJIUzI1NiJ9...")
    */
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date (System.currentTimeMillis() + JWT_EXPIRATION))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }


    /*
        - Valida se o token é valido
            - Pega o usuário do token (extractUserName)
            - Valida se é o mesmo usuário que está a tentar acessar o sistema e se o token expirou
            - Se tudo der certo -> Usuário validado
    */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
