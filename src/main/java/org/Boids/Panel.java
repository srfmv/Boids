package org.Boids;

import javax.swing.*;
import java.awt.*;

public class Panel extends JPanel {
    private Simulation simulation;

    public Panel(int width, int height) {
        setPreferredSize(new Dimension(width, height)); // Panel size set dynamically
    }

    public void setSimulation(Simulation simulation) {
        this.simulation = simulation;
    }

    public void updateBoids(double cohesionStrength, double separationStrength, double alignmentStrength) {
        if (simulation != null) {
            simulation.updateBoids(cohesionStrength, separationStrength, alignmentStrength);
            repaint(); // Re-render the panel
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (simulation != null && simulation.getBoids() != null) {
            for (Boid boid : simulation.getBoids()) {
                boid.draw((Graphics2D) g); // Draw each boid
            }
        } else {
            System.out.println("No boids to render");
        }
    }
}
