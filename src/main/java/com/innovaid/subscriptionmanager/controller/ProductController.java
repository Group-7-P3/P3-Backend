package com.innovaid.subscriptionmanager.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.innovaid.subscriptionmanager.model.Product;
import com.innovaid.subscriptionmanager.model.ProductStatusType;
import com.innovaid.subscriptionmanager.repository.ProductRepository;

import java.lang.module.ResolutionException;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@RestController 
@RequestMapping("/api/product")
public class ProductController {
    
    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    @PostMapping
    public Product createProduct(){
        Product product = productRepository.createProduct();
        return product;
    }

    @GetMapping("/{serialNumber}")
    public Product getProduct(@PathVariable int serialNumber){

        try {
            Product product = productRepository.getProduct(serialNumber);
            return product;
        }
        catch (EmptyResultDataAccessException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "The serial number does not exist");
        }
    }

    @PostMapping("/{serialNumber}/updateStatus")
    public void updateProductStatus(@PathVariable int serialNumber, @RequestParam ProductStatusType status){
        int updatedRows = productRepository.updateProductStatus(serialNumber, status);
        if (updatedRows == 0){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "The serial number does not exist (no status was updated)");
        }
    }

}
