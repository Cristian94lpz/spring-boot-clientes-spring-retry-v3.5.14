package com.example.clientes.servicios;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.clientes.feign.FeignClientPostalCode;
import com.example.clientes.pojo.PostalCode;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import com.github.tomakehurst.wiremock.stubbing.ServeEvent;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.retry.ExhaustedRetryException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@SpringBootTest
public class ApiNinjaServiceTest {

    private WireMockServer wireMockServer;
    private static final int port = 8080;
    private static final String host = "localhost";
    
    @Value("${api-ninja.api-key}")
    private String apiKey;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private WebClient webClient;

    @Autowired
    private FeignClientPostalCode feignClientPostalCode;

    @Autowired
    private ApiNinjaService apiNinjaService;

    @DynamicPropertySource
    static void registerPgProperties(DynamicPropertyRegistry registry) {
        registry.add("feign.postalCode.url", () -> "http://"+host+":"+port);

    }

    @BeforeEach
    void setup() {
        /*
            Si el servidor wiremock se esta ejecutando en la maquina local, osea, localhost,

            new WireMockServer(wireMockConfig()
            .bindAddress("192.168.1.111") Si uso una ip diferente del localhost, sino lo omito
            .port(8080));
            Debo usar el metodo stubFor() desde la instancia no usar el metodo stubFor() estatico
         */
        wireMockServer = new WireMockServer(WireMockConfiguration.options().bindAddress(host).port(port));
        wireMockServer.start();
        /*
            Si el servidor wiremock se esta ejecutando en un host remoto
            debo configurar el host con configureFor() y usar el metodo estatico stubFor()
            configureFor() se usa para configurar el cliente para comunicarse con un servidor wiremock remoto
         */
        //configureFor("https","api.api-ninjas.com",port);

    }

    @AfterEach
    void teardown() {
        if (wireMockServer != null) {
            wireMockServer.stop();
            wireMockServer = null;
        }
    }

