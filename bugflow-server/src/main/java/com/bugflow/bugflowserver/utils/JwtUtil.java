package com.bugflow.bugflowserver.utils;//工具类，生成解析token

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private final String SECRET_KEY =
            "bugflow-secret-key-bugflow-secret-key";

    private final SecretKey key =
            Keys.hmacShaKeyFor(
                    SECRET_KEY.getBytes(StandardCharsets.UTF_8)
            );

    private final long EXPIRATION =
            1000 * 60 * 60 * 24;

    //生成Token
    public String generateToken(
            String username,
            String role
    ){

        return Jwts.builder()

                .setSubject(username)

                .claim("role",role)

                .setIssuedAt(new Date())

                .setExpiration(
                        new Date(
                                System.currentTimeMillis()
                                        + EXPIRATION
                        )
                )

                .signWith(
                        key,
                        SignatureAlgorithm.HS256
                )

                .compact();

    }

    //解析Token
    private Claims parseToken(String token){

        if(token.startsWith("Bearer ")){
            token = token.substring(7);
        }

        return Jwts.parserBuilder()

                .setSigningKey(key)

                .build()

                .parseClaimsJws(token)

                .getBody();

    }

    //获取用户名
    public String getUsername(String token){

        return parseToken(token)
                .getSubject();

    }

    //获取角色
    public String getRole(String token){

        return parseToken(token)
                .get("role",String.class);

    }

    //验证token
    public boolean validateToken(String token){

        try{

            parseToken(token);

            return true;

        }catch(Exception e){

            return false;

        }

    }

}