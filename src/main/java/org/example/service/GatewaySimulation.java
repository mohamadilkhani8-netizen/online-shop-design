package org.example.service;

/** Controls the interactive demo without exposing payment operations to the CLI. */
public interface GatewaySimulation {
    boolean isSimulateFailure();

    void setSimulateFailure(boolean simulateFailure);
}
