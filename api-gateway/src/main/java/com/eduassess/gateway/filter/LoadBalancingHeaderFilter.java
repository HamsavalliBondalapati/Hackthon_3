package com.eduassess.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
public class LoadBalancingHeaderFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        exchange.getResponse().beforeCommit(() -> {
            URI routedUri = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR);
            exchange.getResponse().getHeaders().set("X-Gateway-Routed", "true");
            if (routedUri != null && routedUri.getHost() != null) {
                String target = routedUri.getHost() + (routedUri.getPort() > 0 ? ":" + routedUri.getPort() : "");
                exchange.getResponse().getHeaders().set("X-LoadBalancer-Target", target);
            }
            return Mono.empty();
        });
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        // Runs after ReactiveLoadBalancerClientFilter (10150) and before NettyWriteResponseFilter
        return 10151;
    }
}
