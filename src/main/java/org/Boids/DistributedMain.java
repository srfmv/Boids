package org.Boids;

import mpi.*;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class DistributedMain {
    private static volatile List<Boid> guiBoids = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        MPI.Init(args);

        int rank = MPI.COMM_WORLD.Rank();
        int size = MPI.COMM_WORLD.Size();

        int numBoids = 0;
        final int[] frameWidth = new int[1];
        final int[] frameHeight = new int[1];
        double speedMultiplier = 1.0;

        if (rank == 0) {
            numBoids = getInput("Enter the number of boids:", 200);
            frameWidth[0] = getInput("Enter the frame width:", 800);
            frameHeight[0] = getInput("Enter the frame height:", 600);
            int speedChoice = getSpeedChoice();
            speedMultiplier = switch (speedChoice) {
                case 1 -> 0.5;
                case 2 -> 1.0;
                case 3 -> 1.5;
                default -> 1.0;
            };
        }

        // Broadcast values
        int[] sharedInts = new int[]{numBoids, frameWidth[0], frameHeight[0]};
        double[] sharedDoubles = new double[]{speedMultiplier};

        MPI.COMM_WORLD.Bcast(sharedInts, 0, 3, MPI.INT, 0);
        MPI.COMM_WORLD.Bcast(sharedDoubles, 0, 1, MPI.DOUBLE, 0);

        numBoids = sharedInts[0];
        frameWidth[0] = sharedInts[1];
        frameHeight[0] = sharedInts[2];
        speedMultiplier = sharedDoubles[0];

        if (rank == 0) {
            int timingChoice = JOptionPane.showConfirmDialog(null,
                    "Do you want to measure performance for 1000 iterations?",
                    "Timing Mode",
                    JOptionPane.YES_NO_OPTION);

            if (timingChoice == JOptionPane.YES_OPTION) {
                Simulation testSim = new Simulation(numBoids, speedMultiplier, frameWidth[0], frameHeight[0]);

                double cohesion = 0.5;
                double separation = 0.5;
                double alignment = 0.5;

                long start = System.currentTimeMillis();
                for (int i = 0; i < 1000; i++) {
                    testSim.updateBoids(cohesion, separation, alignment);

                    double[] boidData = Boid.flattenBoids(testSim.getBoids());
                    MPI.COMM_WORLD.Bcast(boidData, 0, boidData.length, MPI.DOUBLE, 0);
                }
                long end = System.currentTimeMillis();

                System.out.println("Distributed: 1000 iterations took " + (end - start) + " ms");
                MPI.Finalize();
                System.exit(0);
            }
        }

        Simulation simulation = new Simulation(numBoids, speedMultiplier, frameWidth[0], frameHeight[0]);
        guiBoids = simulation.getBoids();

        if (rank == 0) {
            DistributedFrame frame = new DistributedFrame(frameWidth[0], frameHeight[0], guiBoids);

            new Thread(() -> {
                while (true) {
                    double cohesion = frame.getCohesionStrength();
                    double separation = frame.getSeparationStrength();
                    double alignment = frame.getAlignmentStrength();

                    simulation.updateBoids(cohesion, separation, alignment);
                    guiBoids = simulation.getBoids();

                    // Broadcast to other processes
                    double[] boidData = Boid.flattenBoids(guiBoids);
                    MPI.COMM_WORLD.Bcast(boidData, 0, boidData.length, MPI.DOUBLE, 0);

                    frame.updateBoids(guiBoids);

                    try {
                        Thread.sleep(33); // ~30 updates per second
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }).start();
        } else {
            int boidSize = numBoids * 4; // FIXED here from 6 to 4
            double[] boidData = new double[boidSize];

            while (true) {
                MPI.COMM_WORLD.Bcast(boidData, 0, boidData.length, MPI.DOUBLE, 0);
                guiBoids = Boid.unflattenBoids(boidData);
            }
        }

        MPI.Finalize();
    }

    private static int getInput(String message, int defaultValue) {
        String input = JOptionPane.showInputDialog(message, defaultValue);
        return input != null ? Integer.parseInt(input) : defaultValue;
    }

    private static int getSpeedChoice() {
        Object[] options = {"Slow", "Normal", "Fast"};
        return JOptionPane.showOptionDialog(null, "Select simulation speed:", "Speed",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[1]) + 1;
    }
}
