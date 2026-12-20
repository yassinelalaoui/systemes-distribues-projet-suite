package ma.glsid.ebank.gateway;
import org.springframework.context.annotation.*;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;
import java.util.*;
@Configuration
public class GatewaySecurity {
    @Bean SecurityWebFilterChain security(ServerHttpSecurity http) {
        var converter=new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt->{
            List<GrantedAuthority> roles=new ArrayList<>();
            Map<String,Object> access=jwt.getClaim("realm_access");
            if(access!=null && access.get("roles") instanceof List<?> list)
                for(Object role:list) roles.add(new SimpleGrantedAuthority("ROLE_"+role));
            return roles;
        });
        return http.csrf(c->c.disable()).authorizeExchange(a->a
            .pathMatchers(org.springframework.http.HttpMethod.OPTIONS,"/**").permitAll()
            .pathMatchers("/actuator/health").permitAll()
            .pathMatchers("/customer-service/**","/ebank-service/**","/ebankbot/**").hasRole("advisor")
            .anyExchange().authenticated()).oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(new ReactiveJwtAuthenticationConverterAdapter(converter)))).build();
    }
}
