package org.Boids;

import java.util.List;

// Makes ParallelSimulation compatible with Panel (which expects Simulation interface)
public class SimulationAdapter extends Simulation {
    private final ParallelSimulation parallelSim;

    public SimulationAdapter(ParallelSimulation sim) {
        super(0, 1.0, 0, 0); // Dummy values
        this.parallelSim = sim;
    }

    @Override
    public void updateBoids(double c, double s, double a) {
        parallelSim.updateBoids(c, s, a);
    }

    @Override
    public List<Boid> getBoids() {
        return parallelSim.getBoids();
    }
}
