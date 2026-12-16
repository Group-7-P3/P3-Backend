package com.innovaid.subscriptionmanager.repository;

import com.innovaid.subscriptionmanager.model.Product;
import com.innovaid.subscriptionmanager.model.ProductStatusType;

import java.sql.ResultSet;
import java.time.OffsetDateTime;
import java.sql.SQLException;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;




@Repository 
public class ProductRepository {
    
    
    private final JdbcTemplate jdbcTemplate;

    public ProductRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    private Product productRowMapper(ResultSet rs, int rowNum) throws SQLException {
        Product product = new Product();
        product.setSerialNumber(rs.getInt("serial_number"));
        product.setStatusType(ProductStatusType.getTypeFromString(rs.getString("status")));
        product.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        product.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        product.setArchived(rs.getBoolean("archived"));
        return product;
    }

    public Product createProduct(int serialNumber){
        Product product = jdbcTemplate.queryForObject(
            "INSERT INTO product (serial_number) VALUES (?) RETURNING *",
            this::productRowMapper,
            serialNumber
        );
        return product;
    }

    public Product getProduct(int serialNumber){
        Product product = 
        jdbcTemplate.queryForObject(
            "SELECT * FROM product WHERE serial_number = ?",
            this::productRowMapper,
            serialNumber
        );
        return product;
    }

    public int updateProductStatus(int serialNumber, ProductStatusType status){
        // jdbcTemplate.update returner mængden af updaterede rækker. Vi forsøger at fange når den opdaterer 0 rækker.
        int updatedRows = jdbcTemplate.update(
            "UPDATE product SET status = ?::product_status, updated_at = now() WHERE serial_number = ?",
            status.getDbProductStatusType(),
            serialNumber
        );
        return updatedRows;
    }
}
