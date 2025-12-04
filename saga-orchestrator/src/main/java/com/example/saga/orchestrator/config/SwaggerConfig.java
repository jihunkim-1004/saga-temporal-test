package com.example.saga.orchestrator.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger (OpenAPI) 설정
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("🎯 Saga Orchestrator API")
                        .description("""
                                Temporal.io 기반 Saga 패턴 예제 API
                                
                                ## 기능
                                - 주문 처리 (Order → Payment → Inventory)
                                - 실패 시 자동 보상 트랜잭션 (롤백)
                                
                                ## 테스트 시나리오
                                1. **정상 주문**: 모든 단계 성공
                                2. **결제 실패**: 주문 생성 후 결제 실패 → 주문 취소
                                3. **재고 부족**: 주문+결제 후 재고 부족 → 환불 + 주문 취소
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Saga Test")
                                .email("test@example.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Server")
                ));
    }
}

