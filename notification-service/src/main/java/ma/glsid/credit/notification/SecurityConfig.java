package ma.glsid.credit.notification;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.*;
@Configuration
public class SecurityConfig {
 @Bean SecurityFilterChain api(HttpSecurity http) throws Exception {
   var converter=new JwtAuthenticationConverter();
   converter.setJwtGrantedAuthoritiesConverter(jwt->{
     List<org.springframework.security.core.GrantedAuthority> roles=new ArrayList<>();
     Map<String,Object> access=jwt.getClaim("realm_access");
     if(access!=null && access.get("roles") instanceof List<?> list)
       for(Object role:list) roles.add(new SimpleGrantedAuthority("ROLE_"+role));
     return roles;
   });
   return http.csrf(c->c.disable()).authorizeHttpRequests(a->a.anyRequest().hasRole("client"))
     .oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(converter))).build();
 }
}
