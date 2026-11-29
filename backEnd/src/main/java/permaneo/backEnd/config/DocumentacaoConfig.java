package permaneo.backEnd.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import org.springframework.context.annotation.*;

@Configuration
public class DocumentacaoConfig {
    @Bean
    public OpenAPI permaneoOpenApi() {
        return new OpenAPI().info(new Info().title("Permaneo").version("1.0"))
                .components(new Components().addSecuritySchemes("jwt",new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("jwt"));
    }
}
