package com.innovaid.subscriptionmanager.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SubscriptionTypeTest {

    @Test 
    void type_validValue() {
        assertEquals(SubscriptionType.PRO_PLUS, SubscriptionType.getTypeFromString("pro+"));
    }

    @Test 
    void type_invalidValue() {
        assertThrows(IllegalArgumentException.class, () -> SubscriptionType.getTypeFromString("gold+"));
    }

}
