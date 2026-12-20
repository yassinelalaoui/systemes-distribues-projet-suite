package ma.glsid.credit.credit;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.Authentication;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
@Configuration
public class SecurityConfig {
 @Value("${credit.bot-secret}") String secret;
 @Bean @Order(1) SecurityFilterChain machine(HttpSecurity http) throws Exception {
   return http.securityMatcher("/mcp").csrf(c->c.disable()).authorizeHttpRequests(a->a.anyRequest().permitAll())
     .addFilterBefore(new OncePerRequestFilter() {
       protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain) throws ServletException,IOException {
         String supplied=Objects.toString(req.getHeader("X-Bot-Secret"),"");
         if (!MessageDigest.isEqual(secret.getBytes(StandardCharsets.UTF_8),supplied.getBytes(StandardCharsets.UTF_8))) { res.sendError(401); return; }
         chain.doFilter(req,res);
       }
     },org.springframework.security.web.authentication.AnonymousAuthenticationFilter.class).build();
 }
 @Bean @Order(2) SecurityFilterChain api(HttpSecurity http) throws Exception {
   var converter=new JwtAuthenticationConverter();
   converter.setJwtGrantedAuthoritiesConverter(jwt->{
     List<org.springframework.security.core.GrantedAuthority> roles=new ArrayList<>();
     Map<String,Object> access=jwt.getClaim("realm_access");
     if(access!=null && access.get("roles") instanceof List<?> list)
       for(Object role:list) roles.add(new SimpleGrantedAuthority("ROLE_"+role));
     return roles;
   });
   return http.csrf(c->c.disable()).authorizeHttpRequests(a->a
     .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
     .requestMatchers("/actuator/health").permitAll()
     .requestMatchers("/api/advisor/**").hasRole("advisor")
     .requestMatchers("/api/telegram/**").hasRole("client")
     .requestMatchers(HttpMethod.POST,"/api/requests").hasRole("client")
     .requestMatchers("/api/**").hasAnyRole("client","advisor")
     .anyRequest().denyAll()).oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(converter))).build();
 }
}
