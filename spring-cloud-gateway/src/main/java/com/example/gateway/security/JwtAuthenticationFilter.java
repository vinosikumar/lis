package com.example.gateway.security;

import java.security.Key;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Date;
import java.util.List;

import com.example.gateway.exception.JwtValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import com.nimbusds.jose.JWEObject;
import com.nimbusds.jose.crypto.DirectDecrypter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * JWT authentication filter for securing API requests.
 */
@Slf4j
@Component
public class JwtAuthenticationFilter implements WebFilter {

    @Value("${jwt.public.key}")
    private String publicKeyString;

	@Value("${jwt.secret.key}")
	private String secretKey;

    @Value("${jwt.encryption-key}")
    private String encryptionKey;

    private PublicKey publicKey;
	private Key secretSigningKey;

	/**
	 * Initializes the public and secret signing keys.
	 */
    @PostConstruct
    public void init() {
        try {
            byte[] publicKeyBytes = Decoders.BASE64.decode(publicKeyString);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            this.publicKey = keyFactory.generatePublic(keySpec);

			byte[] secretKeyBytes = Decoders.BASE64.decode(secretKey);
			this.secretSigningKey = Keys.hmacShaKeyFor(secretKeyBytes);
        } catch (Exception e) {
			throw new JwtValidationException("Failed to initialize keys", e);
        }
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        HttpMethod method = request.getMethod();

        // Allow OPTIONS requests to pass through without token check
        if (method == HttpMethod.OPTIONS || isPublicEndpoint(path, method)) {
            return chain.filter(exchange);
        }

		String accessToken = extractToken(exchange, "Authorization");
		String apiToken = extractToken(exchange, "X-API-TOKEN");

        if (accessToken == null || apiToken == null) {
			log.warn("Missing required tokens");
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
        }

        try {
			Claims accessTokenClaims = validateAccessToken(accessToken);
			if (isTokenExpired(accessTokenClaims)) {
				log.warn("Access token has expired");
				exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
				return exchange.getResponse().setComplete();
			}

			Claims apiTokenClaims = validateApiToken(apiToken);
			if (isTokenExpired(apiTokenClaims)) {
				log.warn("API token has expired");
				exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
				return exchange.getResponse().setComplete();
			}

			List<String> roles = extractRoles(apiTokenClaims);

			UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
					accessTokenClaims.getSubject(), null, roles.stream().map(SimpleGrantedAuthority::new).toList() // SonarLint
																													// fix
			);

			return chain.filter(exchange).contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth));

		} catch (JwtValidationException e) {
			log.error("Token validation failed: {}", e.getMessage());
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}
	}

	private Claims validateAccessToken(String token) {
		try {
			return Jwts.parserBuilder().setSigningKey(publicKey).build().parseClaimsJws(token.replace("Bearer ", ""))
					.getBody();
		} catch (Exception e) {
			throw new JwtValidationException("Invalid access token", e);
		}
	}

	private Claims validateApiToken(String token) {
		try {
			JWEObject jweObject = JWEObject.parse(token);
			jweObject.decrypt(new DirectDecrypter(encryptionKey.getBytes()));
			String decryptedToken = jweObject.getPayload().toString();

			return Jwts.parserBuilder().setSigningKey(secretSigningKey).build().parseClaimsJws(decryptedToken)
					.getBody();
		} catch (Exception e) {
			throw new JwtValidationException("Invalid API token", e);
		}
	}

	private boolean isTokenExpired(Claims claims) {
		Date expiration = claims.getExpiration();
		return expiration != null && expiration.before(new Date());
	}

	private List<String> extractRoles(Claims claims) {
		return claims.get("roles", List.class);
	}

	private String extractToken(ServerWebExchange exchange, String headerName) {
		return exchange.getRequest().getHeaders().getFirst(headerName);
	}

	private boolean isPublicEndpoint(String path, HttpMethod method) {
		return path.equals("/api/gateway/userProfile/login")
				|| path.equals("/api/gateway/userProfile/refreshToken")
				|| path.equals("/api/gateway/system/version")
				|| path.startsWith("/actuator/")
				|| path.startsWith("/v3/api-docs/")
				|| path.equals("/v3/api-docs")
				|| path.startsWith("/swagger-ui/")
				|| path.equals("/swagger-ui.html")
	            || path.startsWith("/webjars/")
	            || path.equals("/acknowledge/v3/api-docs") || path.equals("/testbase/v3/api-docs")
	            || path.equals("/facility/v3/api-docs")|| path.equals("/order/v3/api-docs") || path.equals("/patient/v3/api-docs")
	            || path.equals("/registration/v3/api-docs")|| path.equals("/userprofile/v3/api-docs") || path.equals("/result/v3/api-docs") || path.startsWith("/api/gateway/swagger/")
	            ;
    }
}