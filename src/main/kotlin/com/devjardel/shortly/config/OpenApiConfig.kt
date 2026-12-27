
package com.devjardel.shortly.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {

    @Bean
    fun shortlyOpenAPI(): OpenAPI {
        return OpenAPI()
            .info(
                Info()
                    .title("Shortly API")
                    .description(
                        "API REST para encurtamento de URLs, " +
                                "redirecionamentos e acompanhamento de acessos."
                    )
                    .version("1.0.0")
                    .contact(
                        Contact()
                            .name("Luiz Jardel")
                    )
            )
    }
}
