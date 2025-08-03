package org.Boids;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MainFrame extends JFrame {
    private final Panel panel;
    private final JSlider cohesionSlider;
    private final JSlider separationSlider;
    private final JSlider alignmentSlider;
    private final Simulation simulation;

    public MainFrame() {
        super("Boids Simulation");

        // Prompt user for input
        int frameWidth = promptForInt("Enter window width:", 800);
        int frameHeight = promptForInt("Enter window height:", 600);
        int numBoids = promptForInt("Enter number of boids:", 50);
        double speedMultiplier = promptForDouble("Enter speed multiplier (e.g., 1.0):", 1.0);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        simulation = new Simulation(numBoids, speedMultiplier, frameWidth, frameHeight);

        panel = new Panel(frameWidth, frameHeight);
        panel.setSimulation(simulation);
        add(panel, BorderLayout.CENTER);

        JPanel slidersPanel = new JPanel(new GridLayout(3, 2, 10, 5));
        slidersPanel.setBorder(BorderFactory.createTitledBorder("Flocking Parameters"));

        cohesionSlider = createSlider(0, 100, 50, "Cohesion");
        separationSlider = createSlider(0, 100, 50, "Separation");
        alignmentSlider = createSlider(0, 100, 50, "Alignment");

        slidersPanel.add(new JLabel("Cohesion:"));
        slidersPanel.add(cohesionSlider);
        slidersPanel.add(new JLabel("Separation:"));
        slidersPanel.add(separationSlider);
        slidersPanel.add(new JLabel("Alignment:"));
        slidersPanel.add(alignmentSlider);

        add(slidersPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        Timer timer = new Timer(30, (ActionEvent e) -> {
            double cohesion = cohesionSlider.getValue() / 100.0;
            double separation = separationSlider.getValue() / 100.0;
            double alignment = alignmentSlider.getValue() / 100.0;

            panel.updateBoids(cohesion, separation, alignment);
        });
        timer.start();
    }

    private int promptForInt(String message, int defaultValue) {
        while (true) {
            String input = JOptionPane.showInputDialog(this, message, defaultValue);
            try {
                return Integer.parseInt(input);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number.");
            }
        }
    }

    private double promptForDouble(String message, double defaultValue) {
        while (true) {
            String input = JOptionPane.showInputDialog(this, message, defaultValue);
            try {
                return Double.parseDouble(input);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number.");
            }
        }
    }

    private JSlider createSlider(int min, int max, int value, String tooltip) {
        JSlider slider = new JSlider(JSlider.HORIZONTAL, min, max, value);
        slider.setToolTipText(tooltip);
        return slider;
    }
}
