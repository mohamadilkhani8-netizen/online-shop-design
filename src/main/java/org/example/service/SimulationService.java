package org.example.service;

/** Keeps the CLI independent of the demo gateway implementation. */
public final class SimulationService {
    private final GatewaySimulation simulation;

    public SimulationService(GatewaySimulation simulation) {
        this.simulation = java.util.Objects.requireNonNull(simulation);
    }

    public boolean isSimulateFailure() {
        return simulation.isSimulateFailure();
    }

    public void toggleFailure() {
        simulation.setSimulateFailure(!simulation.isSimulateFailure());
    }
}
