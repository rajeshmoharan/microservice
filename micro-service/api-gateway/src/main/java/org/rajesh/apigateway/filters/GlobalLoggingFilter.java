package org.rajesh.apigateway.filters;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class GlobalLoggingFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        //pre filter
        log.info("Global pre filter: {}", exchange.getRequest().getURI().getRawPath());

        //post filter
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            log.info("Global post filter: {}", exchange.getRequest().getURI().getRawPath());
        }));
    }

    @Override
    public int getOrder() {
        return 5;
    }
}
