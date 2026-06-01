package com.example.clientes.retry;


import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.RetryListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DefaultRetryListener implements RetryListener {

    @Override
    public <T, E extends Throwable> boolean open(RetryContext context, RetryCallback<T, E> callback) {
        log.debug("Comienza las operacion de reintento: {}",context.getAttribute(RetryContext.NAME));

        return true;
    }

    @Override
    public <T, E extends Throwable> void close(RetryContext context, RetryCallback<T, E> callback,
                                        Throwable throwable) {
        if(throwable == null){
            log.debug("Operacion con exito despues de {} reintentos",context.getRetryCount());
            //log.debug("Tipo de excepcion: {}",throwable.getClass().getName());
        }else{
            log.debug("Operacion fallida despues de {} reintentos : {}",context.getRetryCount(),throwable.getMessage());
            //log.debug("Tipo de excepcion: {}",throwable.getClass().getName());
        }
    }

    @Override
   public <T, E extends Throwable> void onSuccess(RetryContext context, RetryCallback<T, E> callback, T result) {
        log.debug("Intento {} con exito",context.getRetryCount());
    }

    @Override
    public <T, E extends Throwable> void onError(RetryContext context, RetryCallback<T, E> callback,
                                          Throwable throwable) {
        log.debug("Reintento {} fallido {}",context.getRetryCount(),throwable.getMessage());
        //log.debug("Tipo de excepcion: {}",throwable.getClass().getName());
    }
}
