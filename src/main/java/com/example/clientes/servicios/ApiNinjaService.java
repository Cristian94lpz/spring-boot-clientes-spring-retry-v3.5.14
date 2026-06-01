package com.example.clientes.servicios;

import com.example.clientes.feign.FeignClientPostalCode;
import com.example.clientes.pojo.PostalCode;
import com.example.clientes.retry.DefaultRetryListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.CircuitBreaker;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;


import java.util.List;

@Slf4j
@Service
public class ApiNinjaService {

    private RestTemplate restTemplate;
    private WebClient webClient;
    private FeignClientPostalCode feignClientPostalCode;
    private String url;

    public ApiNinjaService(RestTemplate restTemplate,
                           WebClient webClient,
                           FeignClientPostalCode feignClientPostalCode,
                           @Value("${feign.postalCode.url}") String url
    ){
        this.restTemplate = restTemplate;
        this.webClient = webClient;
        this.feignClientPostalCode = feignClientPostalCode;
        this.url = url;
    }


    //https://api.api-ninjas.com/v1/postalcode?postal_code=J0X2G0
    //X-Api-Key:zpsyaNJj4eZJa0IOlimGKQ==
    public List<PostalCode> getPostalCodeJOX2G0RestTemplateClient(){
        /*
            Con getForEntity() no podemos agregar encabezados o configurar demas aspectos de la solicitud
            ResponseEntity<PostalCode> response = this.restTemplate.getForEntity("https://api.api-ninjas.com/v1/postalcode?postal_code=J0X2G0", PostalCode.class);
            return response.getBody();

         */
        ParameterizedTypeReference<List<PostalCode>> typeRef = new ParameterizedTypeReference<List<PostalCode>>() {};
        HttpHeaders headers = new HttpHeaders();
        //headers.add("x-api-key","zpsyaNJj4eZJa0IOlimGKQ==m2FKzSnqcZqIJhoP");
        // x-api-key incorrecto para probar @Retryable y @Recover
        headers.add("x-api-key","qwe");
        /*
            HttpEntity<T> T es el tipo del cuerpo de la solicitud
            Si el cuerpo es null , el tipo se debe poner como Void
            Si no vamos a usar HttpEntity, colocar en exchange HttpEntity.EMPTY es igual a new HttpEntity<?>
         */
        HttpEntity<Void> entity = new HttpEntity<>(null,headers);//El primer argumento es el body el segundo par encabezados
        ResponseEntity<List<PostalCode>> response = this.restTemplate.exchange(url+"/v1/postalcode?postal_code=J0X2G0",
                                    HttpMethod.GET,
                                    entity,
                                    typeRef);
        return response.getBody();
    }

