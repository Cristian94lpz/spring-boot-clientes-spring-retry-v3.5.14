# Clientes REST 

# Dependencias servidor
Por defecto Spring usa Tomcat para SpringMVC y Netty para Spring WebFlux.
Si necesito cambiar el servidor por otro, solo debo excluir la dependencia del servidor 
predeterminado y Spring configurara automaticamente con la dependencia del servidor nuevo.

# Dependencias cliente
WebClient necesita una biblioteca cliente HTTP para realizar solicitudes. El cliente 
predeterminado es Netty.
Podemos utilizar los siguientes clientes:

* Reactor Netty
* JDK HttpClient
* Jetty Reactive HttpClient
* Apache HttpComponents


## WebClient
WebClient es un cliente HTTP reactivo y no bloqueante proporcionado por Spring WebFlux. 
Es un reemplazo para RestTemplate. Ofrece soporte para operaciones sincronas como 
asincronas (el HttpClient debe ser asincrono en ambos casos).

### Manejo de errores
#### OnStatus
Este metodo permite examinar el codigo de estado y decidir que hacer en funcion de la respuesta que se reciba del servidor.
OnStatus lee la linea de estado HTTP si esperar a que se complete el cuerpo de la solicitud.
Si necesita examinar el cuerpo de la respuesta puede llamar a bodyToMono(), dentro del manejador.

### Manejo de respuesta
#### retrieve()
El metodo retrieve() se utiliza para declarar como extraer la respuesta.
Las formas de extraccion son:

* **toEntity(class)**: devuelve un `Mono<ResponseEntity<Class>>`
* **bodyToMono(class)**: devuelve un `Mono<Class>`
* **bodyToFlux(Cola.class)**: obtenemos una secuencia de objetos decodificados

#### exchange()
Los metodos exchange son utiles para casos mas avanzados donde se necesita un mayor control sobre la respuesta.
Metodos exchange:

* **exchangeToMono()**
* **exchangeToFlux()**

### Configuracion de instancia de WebClient
Se puede modificar una instancia de WebClient con el metodo mutate() para agregar filtros,etc.

### Cuerpo de la solicitud
El cuerpo de la solicitud se puede codificar a partir de cualquier tipo asíncrono manejado por 
`ReactiveAdapterRegistry`, como Mono o Flux.

#### Mono
```
	Mono<Person> personMono = ... ;
	Mono<Void> result = client.post()
		.uri("/persons/{id}", id)
		.contentType(MediaType.APPLICATION_JSON)
		.body(personMono, Person.class)
		.retrieve()
		.bodyToMono(Void.class);
```
#### Flux
```
	Flux<Person> personFlux = Flux.fromIterable(personList) ;
	
	Mono<Void> result = client.post()
		.uri("/persons/{id}", id)
		.contentType(MediaType.APPLICATION_STREAM_JSON)
		.body(personFlux, Person.class)
		.retrieve()
		.bodyToMono(Void.class);
```
#### Si tiene el valor real
```
	Person person = ... ;
	
	Mono<Void> result = client.post()
		.uri("/persons/{id}", id)
		.contentType(MediaType.APPLICATION_JSON)
		.bodyValue(person)
		.retrieve()
		.bodyToMono(Void.class);
```
#### Datos de formulario
El contenido se establece automáticamente en `application/x-www-form-urlencoded` por el `FormHttpMessageWriter`.
```
	MultiValueMap<String, String> formData = ... ;
	
	Mono<Void> result = client.post()
		.uri("/path", id)
		.bodyValue(formData)
		.retrieve()
		.bodyToMono(Void.class);
```
O tambien:
```
	Mono<Void> result = client.post()
		.uri("/path", id)
		.body(fromFormData("k1", "v1").with("k2", "v2"))
		.retrieve()
		.bodyToMono(Void.class);
```
#### Multipart
Para enviar datos multipart, debe proporcionar un `MultiValueMap<String, ?>` cuyos valores son cualquier instancia
de `Object` que representa parte del contenido o `HttpEntity` instancias que representan el contenido
y encabezados para una parte.
```
  MultipartBodyBuilder builder = new MultipartBodyBuilder();
	  builder.part("fieldPart", "fieldValue");
	  builder.part("filePart1", new FileSystemResource("...logo.png"));
	  builder.part("jsonPart", new Person("Jason"));
	  builder.part("myPart", part);

	Mono<Void> result = client.post()
		.uri("/path", id)
		.body(builder.build()) //MultiValueMap<String, HttpEntity<?>>
		.retrieve()
		.bodyToMono(Void.class);
```
O tambien:
```
	Mono<Void> result = client.post()
		.uri("/path", id)
		.body(fromMultipartData("fieldPart", "value").with("filePart", resource))
		.retrieve()
		.bodyToMono(Void.class);
```
### Filtros
Puedes registrar un filtro de cliente ( `ExchangeFilterFunction`) a través del `WebClient.Builder` para 
interceptar y modificar las solicitudes.
```
	WebClient client = WebClient.builder()
	.filter((request, next) -> {
				ClientRequest filtered = ClientRequest.from(request)
						.header("foo", "bar")
						.build();
				return next.exchange(filtered);
			})
			.build();
```
### Bloqueo
Se puede obtener un resultado de manera sincrona utilizando el metodo block().
Aunque se aconseja usar una funcion de suspension o devolver `Flow` en el metodo de controlador
tanto en SpringMVC o Spring WebFlux.



