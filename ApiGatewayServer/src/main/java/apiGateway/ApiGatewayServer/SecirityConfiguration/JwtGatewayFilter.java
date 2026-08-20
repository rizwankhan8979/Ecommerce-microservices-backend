package apiGateway.ApiGatewayServer.SecirityConfiguration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtUtil jwtUtil;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public static final List<String> openApiEndpoints = List.of(
            "/user/send-otp",
            "/user/forgot-password/**",
            "/user/registernormaluser",
            "/user/registeradminuser",
            "/user/login",
            "/product/getall",
            "/product/get/**",
            "/user/get/**",
            "/user/email",
            "/actuator/**",
            "/api/payment/**"
    );


    public static final List<String> adminApiEndpoints = List.of(
            "/user/getall",
            "/product/add",
            "/product/update/**",
            "/product/delete/**",
            "/order/getall"
    );


    public static final List<String> userApiEndpoints = List.of(
            "/order/place",
            "/order/user/**",
            "/order/**",
            "/orderitem/add",
            "/orderitem/**",
            "/api/payment/**",
            "/user/update/**"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        HttpMethod method = exchange.getRequest().getMethod();

        if (method == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        if (isPublicEndpoint(path, method)) {
            return chain.filter(exchange);
        }

        // Step 2: Check Authorization Header
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        String token = authHeader.substring(7);

        if (!jwtUtil.validateToken(token)) {
            return unauthorized(exchange);
        }

        String userEmail = jwtUtil.getUserId(token);
        Long numericUserId = jwtUtil.getNumericUserId(token);
        String role = jwtUtil.getRole(token);

        // Step 3: Role-Based Authorization Check (ADMIN APIs Check)
        if (isAdminEndpoint(path, method) && !hasRole(role, "ROLE_ADMIN")) {
            return forbidden(exchange);
        }

        // Step 4: Role-Based Authorization Check (USER / AUTHENTICATED APIs Check)
        if (isUserEndpoint(path, method) && !(hasRole(role, "ROLE_USER") || hasRole(role, "ROLE_ADMIN"))) {
            return forbidden(exchange);
        }

        // Step 5: Mutate Request and pass Headers to downstream microservices
        String headerUserId = (numericUserId != null) ? String.valueOf(numericUserId) : (userEmail != null ? userEmail : "");

        ServerHttpRequest modifiedRequest = exchange.getRequest()
                .mutate()
                .header("X-User-Id", headerUserId)
                .header("X-User-Email", userEmail != null ? userEmail : "")
                .header("X-User-Role", role != null ? role : "")
                .build();

        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    private boolean isPublicEndpoint(String path, HttpMethod method) {
        if (method == HttpMethod.GET && (path.equals("/product/getall") || pathMatcher.match("/product/*", path))) {
            return true;
        }
        return openApiEndpoints.stream().anyMatch(pattern -> pathMatcher.match(pattern, path) || path.equalsIgnoreCase(pattern));
    }

    private boolean isAdminEndpoint(String path, HttpMethod method) {
        if ((method == HttpMethod.PUT || method == HttpMethod.DELETE) && pathMatcher.match("/product/*", path)) {
            return true;
        }
        return adminApiEndpoints.stream().anyMatch(pattern -> pathMatcher.match(pattern, path) || path.equalsIgnoreCase(pattern));
    }

    private boolean isUserEndpoint(String path, HttpMethod method) {
        return userApiEndpoints.stream().anyMatch(pattern -> pathMatcher.match(pattern, path) || path.equalsIgnoreCase(pattern));
    }

    private boolean hasRole(String userRoles, String requiredRole) {
        if (userRoles == null) return false;
        return userRoles.contains(requiredRole);
    }

    public Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    public Mono<Void> forbidden(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
