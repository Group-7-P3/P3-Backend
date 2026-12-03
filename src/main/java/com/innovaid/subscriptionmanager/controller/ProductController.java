package com.innovaid.subscriptionmanager.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.innovaid.subscriptionmanager.model.CreateProductRequest;
import com.innovaid.subscriptionmanager.model.Product;
import com.innovaid.subscriptionmanager.model.ProductStatusType;
import com.innovaid.subscriptionmanager.model.UpdateProductStatusRequest;
import com.innovaid.subscriptionmanager.repository.ProductRepository;

import jakarta.validation.Valid;

import java.lang.module.ResolutionException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController 
@RequestMapping("/api/product")
public class ProductController {
    
    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository){
        this.productRepository = productRepository;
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

    @PostMapping
    public Product createProduct(@Valid @RequestBody CreateProductRequest createProductRequest){
        try {
            Product product = productRepository.createProduct(createProductRequest.serialNumber());
            return product;
        } 
        catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This serial number already exists");
        } 
    }

    @PostMapping("/update-status")
    public void updateProductStatus(@Valid @RequestBody UpdateProductStatusRequest updateProductStatusRequest){
        int updatedRows = productRepository.updateProductStatus(updateProductStatusRequest.serialNumber(), updateProductStatusRequest.status());
        if (updatedRows == 0){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "The serial number does not exist (no status was updated)");
        }
    }
}
