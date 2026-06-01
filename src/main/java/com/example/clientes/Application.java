package com.example.clientes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.retry.annotation.EnableRetry;

/*
	Podemos usar una configuracion global para todos los clientes feign
	creando una clase @Configuration o una clase sin @Configuration
	registrada en @EnableFeignClients
 */
/*
	@EnableRetry habilita el mecanismo de reintentos para solicitudes de clientes HTTP
	Permite rejecutar automaticamente metodos que fallen temporalmente, escaneando y
	procesando los metodos marcados con @Retryable y @Recover
 */
@SpringBootApplication
@EnableFeignClients
@EnableRetry
//@EnableFeignClients(defaultConfiguration = GlobalFeignConfig.class)
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}
