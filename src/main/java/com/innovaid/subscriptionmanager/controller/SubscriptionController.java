package com.innovaid.subscriptionmanager.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import com.innovaid.subscriptionmanager.model.AssignProductRequest;
import com.innovaid.subscriptionmanager.model.CreateSubscriptionRequest;
import com.innovaid.subscriptionmanager.model.LicenseKeyRequest;
import com.innovaid.subscriptionmanager.model.LinkPaymentRequest;
import com.innovaid.subscriptionmanager.model.ProductStatusType;
import com.innovaid.subscriptionmanager.model.Subscription;
import com.innovaid.subscriptionmanager.model.SubscriptionType;
import com.innovaid.subscriptionmanager.repository.ProductRepository;
import com.innovaid.subscriptionmanager.repository.SubscriptionRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/subscription")
public class SubscriptionController {

    private final SubscriptionRepository subscriptionRepository;
    private final ProductRepository productRepository;

    public SubscriptionController(SubscriptionRepository subscriptionRepository, ProductRepository productRepository){
        this.subscriptionRepository = subscriptionRepository;
        this.productRepository = productRepository;
    }

    @PostMapping("/lookup")
    public Subscription getSubscription(@Valid @RequestBody LicenseKeyRequest licenseKeyRequest){
        try {
            Subscription subscription = subscriptionRepository.getSubscription(licenseKeyRequest.licenseKey());
            return subscription;
        }
        // Catch license_key ikke eksisterer
        catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "License key not found");
        } 
    }
    
    @PostMapping("/is-expired")
    public Boolean isSubscriptionExpired(@Valid @RequestBody LicenseKeyRequest licenseKeyRequest){
        boolean expired;
        try {
            expired = subscriptionRepository.isSubscriptionExpired(licenseKeyRequest.licenseKey());
        }
        catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "License key not found");
        }
        return expired;
    }


    @GetMapping
    public List<Subscription> getSubscriptionsForUser(@RequestParam int userId){
        List<Subscription> subscriptions = subscriptionRepository.getSubscriptionsForUser(userId);
        return subscriptions;
    }

    // @Valid checker om request body's værdier passer ind i CreateSubscriptionRequest recorden. Ellers rejecter den.
    @PostMapping
    public Subscription createSubscription(@Valid @RequestBody CreateSubscriptionRequest subscriptionRequest ){
        // check om subscription request har en udløbsdato og den så er home+ eller pro+
        if (subscriptionRequest.expiresAt() == null && (subscriptionRequest.type() == SubscriptionType.HOME_PLUS || subscriptionRequest.type() == SubscriptionType.PRO_PLUS)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "expiresAt is required for home+ and pro+");
        }
        
        try {
            Subscription subscription = subscriptionRepository.saveSubscription(subscriptionRequest);
            return subscription;
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exist (userId not found)");
        }
    }

    // Product til subscription assigner

    /** 
     * Creates an entry in the subscription_to_product table, linking a serialNumber to a licenseKey.
     * @param assignmentRequest asdadsa
     * 
     */

    @PostMapping("/assign-product")
    public void assignProduct(@Valid @RequestBody AssignProductRequest assignmentRequest){
        // Check om subscription er udløbet
        boolean expired;
        try {
            expired = subscriptionRepository.isSubscriptionExpired(assignmentRequest.licenseKey());
        }
        catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Could not find the license key in database");
        }
        if (expired == true){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The subscription belonging to this license key is expired");
        }

        // Check om license key og serial number allerede er linked
        if (subscriptionRepository.isLicenseKeyAndSerialNumberLinked(assignmentRequest.licenseKey(), assignmentRequest.serialNumber()) == true){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This license key and serial number are already linked");
        }

        // Check om serial number allerede er linked
        if (subscriptionRepository.isSerialNumberLinked(assignmentRequest.serialNumber()) == true){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This serial number is already linked to a license");
        }

        // Check om license key har for mange linked
        if (!subscriptionRepository.isSubscriptionUnderMaxDevices(assignmentRequest.licenseKey())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This license key has too many active devices linked");
        }

        try {
            subscriptionRepository.assignProduct(assignmentRequest.licenseKey(), assignmentRequest.serialNumber());
            productRepository.updateProductStatus(assignmentRequest.serialNumber(), ProductStatusType.ACTIVE);
        }

        // Håndterer det meget usandsynlige edge case af to assignments af de samme produkt og licens key bliver sendt på præcis samme tid.
        catch (DuplicateKeyException e){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This license key and serial number are already linked");
        }

        catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Could not find the serial number in database");
        }
    }

    @PostMapping("/link-payment")
    public Subscription linkPayment(@Valid @RequestBody LinkPaymentRequest linkPaymentRequest){

        try {
            Subscription subscription = subscriptionRepository.linkPayment(linkPaymentRequest.paymentProvider().toLowerCase(), linkPaymentRequest.externalPaymentReference(), linkPaymentRequest.licenseKey());
            return subscription;
        }
        catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "License key does not exist");
        }
    }
}