    //https://api.api-ninjas.com/v1/postalcode?postal_code=J0X2G0
    //X-Api-Key:zpsyaNJj4eZJa0IOlimGKQ==m2FKzSnqcZqIJhoP
    public List<PostalCode> getPostalCodeJOX2G0WebClient(){
        //ParameterizedTypeReference<List<PostalCode>> typeRef = new ParameterizedTypeReference<List<PostalCode>>() {};
        return this.webClient.get().uri(url+"/v1/postalcode?postal_code=J0X2G0")
                .accept(MediaType.APPLICATION_JSON)
                .header("x-api-key","zpsyaNJj4eZJa0IOlimGKQ==m2FKzSnqcZqIJhoP")
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,response -> {
                    return Mono.error(new RuntimeException("Client error"));
                })
                .onStatus(HttpStatusCode::is5xxServerError,response -> {
                    return Mono.error(new RuntimeException("Server error"));
                })
                .toEntityList(PostalCode.class).retry(3).block().getBody();
        /*
            block() suscribe y acto seguido bloquea indefinidamente hasta que recibe la senal de llegada de datos
         */

    }

    //https://api.api-ninjas.com/v1/postalcode?postal_code=J0X2G0
    //X-Api-Key:zpsyaNJj4eZJa0IOlimGKQ==m2FKzSnqcZqIJhoP
    public List<PostalCode> getPostalCodeJOX2G0WebClientExchange(){
        //ParameterizedTypeReference<List<PostalCode>> typeRef = new ParameterizedTypeReference<List<PostalCode>>() {};
        return this.webClient.get().uri(url+"/v1/postalcode?postal_code=J0X2G0")
                .accept(MediaType.APPLICATION_JSON)
                .header("x-api-key","zpsyaNJj4eZJa0IOlimGKQ==m2FKzSnqcZqIJhoP")
                .exchangeToMono(response -> {
                    if(response.statusCode().equals(HttpStatus.OK)){
                        return response.toEntityList(PostalCode.class);//Hay que decodificar la respuesta dentro de exchangeToMono()
                    }else if(response.statusCode().is4xxClientError()){
                        throw new RuntimeException("Client error");
                    }else {
                        throw  new RuntimeException("Server error");
                    }
                }).block().getBody();


    }


    //http://localhost:8080/postal-code/feign/J0X2G0
    public List<PostalCode> getPostalCodeJ0X2G0FeignClient(){
        //return this.feignClientPostalCode.getPostalCodeJ0X2G0("J0X2G0");
        //Probar fallback
        return this.feignClientPostalCode.getPostalCodeJ0X2G0("asd");
    }

    /*
        Si el primer intento falla, espera 500ms y vuelve a intentar,
        si vuelve a fallar esta vez espera 2*500 para volver a intentar,
        y asi hasta que tenga exito o llegue a maxAttempts, si maxDelay esta
        activo el tiempo de espera no puede sobrepasar ese valor.
        Para este ejemplo: 500ms,1000ms,2000ms y lanza excepcion
     */
    @Retryable(retryFor = {HttpClientErrorException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 500,
                    multiplier = 2,
                    maxDelay = 2000),
            listeners = {"defaultRetryListener"},
            label = "RetryPostalCodeTemplateClient")
    public List<PostalCode> getPostalCodeJOX2G0RestTemplateClientRetry(){
        ParameterizedTypeReference<List<PostalCode>> typeRef = new ParameterizedTypeReference<List<PostalCode>>() {};
        HttpHeaders headers = new HttpHeaders();
        headers.add("x-api-key","zpsyaNJj4eZJa0IOlimGKQ==m2FKzSnqcZqIJhoP");

        HttpEntity<Void> entity = new HttpEntity<>(null,headers);//El primer argumento es el body el segundo par encabezados
        ResponseEntity<List<PostalCode>> response = this.restTemplate.exchange(url+"/v1/postalcode?postal_code=J0X2G0",
                HttpMethod.GET,
                entity,
                typeRef);
        return response.getBody();
    }

    /*
        Nota: aunque definamos la misma excepcion en noRetryFor y notRecoverable y halla un recover
        para la excepcion se llamara al recover (no cumpliendo lo que dice la documentacion de notRecoverable)
        Si definimos un recover que maneje una excepcion general, y definimos en notRecoverable la excepcion
        especifica, igualmente ira al recover si hay
        Si no queremos que la excepcion sea recuperable deberemos no definir un recover para la excepcion.

     */
    @CircuitBreaker(
            retryFor = HttpClientErrorException.BadRequest.class,
            noRetryFor = HttpServerErrorException.InternalServerError.class,
            notRecoverable = HttpServerErrorException.InternalServerError.class,
            maxAttempts = 3,
            resetTimeout = 3000l,
            openTimeout = 5000l,
            label = "CircuitBreakerPostalCode")
    public List<PostalCode> getPostalCodeJOX2G0RestTemplateClientBreak(){
        ParameterizedTypeReference<List<PostalCode>> typeRef = new ParameterizedTypeReference<List<PostalCode>>() {};
        HttpHeaders headers = new HttpHeaders();
        headers.add("x-api-key","zpsyaNJj4eZJa0IOlimGKQ==m2FKzSnqcZqIJhoP");

        HttpEntity<Void> entity = new HttpEntity<>(null,headers);//El primer argumento es el body el segundo par encabezados
        ResponseEntity<List<PostalCode>> response = this.restTemplate.exchange(url+"/v1/postalcode?postal_code=J0X2G0",
                HttpMethod.GET,
                entity,
                typeRef);
        return response.getBody();
    }

    /*
        Si necesitamos que intencionadamente el fallo del reintento detenga el procesamiento
        pero desea ver la excepcion original en lugar de ExhaustedRetryException, usar @Recover
        y atrapar la excepcion y luego lanzarla nuevamente con throw.
     */
    @Recover
    public List<PostalCode> recover(HttpClientErrorException.BadRequest e){
        log.info("recover HttpClientErrorException.BadRequest  activado");
        PostalCode defaultPostalCode = new PostalCode();
        defaultPostalCode.setTimezone(null);
        defaultPostalCode.setPostalCode(null);
        defaultPostalCode.setAreaCode(null);
        defaultPostalCode.setLon(null);
        defaultPostalCode.setLat(null);
        defaultPostalCode.setProvince(null);
        defaultPostalCode.setCity(null);
        return List.of(defaultPostalCode);
    }
/*
    @Recover
    public List<PostalCode> recover(HttpServerErrorException e){
        log.info("recover HttpServerErrorException.InternalServerError  activado");
        PostalCode defaultPostalCode = new PostalCode();
        defaultPostalCode.setTimezone(null);
        defaultPostalCode.setPostalCode(null);
        defaultPostalCode.setAreaCode(null);
        defaultPostalCode.setLon(null);
        defaultPostalCode.setLat(null);
        defaultPostalCode.setProvince(null);
        defaultPostalCode.setCity(null);
        return List.of(defaultPostalCode);
    }

    @Recover
    public List<PostalCode> recover(HttpServerErrorException.InternalServerError e){
        log.info("recover HttpServerErrorException.InternalServerError  activado");
        PostalCode defaultPostalCode = new PostalCode();
        defaultPostalCode.setTimezone(null);
        defaultPostalCode.setPostalCode(null);
        defaultPostalCode.setAreaCode(null);
        defaultPostalCode.setLon(null);
        defaultPostalCode.setLat(null);
        defaultPostalCode.setProvince(null);
        defaultPostalCode.setCity(null);
        return List.of(defaultPostalCode);
    }

*/

}
