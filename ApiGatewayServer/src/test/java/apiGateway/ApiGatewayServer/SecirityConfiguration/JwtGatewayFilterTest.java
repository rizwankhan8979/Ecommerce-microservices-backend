package apiGateway.ApiGatewayServer.SecirityConfiguration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JwtGatewayFilterTest {

    @InjectMocks
    private JwtGatewayFilter jwtGatewayFilter;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private GatewayFilterChain filterChain;

    @Test
    void testPublicEndpoint_AllowsWithoutToken() {
        when(filterChain.filter(any(ServerWebExchange.class))).thenReturn(Mono.empty());
        MockServerHttpRequest request = MockServerHttpRequest.get("/user/login").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        jwtGatewayFilter.filter(exchange, filterChain).block();

        verify(filterChain, times(1)).filter(any(ServerWebExchange.class));
        assertNull(exchange.getResponse().getStatusCode());
    }

    @Test
    void testMissingAuthorizationHeader_ReturnsUnauthorized() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/user/1").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        jwtGatewayFilter.filter(exchange, filterChain).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verify(filterChain, never()).filter(any(ServerWebExchange.class));
    }

    @Test
    void testInvalidToken_ReturnsUnauthorized() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/user/1")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid_token")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        when(jwtUtil.validateToken("invalid_token")).thenReturn(false);

        jwtGatewayFilter.filter(exchange, filterChain).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verify(filterChain, never()).filter(any(ServerWebExchange.class));
    }

    @Test
    void testValidTokenUserRole_AllowsUserEndpoint() {
        when(filterChain.filter(any(ServerWebExchange.class))).thenReturn(Mono.empty());
        MockServerHttpRequest request = MockServerHttpRequest.get("/order/place")
                .header(HttpHeaders.AUTHORIZATION, "Bearer valid_user_token")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        when(jwtUtil.validateToken("valid_user_token")).thenReturn(true);
        when(jwtUtil.getUserId("valid_user_token")).thenReturn("user@example.com");
        when(jwtUtil.getRole("valid_user_token")).thenReturn("ROLE_USER");

        jwtGatewayFilter.filter(exchange, filterChain).block();

        ArgumentCaptor<ServerWebExchange> captor = ArgumentCaptor.forClass(ServerWebExchange.class);
        verify(filterChain, times(1)).filter(captor.capture());

        ServerWebExchange mutatedExchange = captor.getValue();
        assertEquals("user@example.com", mutatedExchange.getRequest().getHeaders().getFirst("X-User-Id"));
        assertEquals("ROLE_USER", mutatedExchange.getRequest().getHeaders().getFirst("X-User-Role"));
    }

    @Test
    void testUserRoleAccessingAdminEndpoint_ReturnsForbidden() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/user/getall")
                .header(HttpHeaders.AUTHORIZATION, "Bearer valid_user_token")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        when(jwtUtil.validateToken("valid_user_token")).thenReturn(true);
        when(jwtUtil.getUserId("valid_user_token")).thenReturn("user@example.com");
        when(jwtUtil.getRole("valid_user_token")).thenReturn("ROLE_USER");

        jwtGatewayFilter.filter(exchange, filterChain).block();

        assertEquals(HttpStatus.FORBIDDEN, exchange.getResponse().getStatusCode());
        verify(filterChain, never()).filter(any(ServerWebExchange.class));
    }

    @Test
    void testAdminRoleAccessingAdminEndpoint_AllowsAndPassesHeaders() {
        when(filterChain.filter(any(ServerWebExchange.class))).thenReturn(Mono.empty());
        MockServerHttpRequest request = MockServerHttpRequest.get("/user/getall")
                .header(HttpHeaders.AUTHORIZATION, "Bearer valid_admin_token")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        when(jwtUtil.validateToken("valid_admin_token")).thenReturn(true);
        when(jwtUtil.getUserId("valid_admin_token")).thenReturn("admin@example.com");
        when(jwtUtil.getRole("valid_admin_token")).thenReturn("ROLE_ADMIN");

        jwtGatewayFilter.filter(exchange, filterChain).block();

        ArgumentCaptor<ServerWebExchange> captor = ArgumentCaptor.forClass(ServerWebExchange.class);
        verify(filterChain, times(1)).filter(captor.capture());

        ServerWebExchange mutatedExchange = captor.getValue();
        assertEquals("admin@example.com", mutatedExchange.getRequest().getHeaders().getFirst("X-User-Id"));
        assertEquals("ROLE_ADMIN", mutatedExchange.getRequest().getHeaders().getFirst("X-User-Role"));
    }
}
