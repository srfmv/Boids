package org.Boids;

import java.util.ArrayList;
import java.util.List;

public class Simulation {
    private List<Boid> boids;
    private double speedMultiplier;
    private int frameWidth;
    private int frameHeight;

    public Simulation(int numBoids, double speedMultiplier, int frameWidth, int frameHeight) {
        this.speedMultiplier = speedMultiplier;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;

        this.boids = new ArrayList<>();
        for (int i = 0; i < numBoids; i++) {
            Boid boid = new Boid(Math.random() * frameWidth, Math.random() * frameHeight);
            boid.setSpeedMultiplier(speedMultiplier); // Pass speed multiplier to each boid
            boid.setPanelBounds(frameWidth, frameHeight);
            boids.add(boid);
        }
    }

    public void updateBoids(double cohesionStrength, double separationStrength, double alignmentStrength) {
        for (Boid boid : boids) {
            boid.update(boids, cohesionStrength, separationStrength, alignmentStrength);
        }
    }

    public List<Boid> getBoids() {
        return boids;
    }
}