    @Disabled
    @Test
    public void testGetPostalCodeJOX2G0RestTemplateClient(){
        String URL = "/v1/postalcode?postal_code=J0X2G0";

        //La url especificada en el stub debe ser relativa
        wireMockServer.stubFor(get(URL)
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(ok()
                        .withHeader("Content-Type","application/json")
                        .withBody("[{\"city\":\"Luskville\",\"province\":\"QC\",\"timezone\":\"America/Toronto\",\"lat\":\"45.5336\",\"lon\":\"-76.0167\",\"postal_code\":\"J0X 2G0\",\"area_code\":\"819\"}]"))
        );
        ParameterizedTypeReference<List<PostalCode>> typeRef = new ParameterizedTypeReference<List<PostalCode>>() {};
        HttpHeaders headers = new HttpHeaders();
        headers.add("x-api-key",apiKey);
        //headers.add(HttpHeaders.CONNECTION, "close");
        HttpEntity<Void> entity = new HttpEntity<>(null,headers);
        ResponseEntity<List<PostalCode>> response = this.restTemplate.exchange(wireMockServer.baseUrl()+URL,
                HttpMethod.GET,
                entity,
                typeRef);



        /*
            verify() se usa para confirmar que el servidor simulado recibio la
            solicitud HTTP especificada
         */

        wireMockServer.verify(getRequestedFor(urlEqualTo(URL))
                .withHeader("x-api-key",equalTo(apiKey)));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(200));
        assertThat(response.getBody()).isEqualTo(getPostales());

    }

    @Disabled
    @Test
    public void  testGetPostalCodeJOX2G0WebClient(){
        String URL = "/v1/postalcode?postal_code=J0X2G0";
        wireMockServer.stubFor(get(URL)
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(ok()
                        .withHeader("Content-Type","application/json")
                        .withBody("[{\"city\":\"Luskville\",\"province\":\"QC\",\"timezone\":\"America/Toronto\",\"lat\":\"45.5336\",\"lon\":\"-76.0167\",\"postal_code\":\"J0X 2G0\",\"area_code\":\"819\"}]"))
        );

        List<PostalCode> respuesta = this.webClient.get().uri(wireMockServer.baseUrl()+URL)
                //.header(HttpHeaders.CONNECTION, "close")
                .accept(MediaType.APPLICATION_JSON)
                .header("x-api-key",apiKey)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,response -> {
                    return Mono.error(new RuntimeException("Client error"));
                })
                .onStatus(HttpStatusCode::is5xxServerError,response -> {
                    return Mono.error(new RuntimeException("Server error"));
                })
                .toEntityList(PostalCode.class).block().getBody();


        wireMockServer.verify(getRequestedFor(urlEqualTo(URL))
                .withHeader("x-api-key",equalTo(apiKey)));
        assertThat(respuesta).isEqualTo(getPostales());


    }

    @Disabled
    @Test
    public void testGetPostalCodeJ0X2G0(){
        String URL = "/v1/postalcode?postal_code=J0X2G0";
        wireMockServer.stubFor(get(URL)
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(ok()
                        .withHeader("Content-Type","application/json")
                        .withBody("[{\"city\":\"Luskville\",\"province\":\"QC\",\"timezone\":\"America/Toronto\",\"lat\":\"45.5336\",\"lon\":\"-76.0167\",\"postal_code\":\"J0X 2G0\",\"area_code\":\"819\"}]"))
        );

        List<PostalCode> respuesta = this.feignClientPostalCode.getPostalCodeJ0X2G0("J0X2G0");

        PostalCode postalCode = new PostalCode();
        postalCode.setAreaCode("819");
        postalCode.setPostalCode("J0X 2G0");
        postalCode.setCity("Luskville");
        postalCode.setLat("45.5336");
        postalCode.setLon("-76.0167");
        postalCode.setProvince("QC");
        postalCode.setTimezone("America/Toronto");
        List<PostalCode> postales = new ArrayList<>();
        postales.add(postalCode);

        wireMockServer.verify(getRequestedFor(urlEqualTo(URL))
                .withHeader("x-api-key",equalTo(apiKey)));
        assertThat(respuesta).isEqualTo(postales);

    }

    /*
        Codigos de erros esperados:
        500 Internal Server Error: fallo general e inesperado en el servidor
        502 Bad Gateway: el servidor actuaba como puerta de enlace y recibio una respuesta invalida de otro servidor
        503 Service Unavailable: el servidor esta temporalmente fuera de servicio (caido o sobrecargado)
        504 Gateway Timeout: el servidor no recibio una respuesta a tiempo de otro servidor al que necesitaba
        para acceder para completrar la solicitud
        408 Request Timeout: el servidor cerro la conexion porque el cliente tardo demasiado en enviar la solicitud
     */

    //@Disabled
    @Test
    public void testGetPostalCodeJOX2G0RestTemplateClientRetry(){

        String escenarioName = "retry";
        String URL = "/v1/postalcode?postal_code=J0X2G0";

        wireMockServer.stubFor(get(urlEqualTo(URL))
                        .atPriority(1)
                .withName("stub start")
                .withHeader("x-api-key",equalTo(apiKey))
                .inScenario(escenarioName)
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("retry 1"));

        wireMockServer.stubFor(get(urlEqualTo(URL))
                        .atPriority(2)
                .withName("stub 2")
                .withHeader("x-api-key",equalTo(apiKey))
                .inScenario(escenarioName)
                .whenScenarioStateIs("retry 1")
                .willSetStateTo("retry 2")
                .willReturn(aResponse().withStatus(400)));

        wireMockServer.stubFor(get(urlEqualTo(URL))
                        .atPriority(3)
                .withName("stub 3")
                .withHeader("x-api-key",equalTo(apiKey))
                .inScenario(escenarioName)
                .whenScenarioStateIs("retry 2")
                .willReturn(aResponse().withStatus(400)));

        //Lanza la excepcion cuando no hay metodo de recuperacion
        //assertThrows(HttpClientErrorException.class,()-> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientRetry());

        //Con metodo de recuperacion
        List<PostalCode> respuesta = this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientRetry();

        List<ServeEvent> allEvents = wireMockServer.getAllServeEvents();
        for (ServeEvent event : allEvents) {
            // Verificar si la petición hizo match con algún stub
            if (event.getWasMatched()) {
                log.debug("##########################################################################################");
                log.debug("Date: " + event.getRequest().getLoggedDateString());
                log.debug("Protocolo: " + event.getRequest().getProtocol());
                log.debug("Metodo: " + event.getRequest().getMethod());
                log.debug("URL Solicitada: " + event.getRequest().getUrl());
                log.debug("URL absoluta: " + event.getRequest().getAbsoluteUrl());
                log.debug("Encabezados: " + event.getRequest().getHeaders());

                // Imprimir el ID y nombre del Stub utilizado
                log.debug("Stub ID: " + event.getStubMapping().getId());
                log.debug("Stub Nombre: " + event.getStubMapping().getName());
                log.debug("Stub scenario state: " + event.getStubMapping().getNewScenarioState());
                log.debug("Stub response headers: " + event.getStubMapping().getResponse().getHeaders());
                log.debug("Stub response status: " + event.getStubMapping().getResponse().getStatus());
                log.debug("##########################################################################################");

            } else {
                log.debug("Petición sin coincidencia: " + event.getRequest().getUrl());
            }
        }

        assertThat(respuesta).isEqualTo(getDefaultPostales());


        wireMockServer.verify(3,getRequestedFor(urlEqualTo(URL))
                .withHeader("x-api-key",equalTo(apiKey)));


    }

    //Sin recover
    @Disabled
    @Test
    public void testGetPostalCodeJOX2G0RestTemplateClientBreak() throws InterruptedException {

        String escenarioName = "break";
        String URL = "/v1/postalcode?postal_code=J0X2G0";

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs(Scenario.STARTED)
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 1"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 1")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 2"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 2")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 3"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 3")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 4"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 4")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 5"));

        int intentos = 7;
        Throwable e;
        for(int i=0;i<intentos;i++) {
            switch (i){
                case 0:
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 1: "+e.getCause().getClass().getName());
                    break;
                case 1:
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 2: "+e.getCause().getClass().getName());
                    break;
                case 2:
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 3: "+e.getCause().getClass().getName());
                    break;
                case 3:
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 4: "+e.getCause().getClass().getName());
                    break;
                case 4:
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 5: "+e.getCause().getClass().getName());
                    break;
                case 5:
                    Thread.sleep(3000l);
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 6: "+e.getCause().getClass().getName());
                    break;
                case 6:
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 7: "+e.getCause().getClass().getName());
                    break;
            }
            /*
                Si la solicitud falla y no se encuentra recover lanza la excepcion ExhaustedRetryException que envuelve
                 la causa original org.springframework.web.client.HttpClientErrorException$BadRequest
             */

        }

        wireMockServer.verify(5,getRequestedFor(urlEqualTo(URL))
                .withHeader("x-api-key",equalTo(apiKey)));

    }

    @Disabled
    @Test
    public void testGetPostalCodeJOX2G0RestTemplateClientBreakConRecover() throws InterruptedException {

        String escenarioName = "break";
        String URL = "/v1/postalcode?postal_code=J0X2G0";

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs(Scenario.STARTED)
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 1"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 1")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 2"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 2")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 3"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 3")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 4"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 4")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 5"));


        List<PostalCode> postales = getDefaultPostales();

        int intentos = 7;
        Throwable e;
        for(int i=0;i<intentos;i++) {
            switch (i){
                case 0:
                    List<PostalCode> respuesta1 = this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak();
                    assertThat(respuesta1).isEqualTo(postales);
                    break;
                case 1:
                    List<PostalCode> respuesta2 = this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak();
                    assertThat(respuesta2).isEqualTo(postales);
                    break;
                case 2:
                    List<PostalCode> respuesta3 = this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak();
                    assertThat(respuesta3).isEqualTo(postales);
                    break;
                case 3:
                    List<PostalCode> respuesta4 = this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak();
                    assertThat(respuesta4).isEqualTo(postales);
                    break;
                case 4:
                    List<PostalCode> respuesta5 = this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak();
                    assertThat(respuesta5).isEqualTo(postales);
                    break;
                case 5:
                    Thread.sleep(3000l);
                    List<PostalCode> respuesta6 = this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak();
                    assertThat(respuesta6).isEqualTo(postales);
                    break;
                case 6:
                    List<PostalCode> respuesta7 = this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak();
                    assertThat(respuesta7).isEqualTo(postales);
                    break;
            }
            /*
                Si la solicitud falla y hay recover , llama al recover. Lo llama estando abierto.  cerrado o semicerrado,
                si la solicitud falla. No lanza excepcion.

             */

        }

        wireMockServer.verify(5,getRequestedFor(urlEqualTo(URL))
                .withHeader("x-api-key",equalTo(apiKey)));

    }

    @Disabled
    @Test
    public void testGetPostalCodeJOX2G0RestTemplateClientBreakConRecoverNotRetry() throws InterruptedException {

        String escenarioName = "break";
        String URL = "/v1/postalcode?postal_code=J0X2G0";

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs(Scenario.STARTED)
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("solicitud 1"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 1")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 2"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 2")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 3"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 3")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 4"));

        wireMockServer.stubFor(get(URL)
                .inScenario(escenarioName)
                .whenScenarioStateIs("solicitud 4")
                .withHeader("x-api-key",equalTo(apiKey))
                .willReturn(aResponse().withStatus(400))
                .willSetStateTo("solicitud 5"));


        List<PostalCode> postales = getDefaultPostales();

        int intentos = 7;
        Throwable e;
        for(int i=0;i<intentos;i++) {
            switch (i){
                case 0:
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 1: "+e.getCause().getClass().getName());
                    break;
                case 1:
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 2: "+e.getCause().getClass().getName());
                    break;
                case 2:
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 3: "+e.getCause().getClass().getName());
                    break;
                case 3:
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 4: "+e.getCause().getClass().getName());
                    break;
                case 4:
                    e = assertThrows(ExhaustedRetryException.class, () -> this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
                    System.out.println("Excepcion lanzada en solicitud 5: "+e.getCause().getClass().getName());
                    break;
                case 5:
                    Thread.sleep(3000l);
                    List<PostalCode> respuesta6 = this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak();
                    assertThat(respuesta6).isEqualTo(postales);
                    break;
                case 6:
                    List<PostalCode> respuesta7 = this.apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak();
                    assertThat(respuesta7).isEqualTo(postales);
                    break;
            }
            /*
                En este ejemplo, el servidor lanzo una respuesta con codigo de estado 500 en la primera solicitud,
                esto genero una excepcion diferente a la declarada en retryFor, y hizo que el circuito se abra en
                el primer intento (sin llegar a maxAttempts)(no se contabilizo el fallo como intento), las
                siguientes solicitudes fallidas si estaban definidas en el retryFor, pero como el circuito estaba
                abierto el resto de las solcitudes fallaban con ExhaustedRetryException que envolvia la ultima
                excepcion lanzada (la que no era reintentable), entonces fue a buscar un metodo de recuperacion para
                la excepcion (la 500) y no la encontro ,entonces siguio lanzando ExhaustedRetryException. Hasta que
                paso el tiempo resetTimeout y volvio a cerrarse el circuito, y las siguientes solicitudes fallidas
                que generaban una excepcion (reintentable) pasaron a contarse y a acumularse hasta que el contador llego a 2.

                Si en el ejemplo hubieramos creado un recover para la excepcion no reintentable, todas la siguientes
                solicitudes fallidas se hubieran recuperado con el metodo recover de la excepcion no reintentable.

             */

        }

        wireMockServer.verify(3,getRequestedFor(urlEqualTo(URL))
                .withHeader("x-api-key",equalTo(apiKey)));

    }

    public List<PostalCode> getDefaultPostales(){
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

    public List<PostalCode> getPostales(){
        PostalCode postalCode = new PostalCode();
        postalCode.setAreaCode("819");
        postalCode.setPostalCode("J0X 2G0");
        postalCode.setCity("Luskville");
        postalCode.setLat("45.5336");
        postalCode.setLon("-76.0167");
        postalCode.setProvince("QC");
        postalCode.setTimezone("America/Toronto");
        return List.of(postalCode);
    }
}
