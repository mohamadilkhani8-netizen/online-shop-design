package org.example.gateway;

import java.util.UUID;
import org.example.model.valueobject.Money;
import org.example.repository.TransactionRepository;
import org.example.service.GatewaySimulation;
import org.example.service.PaymentGateway;

/**
 * In-memory simulation of a PaymentGateway for testing both successful (US23)
 * and failed (US24) payment scenarios.
 */
public class InMemoryPaymentGateway implements PaymentGateway, GatewaySimulation {

    private final TransactionRepository transactions;
    private boolean simulateFailure;

    public InMemoryPaymentGateway(TransactionRepository transactions) {
        this.transactions = java.util.Objects.requireNonNull(transactions);
    }

    @Override
    public String charge(UUID orderId, Money amount) {
        if (orderId == null || amount == null) {
            throw new IllegalArgumentException("Order ID and amount are required.");
        }
        if (simulateFailure) {
            return null;
        }
        String gatewayRef = "GW-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        transactions.record(gatewayRef, amount);
        return gatewayRef;
    }

    @Override
    public boolean verifyTransaction(String gatewayRef, Money expectedAmount) {
        if (gatewayRef == null || expectedAmount == null) {
            return false;
        }
        Money recorded = transactions.amountFor(gatewayRef).orElse(null);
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
