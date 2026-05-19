package com.example.bai4.controller;


import com.example.bai4.entity.Product;
import com.example.bai4.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductRepository repository;

    // GET all
    @GetMapping
    public List<Product> getAll() {
        return repository.findAll();
    }

    // GET by id
    @GetMapping("/{id}")
    public ResponseEntity<Product> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST create
    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product product) {
        if (product.getName() == null || product.getName().isBlank() || product.getPrice() <= 0) {
            return ResponseEntity.badRequest().build();
        }
        Product saved = repository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT update full
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateFull(@PathVariable Long id, @RequestBody Product product) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        if (product.getName() == null || product.getName().isBlank() || product.getPrice() <= 0)
            return ResponseEntity.badRequest().build();
        product.setId(id);
        Product updated = repository.save(product);
        return ResponseEntity.ok(updated);
    }

    // PATCH update partial
    @PatchMapping("/{id}")
    public ResponseEntity<Product> updatePartial(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        Product product = repository.findById(id).orElse(null);
        if (product == null) return ResponseEntity.notFound().build();

        updates.forEach((key, value) -> {
            switch (key) {
                case "name" -> product.setName((String) value);
                case "price" -> product.setPrice(Double.parseDouble(value.toString()));
            }
        });
        Product updated = repository.save(product);
        return ResponseEntity.ok(updated);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