## RestTemplate
RestTemplate es un cliente sincrono proporcionado por Spring para realizar solicitudes HTTP.
RestTemplate utiliza una implementacion subyacente de HttpClient para gestionar las solicitudes HTTP.
Por defecto usa `SimpleClientHttpRequestFactory`, que crea una nueva `HttpURLConnection` (basada en las
bibliotecas HTTP del JDK) para cada solicitud. Esta fabrica no incluye un pool de conexiones integrado.
Sin embargo, a partir de Spring 4.3, se puede configurar para usar `HttpComponentsClientRequestFactory`
que se basa en Apache HttpClient y proporciona capacidades de agrupacion de conexiones.

Tipos de `HttpRequestFactory`:

* **SimpleClientHttpRequestFactory**  (java.net.HttpURLConnection) Limitado a HTTP/1.1
* **HttpComponentsClientHttpRequestFactory**
* **JdkClientHttpRequestFactory** (java.net.http.HttpClient)
* **JettyClientHttpRequestFactory**

### Configurar
Se puede crear un `@Bean` que devuelva un `RestTemplate` en una clase `@Configuration`.
Tambien se puede obtener en una clase `@Component` un `RestTemplate.Builder` y personalizarlo para ser usado solo 
en el ambito de esa clase. Se puede crear un `@Bean` que devuelva un `RestTemplate.Builder` preconfigurado en lugar
del autoconfigurado por Spring, configurando el `RestTemplate.Builder` en ese bean o inyectando la configuracion
desde un `RestTemplateCustomizer` anotado con `@Component` (esta configuracion es global para cada instancia
RestTemplate en la aplicacion).



### exchange()
El metodo exchange() es un metodo de proposito general que puede manejar todos los metodos 
HTTP. Permite especificar el metodo HTTP que se desea utilizar, junto con una entidad de solicitud
que puede incluir encabezados y un cuerpo.
Devuelve un objeto ResponseEntity que contiene el cuerpo de la respuesta, el codigo de estado
y los encabezados.

### getForEntity()
getForEntity() esta diseñado especificamente para realizar solicitudes GET. Devuelve un `ResponseEntity`.

### getForObject()
Este metodo devuelve el cuerpo de la respuesta como un `Object`.

### Excepciones RestTemplate
#### Manejo de errores predeterminado
Por defecto, RestTemplate generara las siguientes excepciones en caso de un error HTTP:
* `HttpClientErrorException` en caso de estado HTTP 4xx
* `HttpServerErrorException` en caso de estado HTTP 5xx
* `UnknowHttpStatusCodeException` en caso de un estado HTTP desconocido
* `HttpStatusCodeException` para cualquier estado HTTP de error
* `ResourceAccessException` se genera en caso de errores de E/S, como tiempos de espera de conexión o cuando el host no es accesible.

Todas estas excepciones son extensiones de `RestClientResponseException`
Se puede encapsular la llamada en un bloque try/catch para procesar la excepcion segun convenga.
`HttpStatusCodeException` nos permite obtener el codigo de estado HTTP con el metodo getStatusCode()
y el cuerpo de la respuesta con e.getResponseBodyAs().

