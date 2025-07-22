package com.example.mongodbintegra.MongoDbIntegration.service;

import com.example.mongodbintegra.MongoDbIntegration.model.Products;
import com.example.mongodbintegra.MongoDbIntegration.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {
    @Autowired
    ProductRepository productRepository;

    public Products save(Products products){
        return productRepository.save(products);
    }

    public List<Products> getAllProducts(){
        return productRepository.findAll();
    }

    public String deleteProducts(){
        productRepository.deleteAll();
        return "delete Successfully";
    }

    public Products getByNameAndPrice(String name, double price){
        return productRepository.getProductsDetailsByNameAndPrice(name, price);
    }

    @Transactional
    public Products updateNameAndPrice(int productId, String newName, double newPrice) {
        Products product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setName(newName);
        product.setPrice(newPrice);

        // Simulate failure
        if (newPrice < 0) {
            throw new RuntimeException("Invalid price, rolling back transaction");
        }

        return productRepository.save(product);
    }

    public Products findByName(String name){
        return productRepository.findByName(name).orElseThrow(()->new RuntimeException("Product name not found"));
    }

    public Products findByNameEqualIngoreCase(String name){
        return productRepository.findByNameIgnoreCase(name).orElseThrow(()->new RuntimeException("Product name not found"));
    }

    public List<Products> findByNameContainingIgnoreCase(String keyword){
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }

    public List<Products> findByNameStartingWithIgnoreCase(String prefix){
        return productRepository.findByNameStartingWithIgnoreCase(prefix);
    }

    public List<Products> findByNameEndingWithIgnoreCase(String suffix){
        return productRepository.findByNameEndingWithIgnoreCase(suffix);
    }
}
