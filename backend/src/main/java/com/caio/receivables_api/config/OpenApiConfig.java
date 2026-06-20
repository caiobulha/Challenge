package com.caio.receivables_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI receivablesOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Receivables Pricing API")
                        .description("""
                                API de precificação de recebíveis com suporte a DUPLICATA e CHEQUE.

                                ## Fórmula de precificação
                                `VP = VF / (1 + Taxa Base + Spread)^(prazo_em_meses)` onde `prazo_em_meses = prazo_em_dias / 30`

                                ## Spreads por tipo
                                - **DUPLICATA**: 1,5%
                                - **CHEQUE**: 2,5%

                                ## Fluxo básico
                                1. `POST /receivables` — cadastrar o recebível
                                2. `POST /receivables/{id}/price` — precificar
                                3. `GET /statements` — consultar o extrato
                                """)
                        .version("1.0.0"));
    }
}