### Manejo de errores HTTP comunes 
Consiste en crear una clase que implemente `ResponseErrorHandler` que leera el estado HTTP de la respuesta
y lanzara una excepcion o ignorara el estado HTTP y dejara continuar con el flujo de la respuesta.
El `ResponseErrorHandler` se debe registrar en la instancia de RestTemplate con el metodo errorHandler()

# ObjectMapper

## Serializador
Para definir un serializador JSON para un objeto Java, utilice la clase abstracta `JsonSerializer`.
Un serializador se usa para convertir un objeto Java a JSON.

## Deserializador
Para definir un deserializador JSON para un objeto Java, utilice la clase abstracta `JsonDeserializer`.
Un deserializador se usa para convertir un JSON a un objeto Java.

## Registrar serializador o deserializador
Hay dos maneras de registrarlos en Spring.

* De forma local:

	`@JsonSerialize(using = SerializableClass.class)` ,anotada directamente en la propiedad del POJO
	`@JsonDeserialize(using = DeserializeClass.class)`, anotada directamente en la propiedad del POJO.
	De esta forma se usan los serializadores y deserializadores de forma particular.

* De forma global:

	Si necesitamos registralos de forma global las clases donde se definen el serializador y el deserializador
	deben ser registradas en el ObjectMapper de la aplicacion.

Si necesitamos solo renombrar las propiedades usar `@JsonProperty` o `@JsonAlias`. 


## Spring Retry
Spring Retry simplifica los reintentos al eliminar la necesidad de bucles manuales, contadores y retrasos. 
En lugar de escribir la lógica de reintento manualmente, podemos aplicar el comportamiento de reintento de 
forma declarativa a cualquier método. Esto mantiene el código más limpio, facilita el mantenimiento y mejora 
considerablemente las pruebas. Antes de usar estas funciones, necesitamos realizar una pequeña configuración
en nuestro proyecto.

### Dependencias para Spring Retry
Spring Retry necesita `spring-aspects` y `spring-retry`.

### Habilitar mecanismo de reintentos
Para habilitar las anotaciones `@Retryable` y `@Recover` de Spring debe anotar cualquier
clase `@Configuration` con `@EnableRetry`.


## Spring Retry
Spring Retry es sincrono. `RetryTemplate` y `@CircuitBreaker`(con estado) es thread-safe.
El hilo en ejecución se suspende durante el período de espera. Esto puede provocar cuellos de 
botella en el rendimiento si se utiliza para retrasos prolongados en los hilos de solicitudes web.
Por defecto, cada intento de reintento y eventuales operaciones `@Recover` se realizan de forma secuencial
en el mismo hilo que inició el proceso.
Puedes anotar tu método o un método que lo llama con `@Async` junto a `@Retryable` esto descarga toda la secuencia
de reintentos de bloqueo a un grupo de subprocesos independiente.

**Nota:** Esta dependencia esta en mantenimiento, no se actualizara. Migrar a Spring Framework 7 y usar sus mecanismos de 
resiliencia.

**Nota:** Los listener se activaran tambien para `@CircuitBreaker`.

### @Retryable
Esta anotacion se usa para agregar funcionalidad de reintentos al metodo anotado.
Si no declaramos ningun atributo, el mecanismo de reintento se activara para cualquier
excepcion.
Si se alcanza el numero maximo de intentos y no hay un metodo `@Recover` para el mecanismo de reserva 
termina de reintentar y lanza la excepcion del ultimo intento.

### @Recover
Si todos los reintentos fallan, el metodo de reserva se ejecuta.

### @CircuitBreaker
Si la tasa de fallos es alta, se activa el circuitBreaker para detener las llamadas por
un tiempo. Previene que el sistema se sobrecargue por reintentos fallidos.
Un metodo anotado `@CircuitBreaker` no debe llamarse en la misma clase, ya que no se habilitara
el proxy (esto es debido al uso de AOP).

### Fallos intentos
Cuando Spring Retry agota todos los intentos y ningún método de reserva/recuperación coincide 
con la firma, lanza la excepción que genero el fallo. 

Si estamos usando `@CircuitBreaker` y no hay un metodo `@Recover`, cada intento fallido lanzara una
`ExhaustedRetryException` que envuelve en su interior el ultimo fallo detectado. Podemos consultarlo
con getCause(). Si hay un metodo recover lo llamara siempre que falle la solicitud, este abierto o
cerrado.

