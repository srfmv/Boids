package org.Boids;

import javax.swing.*;
import java.awt.*;

public class ParallelMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            int numBoids = getInput("Enter the number of boids:", 200);
            int frameWidth = getInput("Enter the width of the frame:", 800);
            int frameHeight = getInput("Enter the height of the frame:", 600);
            int speedChoice = getSpeedChoice();

            double speedMultiplier = switch (speedChoice) {
                case 1 -> 0.5;
                case 2 -> 1.0;
                case 3 -> 1.5;
                default -> 1.0;
            };

            int timingChoice = JOptionPane.showConfirmDialog(null,
                    "Do you want to measure performance for 1000 iterations?",
                    "Timing Mode",
                    JOptionPane.YES_NO_OPTION);

            if (timingChoice == JOptionPane.YES_OPTION) {
                ParallelSimulation sim = new ParallelSimulation(numBoids, speedMultiplier, frameWidth, frameHeight);

                double cohesion = 0.5;
                double separation = 0.5;
                double alignment = 0.5;

                long start = System.currentTimeMillis();
                for (int i = 0; i < 1000; i++) {
                    sim.updateBoids(cohesion, separation, alignment);
                }
                long end = System.currentTimeMillis();

                System.out.println("Parallel: 1000 iterations took " + (end - start) + " ms");
                System.exit(0);
            }

            JFrame frame = new JFrame("Parallel Boids Simulation");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Panel (reuse normal one)
            Panel panel = new Panel(frameWidth, frameHeight);
            ParallelSimulation simulation = new ParallelSimulation(numBoids, speedMultiplier, frameWidth, frameHeight);
            panel.setSimulation(new SimulationAdapter(simulation));  // Adapter used here

            // Sliders
            JPanel controlPanel = new JPanel();
            controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));

            JSlider cohesionSlider = new JSlider(0, 100, 50);
            controlPanel.add(new JLabel("Cohesion"));
            controlPanel.add(cohesionSlider);

            JSlider separationSlider = new JSlider(0, 100, 50);
            controlPanel.add(new JLabel("Separation"));
            controlPanel.add(separationSlider);

            JSlider alignmentSlider = new JSlider(0, 100, 50);
            controlPanel.add(new JLabel("Alignment"));
            controlPanel.add(alignmentSlider);

            frame.add(panel, BorderLayout.CENTER);
            frame.add(controlPanel, BorderLayout.SOUTH);
            frame.setSize(frameWidth, frameHeight);
            frame.setVisible(true);
            frame.setResizable(false);

            Timer timer = new Timer(16, e -> {
                double cohesion = cohesionSlider.getValue() / 100.0;
                double separation = separationSlider.getValue() / 100.0;
                double alignment = alignmentSlider.getValue() / 100.0;

                simulation.updateBoids(cohesion, separation, alignment);
                panel.repaint();
            });
            timer.start();
        });
    }

    private static int getInput(String message, int defaultValue) {
        String input = JOptionPane.showInputDialog(null, message, "Input", JOptionPane.QUESTION_MESSAGE);
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException | NullPointerException e) {
            return defaultValue;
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
            return 2;
        }
    }
}
