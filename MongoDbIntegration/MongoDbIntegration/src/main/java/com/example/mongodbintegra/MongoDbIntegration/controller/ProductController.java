package com.example.mongodbintegra.MongoDbIntegration.controller;

import com.example.mongodbintegra.MongoDbIntegration.exception.ProductNotFoundException;
import com.example.mongodbintegra.MongoDbIntegration.model.Products;
import com.example.mongodbintegra.MongoDbIntegration.repository.ProductRepository;
import com.example.mongodbintegra.MongoDbIntegration.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {
    @Autowired
    ProductService productService;

    @Autowired
    ProductRepository productRepository;

    @PostMapping("/saveProduct")
    public String productSave(@RequestBody Products products){
        productService.save(products);
        return "Product data save successfully";
    }

    @GetMapping("/getProduct")
    public List<Products> getProdctList(){
        return productService.getAllProducts();
    }

    @DeleteMapping("/deleteProduct")
    public String deleteProducts(){
        return productService.deleteProducts();
    }

    @GetMapping("/getByNamePrice")
    public Products getByNameAndPrice(@RequestParam String name,@RequestParam double price){
        return productService.getByNameAndPrice(name,price);
    }

    @GetMapping("/productById/{id}")
    public Products getProductById(@PathVariable int id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
    }

    @PutMapping("/{id}/update")
    public Products updateProduct(@PathVariable int id,
                                 @RequestParam String name,
                                 @RequestParam double price) {
        return productService.updateNameAndPrice(id, name, price);
    }

    @GetMapping("/findByName")
    public Products productByName(@RequestParam String name){
        return productService.findByName(name);
    }

    @GetMapping("/findByNameIgnoreCase")
    public Products productByNameIgnoreCase(@RequestParam String name){
        return productService.findByNameEqualIngoreCase(name);
    }

    @GetMapping("/containing")
    public List<Products> findByNameContainingIgnoreCaseCtrl(@RequestParam String keyword){
        return productService.findByNameContainingIgnoreCase(keyword);
    }

    @GetMapping("/prefix")
    public List<Products> findByNameStartingWithCtrl(@RequestParam String prefix){
        return productService.findByNameStartingWithIgnoreCase(prefix);
    }

    @GetMapping("/suffix")
    public List<Products> findByNameEndingWithCtrl(@RequestParam String suffix){
        return productService.findByNameEndingWithIgnoreCase(suffix);
    }
}