Si el intento fallido lanza una excepcion que es no reintentable el circuito se abrira y la excepcion
se envolvera en `ExhaustedRetryException` y se lanzara si no hay un metodo recover (si hay recover no se
lanza). Las siguientes solicitudes  aunque fallen con excepcion reintentable, como el circuito esta abierto 
fallaran inmediatamente con la ultima excepcion lanzada, osea, `ExhaustedRetryException` envolviendo la excepcion no reintentable.
Se buscara un metodo recover para esa excepcion, si lo hay no se lanzara.

En circuit breaker si una excepcion esta marcada como reintentable , el fallo aumentara el contador,
hasta que llegue a `maxAttempts` y abra el circuito, pero si la excepcion no esta marcada como reintentable abrira el 
circuito al primer fallo (este intento no se contabilizara). 

# OpenFeign
Feign facilita la escritura de clientes de servicios web gracias a su compatibilidad con anotaciones
conectables, que incluye anotaciones de Feign y anotaciones JAX-RS.
Además, Spring Cloud añade compatibilidad con las anotaciones de Spring MVC y con el uso de los mismos
`HttpMessageConverters` que se utilizan en Spring Web.

Una de las grandes ventajas de usar Feign es que no tenemos que escribir ningún código para llamar al
servicio, aparte de la definición de una interfaz.

## Como funciona?
La anotacion `@FeignClient` crea dinamicamente un proxy de la interfaz anotada en tiempo
de ejecucion. Cada metodo de esta interfaz corresponde a una solicitud HTTP al servicio
especificado en la anotacion. Cuando se llama a un metodo de la interfaz, Spring intercepta
la llamada y la traduce en una solicitud HTTP, incluyendo el mapeo de URL, la conversion
del cuerpo de la solicitud y la respuesta, y la configuracion de las cabeceras. A continuacion
envia esta solicitud al servicio de destino, procesa la respuesta y la devuelve como valor
de retorno del metodo.

## Habilitar clientes Feign
Con la anotacion `@EnableFeignClients` habilitamos el escaneo de componentes para interfaces que se declaran
clientes de Feign para poder generar implementaciones proxy para ellas . Esta anotacion la agregamos a la
clase principal de la aplicacion SpringBoot.

## Configuracion
Cada cliente Feign se compone de un conjunto de componentes personalizables.
Spring Cloud crea un nuevo conjunto predeterminado bajo demanda para cada cliente con un
nombre utilizando la clase `FeignClientsConfiguration`, que podemos personalizar.
La clase anterior contiene los siguientes beans:
* **Decodificador:** `ResponseEntityDecoder`, que encapsula SpringDecoder y se utiliza para decodificar la respuesta.
* **Codificador:** SpringEncoder se utiliza para codificar el RequestBody.
* **Registrador:** Slf4jLogger es el registrador predeterminado utilizado por Feign.
* **Contrato:** SpringMvcContract, que proporciona procesamiento de anotaciones.
* **Feign-Builder-HystrixFeign.Builder** se utiliza para construir los componentes.
* **Cliente:** `LoadBalancerFeignClient` o cliente Feign predeterminado.

### Configuracion personalizada
Si queremos personalizar uno o mas de estos beans, podemos sobrescribirlos creando una clase
de configuracion (si queremos una configuracion global debe estar anotada con `@Configuration`
,si es para una configuracion especifica no debe anotarla) que luego agregamos a la `@FeignClient`.

```
	@FeignClient(value = "jplaceholder",
				url = "https://jsonplaceholder.typicode.com/",
				configuration = ClientConfiguration.class)

	.........................................................

	public class ClientConfiguration {
		@Bean
		public OkHttpClient client() {
			return new OkHttpClient();
		}
	}
```
### Configuracion mediante propiedades
En lugar de usar una clase de configuracion, podemos usar propiedades de la aplicacion para configurar
los clientes Feign:
```
	feign.client.config.default.connectTimeout=5000
	feign.client.config.default.readTimeout=5000
	feign.client.config.default.loggerLevel=basic`
