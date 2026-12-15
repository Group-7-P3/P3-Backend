package com.innovaid.subscriptionmanager.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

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

import com.innovaid.subscriptionmanager.model.CreateSubscriptionRequest;
import com.innovaid.subscriptionmanager.model.ProductStatusType;
import com.innovaid.subscriptionmanager.model.Subscription;
import com.innovaid.subscriptionmanager.repository.ProductRepository;
import com.innovaid.subscriptionmanager.repository.SubscriptionRepository;

@WebMvcTest(SubscriptionController.class)
@AutoConfigureMockMvc(addFilters = false)
class SubscriptionControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    SubscriptionRepository subscriptionRepository;

    @MockitoBean
    ProductRepository productRepository;

    // Assign-Product test;

    // Skal være der, ellers returnere flere tests 409 når de ikke burde.
    @BeforeEach
    void setUp() {
        when(subscriptionRepository.isSubscriptionUnderMaxDevices("1")).thenReturn(true);
    }

    @Test
    void assignProduct_expired_returns403() throws Exception {
        when(subscriptionRepository.isSubscriptionExpired("1")).thenReturn(true);

        mockMvc.perform(post("/api/subscription/assign-product")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "licenseKey": "1", "serialNumber": 7 }
                    """))
            .andExpect(status().isForbidden())
            .andExpect(status().reason("The subscription belonging to this license key is expired"));
    }

    @Test 
    void assignProduct_licenseKeyNotFound_returns404() throws Exception {
        when(subscriptionRepository.isSubscriptionExpired("1")).thenThrow(new EmptyResultDataAccessException(1));

        mockMvc.perform(post("/api/subscription/assign-product")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1", "serialNumber": 7 }
                """))
        .andExpect(status().isNotFound())
        .andExpect(status().reason("Could not find the license key in database"));
    }

    @Test 
    void assignProduct_licenseKeyAndSerialNumberLinked_returns409() throws Exception {
        when(subscriptionRepository.isLicenseKeyAndSerialNumberLinked("1", 7)).thenReturn(true);

        mockMvc.perform(post("/api/subscription/assign-product")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1", "serialNumber": 7 }
                """))
        .andExpect(status().isConflict())
        .andExpect(status().reason("This license key and serial number are already linked"));
    }

    @Test
    void assignProduct_serialNumberLinked_returns409() throws Exception {
        when(subscriptionRepository.isSerialNumberLinked(7)).thenReturn(true);

        mockMvc.perform(post("/api/subscription/assign-product")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1", "serialNumber": 7 }
                """))
        .andExpect(status().isConflict())
        .andExpect(status().reason("This serial number is already linked to a license"));
    }

    @Test 
    void assignProduct_subscriptionsOverMaxDevices_returns409() throws Exception {
        when(subscriptionRepository.isSubscriptionUnderMaxDevices("1")).thenReturn(false);

        mockMvc.perform(post("/api/subscription/assign-product")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1", "serialNumber": 7 }
                """))
        .andExpect(status().isConflict())
        .andExpect(status().reason("This license key has too many active devices linked"));
    }

    @Test
    void assignProduct_duplicateInsertFail_returns409() throws Exception {
        doThrow(new DuplicateKeyException("duplicate")).when(subscriptionRepository).assignProduct("1", 7);

        mockMvc.perform(post("/api/subscription/assign-product")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1", "serialNumber": 7 }
                """))
        .andExpect(status().isConflict())
        .andExpect(status().reason("This license key and serial number are already linked"));
    }

    @Test 
    void assignProduct_serialNumberNotFound_returns404() throws Exception {
        doThrow(new DataIntegrityViolationException("not found")).when(subscriptionRepository).assignProduct("1", 7);

        mockMvc.perform(post("/api/subscription/assign-product")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1", "serialNumber": 7 }
                """))
        .andExpect(status().isNotFound())
        .andExpect(status().reason("Could not find the serial number in database"));
    }

    @Test 
    void assignProduct_success_returns200() throws Exception {
        mockMvc.perform(post("/api/subscription/assign-product")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1", "serialNumber": 7 }
                """))
        .andExpect(status().isOk());

        verify(subscriptionRepository).assignProduct("1", 7);
        verify(productRepository).updateProductStatus(7, ProductStatusType.ACTIVE);
    }

    @Test
    void assignProduct_missingSerialNumber_returns400() throws Exception {
        mockMvc.perform(post("/api/subscription/assign-product")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1" }
                """))
        .andExpect(status().isBadRequest());
    }

    @Test 
    void assignProduct_missingLicenseKey_returns400() throws Exception {
        mockMvc.perform(post("/api/subscription/assign-product")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "serialNumber": 7 }
                """))
        .andExpect(status().isBadRequest());
    }

    // Link-payment test;

    @Test 
    void linkPayment_success_returns200() throws Exception {

        mockMvc.perform(post("/api/subscription/link-payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1", "paymentProvider": "Stripe", "externalPaymentReference": "user123" }
                """))
            .andExpect(status().isOk());

        verify(subscriptionRepository).linkPayment("stripe", "user123", "1");
    }

    @Test 
    void linkPayment_licenseKeyNotFound_returns404() throws Exception {
        when(subscriptionRepository.linkPayment("stripe", "user123", "1")).thenThrow(new EmptyResultDataAccessException(1));

        mockMvc.perform(post("/api/subscription/link-payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1", "paymentProvider": "Stripe", "externalPaymentReference": "user123" }
                """))
            .andExpect(status().isNotFound())
            .andExpect(status().reason("License key does not exist"));
    }

    @Test 
    void linkPayment_missingLicenseKey_returns400() throws Exception {
        mockMvc.perform(post("/api/subscription/link-payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "paymentProvider": "Stripe", "externalPaymentReference": "user123" }
                """))
            .andExpect(status().isBadRequest());
    }

    @Test 
    void linkPayment_missingPaymentProvider_returns400() throws Exception {
        mockMvc.perform(post("/api/subscription/link-payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1", "externalPaymentReference": "user123" }
                """))
            .andExpect(status().isBadRequest());
    }

    @Test 
    void linkPayment_missingExternalPaymentReference_returns400() throws Exception {
        mockMvc.perform(post("/api/subscription/link-payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1", "paymentProvider": "Stripe" }
                """))
            .andExpect(status().isBadRequest());
    }

    // POST subscription lookup

    @Test
    void lookup_returns200() throws Exception {
        Subscription sub = new Subscription();
        sub.setLicenseKey("1");
        when(subscriptionRepository.getSubscription("1")).thenReturn(sub);

        mockMvc.perform(post("/api/subscription/lookup")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1" }
                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.licenseKey").value("1"));
    }

    @Test
    void lookup_licenseKeyNotFound_returns404() throws Exception {
        when(subscriptionRepository.getSubscription("1")).thenThrow(new EmptyResultDataAccessException(1));

        mockMvc.perform(post("/api/subscription/lookup")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1" }
                """))
            .andExpect(status().isNotFound());
    }

    @Test
    void lookup_missingLicenseKey_returns400() throws Exception {
        mockMvc.perform(post("/api/subscription/lookup")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { }
                """))
            .andExpect(status().isBadRequest());
    }

    // POST subscription is-expired

    @Test
    void isExpired_returns200() throws Exception {
        when(subscriptionRepository.isSubscriptionExpired("1")).thenReturn(true);

        mockMvc.perform(post("/api/subscription/is-expired")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1" }
                """))
            .andExpect(status().isOk())
            .andExpect(content().string("true"));
    }

    @Test
    void isExpired_licenseKeyNotFound_returns404() throws Exception {
        when(subscriptionRepository.isSubscriptionExpired("1")).thenThrow(new EmptyResultDataAccessException(1));

        mockMvc.perform(post("/api/subscription/is-expired")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "licenseKey": "1" }
                """))
            .andExpect(status().isNotFound());
    }

    // GET susbcription list test;

    @Test
    void getSubscription_list_returns200() throws Exception {
        Subscription sub1 = new Subscription();
        sub1.setUserId(1);

        Subscription sub2 = new Subscription();
        sub2.setUserId(1);

        when(subscriptionRepository.getSubscriptionsForUser(1)).thenReturn(List.of(sub1, sub2));

        mockMvc.perform(get("/api/subscription").param("userId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test 
    void getSubscription_list_returns400() throws Exception {
        mockMvc.perform(get("/api/subscription"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(subscriptionRepository);
    }
    
    // POST subscription (create)

    @Test
    void createSubscription_returns200() throws Exception {
        Subscription sub = new Subscription();
        sub.setLicenseKey("1");
        when(subscriptionRepository.saveSubscription(any(CreateSubscriptionRequest.class))).thenReturn(sub);

        mockMvc.perform(post("/api/subscription")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "userId": 1, "type": "pro+", "expiresAt": "2099-01-01", "customerId": 1, "autoRenew": false }
                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.licenseKey").value("1"));
    }

    @Test
    void createSubscription_userNotFound_returns404() throws Exception {
        when(subscriptionRepository.saveSubscription(any(CreateSubscriptionRequest.class)))
            .thenThrow(new DataIntegrityViolationException("fk"));

        mockMvc.perform(post("/api/subscription")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "userId": 999, "type": "pro+", "expiresAt": "2099-01-01", "customerId": 1, "autoRenew": false }
                """))
            .andExpect(status().isNotFound())
            .andExpect(status().reason("User does not exist (userId not found)"));
    }

    @Test
    void createSubscription_invalidType_returns400() throws Exception {
        mockMvc.perform(post("/api/subscription")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "userId": 1, "type": "gold", "expiresAt": "2099-01-01", "customerId": 1, "autoRenew": false }
                """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(subscriptionRepository);
    }

    @Test
    void createSubscription_expiresInPast_returns400() throws Exception {
        mockMvc.perform(post("/api/subscription")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "userId": 1, "type": "pro+", "expiresAt": "2020-01-01", "customerId": 1, "autoRenew": false }
                """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(subscriptionRepository);
    }

    @Test
    void createSubscription_missingUserId_returns400() throws Exception {
        mockMvc.perform(post("/api/subscription")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "type": "pro+", "expiresAt": "2099-01-01", "customerId": 1, "autoRenew": false }
                """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(subscriptionRepository);
    }

    @Test
    void createSubscription_plusWithoutExpiresAt_returns400() throws Exception {
        mockMvc.perform(post("/api/subscription")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "userId": 1, "type": "pro+", "customerId": 1, "autoRenew": false }
                """))
            .andExpect(status().isBadRequest())
            .andExpect(status().reason("expiresAt is required for home+ and pro+"));

        verifyNoInteractions(subscriptionRepository);
    }



















}