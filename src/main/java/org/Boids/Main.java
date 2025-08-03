package org.Boids;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Allow the user to choose
            int numBoids = getInput("Enter the number of boids:", 200);
            int frameWidth = getInput("Enter the width of the frame:", 800);
            int frameHeight = getInput("Enter the height of the frame:", 600);
            int speedChoice = getSpeedChoice();

            double speedMultiplier = switch (speedChoice) {
                case 1 -> 0.5; // Slow
                case 2 -> 1.0; // Medium
                case 3 -> 1.5; // Fast
                default -> 1.0; // Default to Medium if invalid input
            };

            JFrame frame = new JFrame("Boids Simulation");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Create the panel
            Panel panel = new Panel(frameWidth, frameHeight);

            int timingChoice = JOptionPane.showConfirmDialog(null,
                    "Do you want to measure performance for 1000 iterations?",
                    "Timing Mode",
                    JOptionPane.YES_NO_OPTION);

            if (timingChoice == JOptionPane.YES_OPTION) {
                Simulation testSim = new Simulation(numBoids, speedMultiplier, frameWidth, frameHeight);

                double cohesion = 0.5;
                double separation = 0.5;
                double alignment = 0.5;

                long start = System.currentTimeMillis();
                for (int i = 0; i < 1000; i++) {
                    testSim.updateBoids(cohesion, separation, alignment);
                }
                long end = System.currentTimeMillis();

                System.out.println("Sequential: 1000 iterations took " + (end - start) + " ms");
                System.exit(0); // exit after measuring
            }


            // Create the simulation and pass it to the panel
            Simulation simulation = new Simulation(numBoids, speedMultiplier, frameWidth, frameHeight);
            panel.setSimulation(simulation);

            // Set up the control panel with sliders
            JPanel controlPanel = new JPanel();
            controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));

            // Sliders for controlling cohesion, separation, and alignment
            JSlider cohesionSlider = new JSlider(0, 100, 50);
            cohesionSlider.setPreferredSize(new Dimension(200, 20));
            controlPanel.add(new JLabel("Cohesion"));
            controlPanel.add(cohesionSlider);

            JSlider separationSlider = new JSlider(0, 100, 50);
            separationSlider.setPreferredSize(new Dimension(200, 20));
            controlPanel.add(new JLabel("Separation"));
            controlPanel.add(separationSlider);

            JSlider alignmentSlider = new JSlider(0, 100, 50);
            alignmentSlider.setPreferredSize(new Dimension(200, 20));
            controlPanel.add(new JLabel("Alignment"));
            controlPanel.add(alignmentSlider);

            frame.add(panel, BorderLayout.CENTER);
            frame.add(controlPanel, BorderLayout.SOUTH);
            frame.setSize(frameWidth, frameHeight);
            frame.setVisible(true);
            frame.setResizable(false);

            // Run the simulation
            Timer timer = new Timer(16, e -> {
                double cohesionStrength = cohesionSlider.getValue() / 100.0;
                double separationStrength = separationSlider.getValue() / 100.0;
                double alignmentStrength = alignmentSlider.getValue() / 100.0;
                panel.updateBoids(cohesionStrength, separationStrength, alignmentStrength);
            });
            timer.start();
        });
    }

    private static int getInput(String message, int defaultValue) {
        String input = JOptionPane.showInputDialog(null, message, "Input", JOptionPane.QUESTION_MESSAGE);
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException | NullPointerException e) {
            return defaultValue; // Use default if input is invalid or canceled
        }
    }

    private static int getSpeedChoice() {
        String input = JOptionPane.showInputDialog(
                null,
                "Choose simulation speed:\n1: Slow\n2: Medium\n3: Fast",
                "Speed Selection",
                JOptionPane.QUESTION_MESSAGE
        );
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException | NullPointerException e) {
            return 2; // Default to Medium if input is invalid or canceled
        }
    }
}