```
Con esta configuracion, establecemos los tiempos de espera en cinco segundos y el nivel de registro
en basico para cada cliente declarado en la aplicacion.
Finalmente, podemos crear la configuracion con `default` como nombre de cliente para configurar  todos
los objetos `@FeignClient`, o podemos declarar el nombre del cliente feign para una configuracion:
```
	feign.client.config.jplaceholder...
```

Si tenemos tanto el bean `@Configuration` como las propiedades de configuracion, las propiedades
de configuracion anularan los valores del bean `@Configuration`.

### Interceptores
Los interceptores pueden realizar tareas implicitas,  desde la autenticacion hasta el registro
de eventos para cada solicitud/respuesta HTTP.

#### RequestInterceptor
Podemos implementar un `RequestInterceptor` creando una clase que implemente `RequestInterceptor`.
```
	public class MyRequestInterceptor implements RequestInterceptor {
		@Override
		public void apply(RequestTemplate template) {
			template.header("X-Custom-Header", "MyValue");
		}
	}
```

```
	@Configuration
	public class GlobalFeignConfig {
		@Bean
		public RequestInterceptor globalInterceptor() {
			return new MyRequestInterceptor();
		}
	}
```

Podemos tambien registrar el interceptor en el archivo de propiedades:
```
	feign.client.config.default.requestInterceptors=com.example.Interceptor
```
O crear directamente un bean RequestInterceptor:
```
	@Bean
	public RequestInterceptor requestInterceptor() {
		return requestTemplate -> {
			requestTemplate.header("user", username);
			requestTemplate.header("password", password);
			requestTemplate.header("Accept", ContentType.APPLICATION_JSON.getMimeType());
			};
	}
```
Tambien  podemos utilizar la clase `BasicAuthRequestInterceptor` para incluir encabezados de autenticacion
basica:
```
	@Bean
	public BasicAuthRequestInterceptor basicAuthRequestInterceptor() {
		return new BasicAuthRequestInterceptor("username", "password");
	}
```
### Soporte Hystrix
Feign es compatible con Hystrix, por lo que podemos implementar el patron de reserva.
Con el patron de reserva, cuando falla una llamada a un servicio remoto, en lugar de
generar una excepcion, el consumidor del servicio ejecutara una ruta de codigo
alternativa para intentar llevar a cabo la accion por otro medio.
Para habilitar Hystrix necesitamos agregar la propiedad `feign.hystrix.enabled=true` en
el archivo de propiedades.
```
	@Component
	public class JSONPlaceHolderFallback implements JSONPlaceHolderClient {
	
		@Override
		public List<Post> getPosts() {
			return Collections.emptyList();
		}
		
		@Override
		public Post getPostById(Long postId) {
			return null;
		}
	}
```

Debemos tambien establecer nuestra clase alternativa en el @FeignClient:
```
	@FeignClient(value = "jplaceholder",
	url = "https://jsonplaceholder.typicode.com/",
	fallback = JSONPlaceHolderFallback.class)
	public interface JSONPlaceHolderClient {
	// APIs
	}
```
### Registro
Por defecto se crea un registrador por cada cliente Feign.
Para habilitar el registro debemos declararlo en `application.properties` utilizando el
nombre del paquete de las interfaces del cliente:
```
	logging.level.com.example.client=DEBUG
```
Para habilitar un cliente en particular:
```
	logging.level.com.example.client.JSONPlaceHolderClient=DEBUG
```
El registro de Feign solo responde al nivel DEBUG.
Con el bean `Logger.Level` podemos configurar cuanto registrar por cliente:
```
	public class ClientConfiguration {
		@Bean
		Logger.Level feignLoggerLevel() {
			return Logger.Level.BASIC;
		}
	}
```
Niveles de registro:
* **NONE:** no se registra informacion, es la opcion predeterminada
* **BASIC:** registra solo el metodo de solicitud, la URL y el estado de la respuesta
* **HEADERS:** registran la informacion basica junto con las cabeceras de solicitud y respuesta
* **FULL:** registra el cuerpo, los encabezados y los metadatos tanto de la solicitud como de
  la respuesta

### Manejo de errores
El manejador de errores predeterminado de Feign, siempre lanza una `FeignException`.
Podemos personalizar la excepcion que se lanza, creando una clase que implemente `ErrorDecoder`.
```
	public class CustomErrorDecoder implements ErrorDecoder {
		@Override
		public Exception decode(String methodKey, Response response) {
			switch (response.status()){
			case 400:
				return new BadRequestException();
			case 404:
				return new NotFoundException();
			default:
				return new Exception("Generic error");
			}
		}
	}
