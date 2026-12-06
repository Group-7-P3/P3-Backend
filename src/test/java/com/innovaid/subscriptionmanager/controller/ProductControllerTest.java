package com.innovaid.subscriptionmanager.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.internal.matchers.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.innovaid.subscriptionmanager.model.Product;
import com.innovaid.subscriptionmanager.model.ProductStatusType;
import com.innovaid.subscriptionmanager.repository.ProductRepository;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ProductControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProductRepository productRepository;

    // Get product test;
    
    @Test 
    void getProduct_returns200() throws Exception {
        Product prod = new Product();
        prod.setSerialNumber(1);

        when(productRepository.getProduct(1)).thenReturn(prod);

        mockMvc.perform(get("/api/product/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.serialNumber").value(1));
    }

    @Test 
    void getProduct_returns404() throws Exception {
        when(productRepository.getProduct(1)).thenThrow(new EmptyResultDataAccessException(1));

        mockMvc.perform(get("/api/product/1"))
            .andExpect(status().isNotFound());
    }

    // Update-status test;

    @Test 
    void updateStatus_returns200() throws Exception {
        when(productRepository.updateProductStatus(1, ProductStatusType.ARCHIVED)).thenReturn(1);

        mockMvc.perform(post("/api/product/update-status")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"serialNumber": 1, "status": "archived" }
                """))
            .andExpect(status().isOk());
    }

    @Test 
    void updateStatus_returns404() throws Exception {
        when(productRepository.updateProductStatus(1, ProductStatusType.ARCHIVED)).thenReturn(0);

        mockMvc.perform(post("/api/product/update-status")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "serialNumber": 1, "status": "archived" }
                """))
            .andExpect(status().isNotFound());
    }

    // Create product test;

    @Test
    void createProduct_returns200() throws Exception {
        mockMvc.perform(post("/api/product")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "serialNumber": 1 }
            """))
            .andExpect(status().isOk());
    }
    
    @Test 
    void createProduct_returns409() throws Exception {
        when(productRepository.createProduct(1)).thenThrow(new DuplicateKeyException("duplicate"));

        mockMvc.perform(post("/api/product")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "serialNumber": 1 }
            """))
            .andExpect(status().isConflict());
    }

}
