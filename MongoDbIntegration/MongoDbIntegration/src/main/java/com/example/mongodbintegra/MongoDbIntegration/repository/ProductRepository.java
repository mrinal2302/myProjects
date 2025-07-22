package com.example.mongodbintegra.MongoDbIntegration.repository;

import com.example.mongodbintegra.MongoDbIntegration.model.Products;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends MongoRepository<Products,Integer> {

   // @Query("{'name': ?0,'price': ?1 }")
    Products getProductsDetailsByNameAndPrice(String name, double price);

    // Automatically generates SQL: SELECT * FROM product WHERE name = ?
    Optional<Products> findByName(String name);

    Optional<Products> findByNameIgnoreCase(String name);

    List<Products> findByNameContainingIgnoreCase(String keyword);

 List<Products> findByNameStartingWithIgnoreCase(String prefix);

 List<Products> findByNameEndingWithIgnoreCase(String suffix);

}
