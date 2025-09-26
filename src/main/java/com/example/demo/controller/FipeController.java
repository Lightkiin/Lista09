package com.example.demo.controller;

import com.example.demo.dto.CarRequest;
import com.example.demo.dto.CarResponse;
import com.example.demo.service.FipeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fipe")
public class FipeController {

    private final FipeService fipeService;

    public FipeController(FipeService fipeService) {
        this.fipeService = fipeService;
    }

    @PostMapping("/valor")
    public ResponseEntity<CarResponse> obterValorFipe(@RequestBody CarRequest request) {
        try {
            CarResponse response = fipeService.buscarValorTabelaFipe(request.getMarca(), request.getModelo(), request.getAno());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }
}
