package com.example.clientes.webclient;


import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.apache.hc.client5.http.config.TlsConfig;
import org.apache.hc.client5.http.impl.nio.PoolingAsyncClientConnectionManager;
import org.apache.hc.client5.http.impl.nio.PoolingAsyncClientConnectionManagerBuilder;
import org.apache.hc.core5.http2.HttpVersionPolicy;
import org.apache.hc.core5.util.Timeout;
import org.eclipse.jetty.client.transport.HttpClientTransportOverHTTP;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.HttpComponentsClientHttpConnector;
import org.springframework.http.client.reactive.JdkClientHttpConnector;
import org.springframework.http.client.reactive.JettyClientHttpConnector;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.HttpProtocol;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;


@Configuration
public class ClienteWebClient {

    /*
        Como cliente HTTP WebClient puede utilizar:
        ReactorNetty(predeterminado) soporta HTTP/1.1, HTTP/2(H2C y H2) y HTTP/3
        Jetty Reactive HttpClient soporta HTTP/1.1 , HTTP/2, HTTP/3 y FastCGI
        Apache HttpComponents(HC5) soporta HTTP/1.1(V5 soporta HTTP/2)
        JDK HttpClient soporta HTTP/1.1, HTTP/2 (predeterminado para RestClient)
        OkHttp soporta HTTP/1.1 y HTTP/2
     */
    @Bean
    @Primary
    public WebClient webClientNetty(){
        //WebClient client = WebClient.create();
        //WebClient client = WebClient.create("http://localhost:8080");
        /*
            Puedo cambiar el protocolo con HttpClient
            HttpProtocol.HTTP11
            HttpProtocol.HTTP3
            HttpProtocol.H2
            HttpProtocol.H2C
         */
        HttpClient httpClient = HttpClient.create().protocol(HttpProtocol.HTTP11)
                //tiempo de espera de respuesta
                .responseTimeout(Duration.ofSeconds(10))
                //tiempo de espera de conexion
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS,10000)
                //tiempos de espera de lectura y escritura
                .doOnConnected(con -> con
                        .addHandlerLast(new ReadTimeoutHandler(10))//Lanza ReadTimeoutException si pasa de los 10s
                        .addHandlerLast(new WriteTimeoutHandler(10)));//Lanza WriteTimeoutException si pasa de los 10s
        /*
            Configurar tiempo de espera para una solicitud especifica
            .uri("https://example.org/path")
		.httpRequest(httpRequest -> {
			HttpClientRequest reactorRequest = httpRequest.getNativeRequest();
			reactorRequest.responseTimeout(Duration.ofSeconds(2));
		})
         */

        WebClient client = WebClient.builder()
                //Con filter() puede interceptar y modificar la solicitud
                .filter(((request, next) -> {
                    //Con ClientRequest puedo modificar una solicitud
                    ClientRequest filtrado = ClientRequest.from(request).build();//dejos pasar la solicitud sin hacer modificacion
                    return next.exchange(filtrado);//paso el control al siguiente filtro si hay
                }))
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                //.baseUrl("http://localhost:8080")
                //.defaultCookie("cookie","value")
                //.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
        return client;
    }

    @Bean
    public WebClient webClientJDK(){
        /*
            Puedo cambiar el protocolo con HttpClient
            HttpClient.Version.HTTP_1_1
            HttpClient.Version.HTTP_2
         */
        java.net.http.HttpClient httpClient = java.net.http.HttpClient.newBuilder()
                .version(java.net.http.HttpClient.Version.HTTP_1_1)
                //tiempo de conexion
                .connectTimeout(Duration.ofSeconds(2))
                .build();

        /*
            Usar new JdkClientHttpConnector(httpClient) para cliente asincrono
         */

        WebClient client = WebClient.builder()
                .clientConnector(new JdkClientHttpConnector(httpClient))
                .baseUrl("http://localhost:8080")
                .defaultCookie("cookie","value")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
        return client;
    }

    @Bean
    public WebClient webClientApache(){
        /*
            new HttpComponentsClientHttpConnector() crea un cliente sincrono.
            Puede utilizar la implementacion asincrona de apache
            definiendo un CloseableHttpAsyncClient como argumento de
             HttpComponentsClientHttpConnector.
             La version de protocolo http por defecto es 1.1. A menos que
             defina lo contrario con CloseableHttpAsyncClient
            createDefault() inicializa un cliente HTTP asincrono preconfigurado que utiliza E/S
            no bloqueante (NIO) para manejar multiples solicitudes concurrentes sin ocupar un hilo
            para cada una.
            CloseableHttpClient es una implementacion sincrona
         */

        /*
            Podemos cambiar la version del protocolo HTTP configurando un TlsConfig con
            setVersionPolicy(), los valores posibles son:
            NEGOTIATE (negocia con el navegador que protocolo HTTP utilizar)
            FORCE_HTTP_1
            FORCE_HTTP_2
         */


        PoolingAsyncClientConnectionManager connectionManager = PoolingAsyncClientConnectionManagerBuilder.create()
                .setTlsConfigResolver(host -> TlsConfig.custom()
                        .setVersionPolicy(HttpVersionPolicy.NEGOTIATE) // Esto reemplaza setVersionPolicy(NEGOTIATE)
                        .setHandshakeTimeout(Timeout.ofSeconds(30))
                        .build())
                .build();

        org.apache.hc.client5.http.impl.async.CloseableHttpAsyncClient asyncClient = org.apache.hc.client5.http.impl.async.HttpAsyncClients.custom()
                .setConnectionManager(connectionManager)
                .build();

        WebClient client = WebClient.builder()
                .clientConnector(new HttpComponentsClientHttpConnector(asyncClient))
                .baseUrl("http://localhost:8080")
                .defaultCookie("cookie","value")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
        return client;
    }

    @Bean
    public WebClient webClientJetty() throws Exception {

        /*
            Para usar Jetty con WebClient solo se necesita la dependencia jetty-reactive-httpclient
            El cliente HTTP de Jetty admite diferentes formatos HTTP: HTTP/1.1, HTTP/2, HTTP/3 y FastCGI.
            Cada formato tiene un diferente HttpClientTransport Implementación, que a su vez utiliza un transporte
            de bajo nivel para comunicarse con el servidor.
            Las implementaciones son:
            HttpClientTransportOverHTTP para HTTP/1.1 (tanto de texto claro como de TLS encriptado)
            HttpClientTransportOverHTTP2 para HTTP/2 (tanto de texto claro como de TLS encriptado)
            HttpClientTransportOverHTTP3 para HTTP/3 (solo cifrado a través de QUIC)
            HttpClientTransportOverFCGI para FastCGI (tanto de texto claro como de TLS encriptado)

            HttpClientTambién apoya HttpClientTransportDynamic, un transporte dinámico que puede hablar diferentes
            formatos HTTP y puede seleccionar el protocolo correcto negociándolo con el servidor o mediante indicación
            explícita de aplicaciones.

            Además, cada formato HTTP se puede enviar a través de diferentes transportes de bajo nivel como TCP, Unix-Domain, QUIC o memoria.
         */

        org.eclipse.jetty.client.HttpClient httpClient = new org.eclipse.jetty.client.HttpClient(new HttpClientTransportOverHTTP());
        httpClient.start();//inicia el ciclo de vida (necesario)
        WebClient client = WebClient.builder()
                .clientConnector(new JettyClientHttpConnector(httpClient))
                .baseUrl("http://localhost:8080")
                .defaultCookie("cookie","value")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
        return client;
    }
}
