package org.Boids;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DistributedPanel extends JPanel {
    private List<Boid> boids;

    public DistributedPanel(int width, int height) {
        setPreferredSize(new Dimension(width, height)); // Use the adjusted height
        boids = List.of();
    }

    public synchronized void setBoids(List<Boid> boids) {
        this.boids = boids;
    }

    @Override
    protected synchronized void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (boids != null) {
            Graphics2D g2d = (Graphics2D) g;
            for (Boid b : boids) {
                b.draw(g2d);
            }
        }
    }
}