```
Luego debemos reemplazar el ErrorDecoder predeterminado agregando un bean a la
clase de configuracion.
```
	public class ClientConfiguration {
		@Bean
		public ErrorDecoder errorDecoder() {
			return new CustomErrorDecoder();
		}
	}
```
## @FeignClient
Se puede escribir clientes HTTP simplificados utilizando `@FeignClient` en una interfaz que
contiene las firmas de los metodos para las operaciones a realizar.

```
	@FeignClient("Order-Service")
	public interface OrderClient {
		@GetMapping("/orders/{userId}")
		List<Order> getOrdersByUserId(@PathVariable("userId") String userId);
	}
```

## CircuitBreaker
Si utilizamos el disyuntor Resilience4j no podemos usar `Retryer` de Feign. El `Retryer` no funcionara correctamente
con Resilience4j.
Debe utilizar `Retry` de Resilience4j en lugar `Retryer` de Feign.
Fallback no puede funcionar sin una dependencia de tolerancia a fallos como `Resilience4j` o `Hystrix`. Se recomienda
utilizar `Resilience4j` en lugar de `Hystrix`, ya que esta ultima esta en desuso.

# Wiremock

Wiremock funciona mediante la creacion de un servidor HTTP simulado que reproduce
el comportamiento real de una API. En lugar de que la aplicacion Java llame a un servicio
de terceros en tiempo real, envia solicitudes a una instancia local (o remota) de WireMock,
que devuelve respuestas predefinidas en funcion de su configuracion.

## Flujo de trabajo
1. **Inicia el servidor:** se puede ejecutar Wiremock como un archivo JAR independiente,
   un contenedor Docker o directamente dentro del codigo Java utilizando reglas o extensiones JUnit.
2. **Stubbing:** definimos "stubs" que le dicen al servidor "si recibe una solicitud que
   se parece a esto, entonces devuelva esto".
3. **Ejecucion:** la aplicacion que se esta probando realiza una llamada HTTP real a la URL
   del servidor WireMock en lugar de al servicio real.
4. **Verificacion:** despues de ejecutar las pruebas, puedes pedirle a WireMock que verifique
   que realmente recibio las solicitudes esperadas de tu aplicacion.

**Nota:** Al crear un WireMockServer se le configura un host y un puerto, este puede ser el localhost (se
puede especificar como 'localhost' o por el IP address) o un servidor remoto. Este servidor WireMock
recibira solicitudes con la baseUrl (host:puerto) definida en su creacion. El cliente a probar debe
hacer una solicitud al servidor WireMock (especificando un protocolo y el nombre o direccion host de WireMock).
Se configura en el servidor WireMock el stub que coincida con una url relativa determinada.

# Git

## Tipos de confirmacion

* **feat**: confirmacion que anade una nueva caracteristica
* **fix**: confirmacion que corrige un error
* **refactor**: codigo refactorizado que no corrige un error ni añade una funcion, sino que reescribe/reestructura el codigo
* **chore**: cambios que no estan relacionados con una correccion o caracteristica y que no modifican los
  archivos src o test; confirmaciones diversas (actualizar dependencias o modificar el archivo .gitignore, etc)
* **perf**: confirmaciones orientadas a mejorar el rendimiento
* **ci**: confirmaciones relacionadas con la integracion continua
* **ops**: confirmaciones que afectan a componentes operativos como infraestructura, despliegue, copias de seguridad, recuperacion, etc
* **build**: cambios que afectan al sistema de compilacion, herramienta de compilacion, canalizacion de CI, dependencias, version, etc
* **docs**: confimaciones que afectan a la documentacion, como el archivo README
* **style**: cambios que no afectan el significado del codigo, probablemente relacionados con el formato del codigo,
  como espacios en blanco, puntos y comas faltantes, etc
* **revert**: revierte una confirmacion anterior
* **test**: confirmaciones que añaden pruebas faltantes o corrigen pruebas existentes

## Sintaxis
```
    <tipo> [(contexto opcional)] : descripcion
``` 
Ejemplo:
```
    fix(auth): correccion en la validacion de password
```











