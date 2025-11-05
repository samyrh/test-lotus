package lotus.ma.apigateway.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import lotus.ma.apigateway.dto.GatewayResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Slf4j
@Component
public class CustomResponseFilter extends AbstractGatewayFilterFactory<Object> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> chain.filter(exchange).then(Mono.defer(() -> {
            try {
                // ✅ Build a proper DTO object
                GatewayResponseDTO dto = new GatewayResponseDTO(
                        null,
                        "Response sended by API Gateway route test is working with custom response (GatewayResponseDTO) ✅",
                        Instant.now().toString()
                );

                // Serialize to JSON
                String json = objectMapper.writeValueAsString(dto);
                byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
                DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);

                // Prepare response headers
                exchange.getResponse().getHeaders().set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                exchange.getResponse().getHeaders().setContentLength(bytes.length);

                // Write DTO to response body
                return exchange.getResponse().writeWith(Mono.just(buffer));
            } catch (Exception e) {
                log.error("❌ Error in CustomResponseFilter", e);
                return Mono.error(e);
            }
        }));
    }
}
