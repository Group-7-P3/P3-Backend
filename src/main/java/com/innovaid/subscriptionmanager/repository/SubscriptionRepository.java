package com.innovaid.subscriptionmanager.repository;

import com.innovaid.subscriptionmanager.model.CreateSubscriptionRequest;
import com.innovaid.subscriptionmanager.model.Subscription;
import com.innovaid.subscriptionmanager.model.SubscriptionType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;


@Repository 
public class SubscriptionRepository {

    // Har ingen fucking ide hvad det her gør, men jdbc kræver at det er der
    private final JdbcTemplate jdbcTemplate;

    public SubscriptionRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    // Custom Row-til-object mapper
    // Laver et subscription object og putter alle elementerne fra row'et ind i objektet.
    private Subscription subscriptionRowMapper (ResultSet rs, int rowNum) throws SQLException {
        Subscription subscription = new Subscription();
        subscription.setId(rs.getInt("id"));
        subscription.setLicenseKey(rs.getString("license_key"));
        subscription.setUserId(rs.getInt("end_user_id"));
        subscription.setType(SubscriptionType.getTypeFromString(rs.getString("type")));
        subscription.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        subscription.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        subscription.setExpiresAt(rs.getObject("expires_at", LocalDate.class));
        subscription.setCustomerId(rs.getInt("customer_id"));
        subscription.setAutoRenew(rs.getBoolean("auto_renew"));
        subscription.setPaymentProvider(rs.getString("payment_provider"));
        subscription.setExternalPaymentReference(rs.getString("external_payment_reference"));
        subscription.setArchived(rs.getBoolean("archived"));
        return subscription;
    }

    public Subscription saveSubscription(CreateSubscriptionRequest subscriptionRequest){
        Subscription subscription = jdbcTemplate.queryForObject(
            "INSERT INTO subscription (end_user_id, type, expires_at, customer_id, \"auto_renew\") " +
            "VALUES (?, ?::subscription_type, ?, ?, ?) RETURNING *",
            this::subscriptionRowMapper,
            subscriptionRequest.userId(),
            subscriptionRequest.type().getDbTypeValue(),
            subscriptionRequest.expiresAt(),
            subscriptionRequest.customerId(),
            subscriptionRequest.autoRenew()
        );
        return subscription;
    }

    public void assignProduct(String licenseKey, int serialNumber){
        jdbcTemplate.update(
            "INSERT INTO subscription_to_product (license_key, serial_number) VALUES (?, ?)",
            licenseKey,
            serialNumber
        );
    }

    public Subscription linkPayment(String paymentProvider, String externalPaymentReference, String licenseKey){
        Subscription subscription = jdbcTemplate.queryForObject(
            "UPDATE subscription SET payment_provider = ?, external_payment_reference = ? WHERE license_key = ? RETURNING *",
            this::subscriptionRowMapper,
            paymentProvider,
            externalPaymentReference,
            licenseKey
        );
        return subscription;
    }

    public boolean isSerialNumberLinked(int serialNumber){
        boolean exists = jdbcTemplate.queryForObject(
            "SELECT EXISTS (SELECT 1 FROM subscription_to_product WHERE serial_number = ?)",
            Boolean.class,
            serialNumber);
        return exists;
    }

    public boolean isLicenseKeyAndSerialNumberLinked(String licenseKey, int serialNumber){
        boolean exists = jdbcTemplate.queryForObject(
            "SELECT EXISTS (SELECT 1 FROM subscription_to_product WHERE license_key = ? AND serial_number = ?)",
            Boolean.class,
            licenseKey,
            serialNumber);
        return exists;
    }

    public Subscription getSubscription(String licenseKey){
        Subscription subscription = 
        jdbcTemplate.queryForObject(
            "SELECT * FROM subscription WHERE license_key = ?",
            this::subscriptionRowMapper,
            licenseKey
        );
        return subscription;
    }

    public Boolean isSubscriptionExpired(String licenseKey){
        Subscription subscription = getSubscription(licenseKey);
        boolean expired;
        if (subscription.getExpiresAt() == null){
            return false;
        }
        if (LocalDate.now(ZoneId.of("Europe/Copenhagen")).isAfter(subscription.getExpiresAt())){
            expired = true;
        }
        else {
            expired = false;
        }
        return expired; 
    }

    public boolean isSubscriptionUnderMaxDevices(String licenseKey){
        Subscription subscription = getSubscription(licenseKey);
        boolean under = false;

        int count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM subscription_to_product " +
            "JOIN product ON subscription_to_product.serial_number = product.serial_number " +
            "WHERE subscription_to_product.license_key = ? AND product.status='active'",
            Integer.class,
            licenseKey
        );

        if (count < subscription.getType().getMaxDevices()){
            under = true;
        }

        return under;
    }

    // Looper over alle subscriptions på en userId og samler dem i en liste.
    public List<Subscription> getSubscriptionsForUser(int userId){
        List<Subscription> subscriptions = 
        jdbcTemplate.query(
            "SELECT * FROM subscription WHERE end_user_id = ?", 
            this::subscriptionRowMapper,
            userId
        );
        return subscriptions;
    }

}