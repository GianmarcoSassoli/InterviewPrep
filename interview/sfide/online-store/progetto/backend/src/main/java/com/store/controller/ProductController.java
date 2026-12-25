package com.store.controller;

import com.store.dto.PriceRequest;
import com.store.dto.ProductView;
import com.store.service.CatalogueService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
class ProductController {

    private final CatalogueService catalogue;

    ProductController(CatalogueService catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping
    List<ProductView> products() {
        return catalogue.products();
    }

    @GetMapping("/best-sellers")
    List<ProductView> bestSellers() {
        return catalogue.bestSellers();
    }

    @PutMapping("/{id}/price")
    ProductView changePrice(@PathVariable Long id, @RequestBody PriceRequest request) {
        return catalogue.changePrice(id, request.price());
    }
}
