package com.warehouse.web;

import com.warehouse.model.Supplier;
import com.warehouse.repository.SupplierRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/suppliers/{name}")
class SupplierController {

    private final SupplierRepository suppliers;

    SupplierController(SupplierRepository suppliers) {
        this.suppliers = suppliers;
    }

    @GetMapping
    Supplier get(@PathVariable String name) {
        return suppliers.findById(name).orElseThrow();
    }

    @PutMapping
    Supplier write(@PathVariable String name, @RequestParam String phone) {
        return suppliers.save(new Supplier(name, phone));
    }
}
