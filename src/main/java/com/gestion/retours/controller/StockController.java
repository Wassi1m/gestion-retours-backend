package com.gestion.retours.controller;

import com.gestion.retours.annotation.LoggedApi;
import com.gestion.retours.entity.StockProduit;
import com.gestion.retours.service.StockService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@LoggedApi("Stock")
@RequestMapping("/api/stock")
@PreAuthorize("hasAnyRole('QUALITE','ADMIN')")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public ResponseEntity<List<StockProduit>> lister() {
        return ResponseEntity.ok(stockService.lister());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<StockProduit> ajuster(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        Integer q = body.get("quantiteStock");
        if (q == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(stockService.ajuster(id, q));
    }
}
