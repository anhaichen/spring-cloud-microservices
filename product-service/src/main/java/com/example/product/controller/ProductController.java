package com.example.product.controller;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    private static final List<Map<String, Object>> products = new ArrayList<>();
    
    static {
        Map<String, Object> p1 = new HashMap<>();
        p1.put("id", 1L);
        p1.put("name", "笔记本电脑");
        p1.put("price", 5999.0);
        p1.put("stock", 50);
        products.add(p1);
        
        Map<String, Object> p2 = new HashMap<>();
        p2.put("id", 2L);
        p2.put("name", "无线鼠标");
        p2.put("price", 199.0);
        p2.put("stock", 200);
        products.add(p2);
    }
    
    @GetMapping
    public List<Map<String, Object>> getAllProducts() {
        return products;
    }
    
    @GetMapping("/{id}")
    public Map<String, Object> getProduct(@PathVariable Long id) {
        return products.stream()
                .filter(p -> id.equals(p.get("id")))
                .findFirst()
                .orElse(null);
    }
}
