package com.stockflow.security;
import com.stockflow.domain.Role;import io.jsonwebtoken.Jwts;import io.jsonwebtoken.io.Decoders;import io.jsonwebtoken.security.Keys;import org.mindrot.jbcrypt.BCrypt;import java.time.Instant;import java.util.Date;import java.util.UUID;
public final class Security {
 public record Principal(UUID userId,Role role){}
 private final javax.crypto.SecretKey key;private final long minutes;
 public Security(String secret,long minutes){key=Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));this.minutes=minutes;}
 public String issue(UUID id,Role role){Instant n=Instant.now();return Jwts.builder().subject(id.toString()).claim("role",role.name()).issuedAt(Date.from(n)).expiration(Date.from(n.plusSeconds(minutes*60))).signWith(key).compact();}
 public Principal verify(String token){var c=Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();return new Principal(UUID.fromString(c.getSubject()),Role.valueOf(c.get("role",String.class)));}
 public static String hash(String p){return BCrypt.hashpw(p,BCrypt.gensalt(12));}public static boolean matches(String p,String h){return BCrypt.checkpw(p,h);}
}
