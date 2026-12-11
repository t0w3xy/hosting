package com.example.pr3p7.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "️ Каталог рецептов API",
                version = "1.0.0",
                description = "REST API для управления каталогом рецептов. " +
                        "Позволяет управлять пользователями, рецептами, категориями, " +
                        "ингредиентами, корзиной, избранным и видео-инструкциями.",
                contact = @Contact(
                        name = "Кусков Иван Сергеевич",
                        email = "ivkuskov1155@gmail.com"
                )

        ),
        servers = {
                @Server(url = "/", description = "Текущий сервер (HTTPS на хостинге / localhost при разработке)")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER,
        description = "Введите JWT токен в формате: Bearer {token}"
)
public class OpenApiConfig {
}