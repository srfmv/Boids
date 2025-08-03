package org.Boids;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ParallelSimulation {
    private final List<Boid> boids;
    private final int numThreads;
    private final ExecutorService executor;

    public ParallelSimulation(int numBoids, double speedMultiplier, int frameWidth, int frameHeight) {
        this.numThreads = Runtime.getRuntime().availableProcessors();
        this.executor = Executors.newFixedThreadPool(numThreads);
        this.boids = new ArrayList<>();

        for (int i = 0; i < numBoids; i++) {
            Boid boid = new Boid(Math.random() * frameWidth, Math.random() * frameHeight);
            boid.setSpeedMultiplier(speedMultiplier);
            boid.setPanelBounds(frameWidth, frameHeight);
            boids.add(boid);
        }
    }

    public void updateBoids(double cohesionStrength, double separationStrength, double alignmentStrength) {
        int chunkSize = (int) Math.ceil(boids.size() / (double) numThreads);
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int i = 0; i < boids.size(); i += chunkSize) {
            int start = i;
            int end = Math.min(i + chunkSize, boids.size());

            tasks.add(() -> {
                for (int j = start; j < end; j++) {
                    Boid boid = boids.get(j);
                    boid.update(boids, cohesionStrength, separationStrength, alignmentStrength);
                }
                return null;
            });
        }

        try {
            executor.invokeAll(tasks);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public List<Boid> getBoids() {
        return boids;
    }

    public void shutdown() {
        executor.shutdown();
    }
}
