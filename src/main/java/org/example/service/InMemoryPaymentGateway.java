package org.example.service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.example.model.valueobject.Money;

/**
 * In-memory simulation of a PaymentGateway for testing both successful (US23)
 * and failed (US24) payment scenarios.
 */
public class InMemoryPaymentGateway implements PaymentGateway, GatewaySimulation {

    private final Map<String, Money> successfulTransactions = new HashMap<>();
    private boolean simulateFailure = false;

    @Override
    public String charge(UUID orderId, Money amount) {
        if (orderId == null || amount == null) {
            throw new IllegalArgumentException("Order ID and amount are required.");
        }
        if (simulateFailure) {
            return null;
        }
        String gatewayRef = "GW-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        successfulTransactions.put(gatewayRef, amount);
        return gatewayRef;
    }

    @Override
    public boolean verifyTransaction(String gatewayRef, Money expectedAmount) {
        if (gatewayRef == null || expectedAmount == null) {
            return false;
        }
        Money recorded = successfulTransactions.get(gatewayRef);
        return recorded != null && recorded.equals(expectedAmount);
    }

    @Override
    public void setSimulateFailure(boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
    }

    @Override
    public boolean isSimulateFailure() {
        return simulateFailure;
    }
}
