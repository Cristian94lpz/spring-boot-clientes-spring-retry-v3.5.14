package com.example.clientes.resttemplate;

import com.example.clientes.excepciones.RestTemplateExceptionHandler;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.config.TlsConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http2.HttpVersionPolicy;
import org.apache.hc.core5.util.Timeout;
import org.eclipse.jetty.client.transport.HttpClientTransportOverHTTP;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.client.JettyClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeUnit;


@Configuration
public class ClienteRestTemplate {

    /*
        RestTemplate predeterminado se basa en SimpleClientHttpRequestFactory()
        Podemos cambiar el HttpRequestFactory por:
        HttpComponentsClientHttpRequestFactory
        JdkClientHttpRequestFactory (java.net.http.HttpClient)
        JettyClientHttpRequestFactory

        Podemos personalizarlo configurando un HttClient y colocandolo como argumento de un HttpRequestFactory.
     */
    @Bean
    public RestTemplate restTemplate() {
        //return new RestTemplate();
        return new RestTemplate(new SimpleClientHttpRequestFactory());
    }

    @Bean
    public RestTemplatePersonalizado restTemplatePersonalizado(){
        return new RestTemplatePersonalizado();
    }

    /*
        Con este bean reemplazo la autoconfiguracion de RestTemplateBuilder
        por una personalizada
     */
    @Bean
    @DependsOn("restTemplatePersonalizado")
    public RestTemplateBuilder restTemplateBuilder(){
        return new RestTemplateBuilder(restTemplatePersonalizado())
                .additionalInterceptors(new RestTemplateHeaderInterceptor())
                .errorHandler(new RestTemplateExceptionHandler());
    }

    /*
        Importante al usar apache el paquete org.apache.http es el utilizado para HttpClient 4.x y anteriores
        mientras que org.apache.hc es el utilizado para HttpClient 5.x
     */
    @Bean
    @Primary
    public RestTemplate restTemplateApache() {

        /*
            Podemos cambiar la version del protocolo HTTP configurando un TlsConfig con
            setVersionPolicy(), los valores posibles son:
            NEGOTIATE (negocia con el navegador que protocolo HTTP utilizar)
            FORCE_HTTP_1
            FORCE_HTTP_2
         */
        ConnectionConfig connConfig = ConnectionConfig.custom()
                .setConnectTimeout(Timeout.ofMilliseconds(4000l))//Determina el tiempo de espera hasta que se establezca completamente una nueva conexión.
                .setSocketTimeout(Timeout.ofMilliseconds(4000l))//Determina el valor de tiempo de espera predeterminado del socket para las operaciones de E/S en las conexiones creadas por esta configuración.
                .build();
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(Timeout.ofMilliseconds(4000l))//Devuelve el tiempo de espera de la solicitud de arrendamiento de conexión que se utiliza al solicitar una conexión al administrador de conexiones.
                .setResponseTimeout(5000, TimeUnit.MILLISECONDS)//Tiempo max para esperar los datos
                .build();
        PoolingHttpClientConnectionManager connManager = PoolingHttpClientConnectionManagerBuilder.create()
                .setMaxConnTotal(100)           // Total de conexiones en el pool
                .setMaxConnPerRoute(20)// Maximo numero de conexiones por host de destino
                .setTlsConfigResolver(host -> TlsConfig.custom()
                        .setVersionPolicy(HttpVersionPolicy.NEGOTIATE)
                        .build())
                .setDefaultConnectionConfig(connConfig)
                .build();

        CloseableHttpClient httpClient = HttpClientBuilder.create()
                .setConnectionManager(connManager)
                .setDefaultRequestConfig(requestConfig)
                .build();

        return new RestTemplate(new HttpComponentsClientHttpRequestFactory(httpClient));
    }

    @Bean
    public RestTemplate restTemplateJDK() {
        /*
            Puedo cambiar el protocolo con HttpClient
            HttpClient.Version.HTTP_1_1
            HttpClient.Version.HTTP_2
         */
        java.net.http.HttpClient httpClient = java.net.http.HttpClient.newBuilder()
                .version(java.net.http.HttpClient.Version.HTTP_1_1)
                .build();

        return new RestTemplate(new JdkClientHttpRequestFactory(httpClient));
    }

    @Bean
    public RestTemplate restTemplateJetty() throws Exception {
        /*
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
        httpClient.start();
        return new RestTemplate(new JettyClientHttpRequestFactory(httpClient));
    }


}
