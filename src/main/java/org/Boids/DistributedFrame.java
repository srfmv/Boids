package org.Boids;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DistributedFrame extends JFrame {
    private final DistributedPanel panel;
    private final JSlider cohesionSlider;
    private final JSlider separationSlider;
    private final JSlider alignmentSlider;

    private static final int SLIDER_PANEL_HEIGHT = 80; // Estimated height for sliders

    public DistributedFrame(int width, int height, List<Boid> sharedBoids) {
        super("Distributed Boids Simulation");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Set the panel with exact boids drawable area (full width, height minus sliders)
        panel = new DistributedPanel(width, height - SLIDER_PANEL_HEIGHT);
        panel.setBoids(sharedBoids);

        cohesionSlider = createSlider();
        separationSlider = createSlider();
        alignmentSlider = createSlider();

        JPanel sliders = new JPanel(new GridLayout(1, 3));
        sliders.add(labeledPanel("Cohesion", cohesionSlider));
        sliders.add(labeledPanel("Separation", separationSlider));
        sliders.add(labeledPanel("Alignment", alignmentSlider));
        sliders.setPreferredSize(new Dimension(width, SLIDER_PANEL_HEIGHT));

        add(panel, BorderLayout.CENTER);
        add(sliders, BorderLayout.SOUTH);

        // Now set size manually: width = full, height = panel + sliders
        setSize(width, height);
        setResizable(false);
        setLocationRelativeTo(null);
        setVisible(true);

        // Repainting loop ~30 FPS
        new Timer(33, e -> panel.repaint()).start();
    }

    private JSlider createSlider() {
        JSlider slider = new JSlider(0, 100, 50);
        slider.setMajorTickSpacing(25);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        return slider;
    }

    private JPanel labeledPanel(String name, JSlider slider) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(name, JLabel.CENTER), BorderLayout.NORTH);
        panel.add(slider, BorderLayout.CENTER);
        return panel;
    }

    public double getCohesionStrength() {
        return cohesionSlider.getValue() / 100.0;
    }

    public double getSeparationStrength() {
        return separationSlider.getValue() / 100.0;
    }

    public double getAlignmentStrength() {
        return alignmentSlider.getValue() / 100.0;
    }

    public void updateBoids(List<Boid> boids) {
        panel.setBoids(boids);
        panel.repaint();
    }
}
