package com.example.clientes.controladores;

import com.example.clientes.pojo.PostalCode;
import com.example.clientes.servicios.ApiNinjaService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@ResponseBody
@RequestMapping("/postal-code")
public class PostalCodeController {

    private ApiNinjaService apiNinjaService;

    public PostalCodeController(ApiNinjaService apiNinjaService){
        this.apiNinjaService = apiNinjaService;
    }

    @GetMapping("/template/JOX2G0")
    public ResponseEntity<List<PostalCode>> getPostalCodeTemplate(){
        return ResponseEntity.ok(apiNinjaService.getPostalCodeJOX2G0RestTemplateClient());
    }

    @GetMapping("/web/JOX2G0")
    public ResponseEntity<List<PostalCode>> getPostalCodeWeb(){
        return ResponseEntity.ok(apiNinjaService.getPostalCodeJOX2G0WebClient());
    }

    @GetMapping("/web/exchange/JOX2G0")
    public ResponseEntity<List<PostalCode>> getPostalCodeWebExchange(){
        return ResponseEntity.ok(apiNinjaService.getPostalCodeJOX2G0WebClientExchange());
    }

    @GetMapping("/feign/J0X2G0")
    public ResponseEntity<List<PostalCode>> getPostalCodeFeign(){
        return ResponseEntity.ok(apiNinjaService.getPostalCodeJ0X2G0FeignClient());
    }

    @GetMapping("/template/retry/JOX2G0")
    public ResponseEntity<List<PostalCode>> getPostalCodeTemplateRetry(){
        return ResponseEntity.ok(apiNinjaService.getPostalCodeJOX2G0RestTemplateClientRetry());
    }

    @GetMapping("/template/break/JOX2G0")
    public ResponseEntity<List<PostalCode>> getPostalCodeTemplateBreak(){
        return ResponseEntity.ok(apiNinjaService.getPostalCodeJOX2G0RestTemplateClientBreak());
    }
}
