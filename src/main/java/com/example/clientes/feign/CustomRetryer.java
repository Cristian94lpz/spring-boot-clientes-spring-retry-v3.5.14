package com.example.clientes.feign;

import feign.RetryableException;
import feign.Retryer;
import lombok.extern.slf4j.Slf4j;



@Slf4j
public class CustomRetryer extends Retryer.Default {

    private final long period;
    private final long maxPeriod;
    private final int maxAttempts;
    /*
        period : el intervalo inicial (en milisegundos) antes del primer intento de
        reintento
        maxPeriod: el intervalo maximo permitido entre reintentos. Aunque el retraso
        aumenta exponencialmente, nunca superara este valor
        maxAttempts: el numero total de intentos de ejecucion, incluyendo la llamada
        inicial (un valor de 5 significa 1 llamada inicial + 4 reintentos)

        La implementacion por defecto Retryer.Default utiliza un multiplicador fijo de 1.5
        para aumentar el tiempo de espera entre cada intento
        Por cada reintento multiplica el intervalo anterior por 1.5 hasta que llegue a
        maxPeriod.
     */
    public CustomRetryer(long period, long maxPeriod, int maxAttempts){
        super(period, maxPeriod, maxAttempts);
        this.period = period;
        this.maxPeriod = maxPeriod;
        this.maxAttempts = maxAttempts;
        System.out.println("period: "+period + "  maxPeriod: "+maxPeriod+"  maxAttempts: "+maxAttempts);
    }

    @Override
    public void continueOrPropagate(RetryableException e){
        log.info("Intento ", e);
        super.continueOrPropagate(e);
    }
    /*
    Definir el metodo clone() es importante para:
    Aislamiento por solicitud: feign llama a clone() para cada solicitud. Esto garantiza que cada solicitud
    tenga su propio estado de reintento independiente (como el contador de intentos actual) y no se
    vea afectada por otras solicitudes simultaneas.
    Seguridad de los hilos: porque los reintentos a menudo mantienen el estado (por ejemplo, int attempt),
    la clonacion es necesaria para evitar condiciones de carrera en entornos multihilos donde varias
    solicitudes pueden compartir el mismo cliente Feign

    Cuando el cliente feign hace una solicitud y falla, clona el CustomRetryer solo una vez para toda la
    secuencia de solicitudes
   */

    @Override
    public Retryer clone(){
        log.info("Se clona CustomRetryer");
        return new CustomRetryer(period,maxPeriod, maxAttempts);
    }


}
