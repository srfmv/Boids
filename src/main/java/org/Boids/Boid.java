package org.Boids;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.List;
import java.util.Random;
import java.util.ArrayList;

public class Boid {
    private Vector position;
    private Vector velocity;
    private Vector acceleration;

    // Base values for speed and force
    private final double baseMaxSpeed = 6.0;
    private final double baseMaxForce = 0.05;

    private double maxSpeed;
    private double maxForce;

    private int panelWidth = 800;
    private int panelHeight = 600;
    private final Random random;

    // size and color exist but unused in your logic - you can keep or remove
    private int size;
    private Color color;

    public Boid(double x, double y) {
        this.position = new Vector(x, y);
        this.velocity = new Vector(Math.random() * 2 - 1, Math.random() * 2 - 1);
        this.acceleration = new Vector(0, 0);
        this.maxSpeed = baseMaxSpeed;
        this.maxForce = baseMaxForce;
        this.random = new Random();
    }

    // Additional constructor for unflattening (position + velocity)
    public Boid(Vector position, Vector velocity) {
        this.position = position;
        this.velocity = velocity;
        this.acceleration = new Vector(0, 0);
        this.maxSpeed = baseMaxSpeed;
        this.maxForce = baseMaxForce;
        this.random = new Random();
    }

    public void update(List<Boid> boids, double cohesionStrength, double separationStrength, double alignmentStrength) {
        Vector cohesion = calculateCohesion(boids);
        Vector separation = calculateSeparation(boids);
        Vector alignment = calculateAlignment(boids);

        Vector cohesionForce = cohesion.multiply(cohesionStrength);
        Vector separationForce = separation.multiply(separationStrength);
        Vector alignmentForce = alignment.multiply(alignmentStrength);

        acceleration.add(cohesionForce);
        acceleration.add(separationForce);
        acceleration.add(alignmentForce);

        velocity.add(acceleration);
        velocity.limit(maxSpeed);

        if (velocity.magnitude() < 0.5) {
            velocity.normalize();
            velocity.multiply(0.5); // Minimum velocity threshold
        }

        position.add(velocity);

        acceleration.multiply(0); // Reset acceleration
        avoidWalls();
    }

    private void avoidWalls() {
        double margin = 40;
        double turnForce = 0.5 + random.nextDouble() * 0.3;

        if (position.getX() < margin) {
            velocity.add(new Vector(turnForce, 0));
        }
        if (position.getX() > panelWidth - margin) {
            velocity.add(new Vector(-turnForce, 0));
        }
        if (position.getY() < margin) {
            velocity.add(new Vector(0, turnForce));
        }

        int visibleHeight = panelHeight - 150;

        if (position.getY() > visibleHeight - margin) {
            velocity.add(new Vector(0, -turnForce));
        }
    }

    private Vector calculateCohesion(List<Boid> boids) {
        Vector steering = new Vector(0, 0);
        int count = 0;
        for (Boid other : boids) {
            if (other != this && position.distanceTo(other.position) < 100) {
                steering.add(other.position);
                count++;
            }
        }
        if (count > 0) {
            steering.multiply(1.0 / count);
            Vector desired = new Vector(steering.getX() - position.getX(), steering.getY() - position.getY());
            desired.normalize();
            desired.multiply(maxSpeed);
            return Vector.limit(desired.subtract(velocity), maxForce);
        }
        return new Vector(0, 0);
    }

    private Vector calculateSeparation(List<Boid> boids) {
        Vector steering = new Vector(0, 0);
        int count = 0;
        for (Boid other : boids) {
            double d = position.distanceTo(other.position);
            if (other != this && d < 25) {
                Vector diff = new Vector(position.getX() - other.position.getX(), position.getY() - other.position.getY());
                diff.normalize();
                diff.divide(d);
                steering.add(diff);
                count++;
            }
        }
        if (count > 0) {
            steering.multiply(1.0 / count);
            steering.normalize();
            steering.multiply(maxSpeed);
            return Vector.limit(steering.subtract(velocity), maxForce);
        }
        return new Vector(0, 0);
    }

    private Vector calculateAlignment(List<Boid> boids) {
        Vector steering = new Vector(0, 0);
        int count = 0;
        for (Boid other : boids) {
            if (other != this && position.distanceTo(other.position) < 100) {
                steering.add(other.velocity);
                count++;
            }
        }
        if (count > 0) {
            steering.multiply(1.0 / count);
            steering.normalize();
            steering.multiply(maxSpeed);
            return Vector.limit(steering.subtract(velocity), maxForce);
        }
        return new Vector(0, 0);
    }

    public void draw(Graphics2D g) {
        g.setColor(Color.RED);
        int size = 4;

        AffineTransform oldTransform = g.getTransform();

        g.translate(position.getX(), position.getY());

        double angle = Math.atan2(velocity.getY(), velocity.getX());
        g.rotate(angle);

        int[] xPoints = {-size, size, 0};
        int[] yPoints = {size, size, -size};
        g.fillPolygon(xPoints, yPoints, 3);

        g.setTransform(oldTransform);
    }

    public Vector getPosition() {
        return position;
    }

    public Vector getVelocity() {
        return velocity;
    }

    // Safer: set absolute values instead of multiplying repeatedly
    public void setSpeedMultiplier(double speedMultiplier) {
        maxSpeed = baseMaxSpeed * speedMultiplier;
        maxForce = baseMaxForce * speedMultiplier;
    }

    public void setPanelBounds(int width, int height) {
        this.panelWidth = width;
        this.panelHeight = height;
    }

    // Remove if unused or keep if you want to add visuals later
    public int getSize() {
        return size;
    }

    public Color getColor() {
        return color;
    }

    // Flatten boids for MPI (position + velocity only)
    public static double[] flattenBoids(List<Boid> boids) {
        double[] flat = new double[boids.size() * 4];
        for (int i = 0; i < boids.size(); i++) {
            Boid b = boids.get(i);
            flat[i * 4] = b.getPosition().getX();
            flat[i * 4 + 1] = b.getPosition().getY();
            flat[i * 4 + 2] = b.getVelocity().getX();
            flat[i * 4 + 3] = b.getVelocity().getY();
        }
        return flat;
    }

    // Unflatten boids from MPI data
    public static List<Boid> unflattenBoids(double[] flat) {
        List<Boid> boids = new ArrayList<>();
        for (int i = 0; i < flat.length; i += 4) {
            Vector pos = new Vector(flat[i], flat[i + 1]);
            Vector vel = new Vector(flat[i + 2], flat[i + 3]);
            boids.add(new Boid(pos, vel));
        }
        return boids;
    }
}
