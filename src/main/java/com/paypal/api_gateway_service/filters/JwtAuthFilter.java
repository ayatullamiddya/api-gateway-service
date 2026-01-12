package com.paypal.api_gateway_service.filters;

import com.paypal.api_gateway_service.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
@Slf4j
@AllArgsConstructor
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {
    private final JwtUtil jwtUtil;
   private static final List<String> PUBLIC_PATHS = List.of(
           "/paypal/api/auth/v1/login",
           "/paypal/api/auth/v1/signup"
   );


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        String normailzePath = path.replaceAll("/+$","");
        if(PUBLIC_PATHS.contains(normailzePath)){
            return chain.filter(exchange)
                    .doOnSubscribe(s->log.info("Proceeding without check"))
                    .doOnSubscribe(v->log.info("successfully passed"))
                    .doOnError(e->log.error("error occured"));
        }
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        try{
            String token = authHeader.substring(7);
            Claims claims = jwtUtil.validateToken(token);
           String username = claims.getSubject();
           String role = (String)claims.get("role");
           String user_id = (String) claims.get("user_id");
            ServerWebExchange exchange1 = exchange.mutate()
                    .request(r -> r
                            .headers(headers -> {
                                headers.remove("X-User");
                                headers.remove("X-Role");
                                headers.add("X-User", username);
                                headers.add("X-Role", role);
                                headers.add("X-User-Id", user_id);
                            })
                    )
                    .build();
            return chain.filter(exchange1)
                    .doOnSubscribe(s->log.info("Proceeding without check"))
                    .doOnSubscribe(v->log.info("successfully passed"))
                    .doOnError(e->log.error("error occured"));
        }catch (ExpiredJwtException e){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            log.error("token is expired");
            return exchange.getResponse().setComplete();
        }
        catch (Exception e){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            log.error("token is invalid");
            return exchange.getResponse().setComplete();

        }
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
