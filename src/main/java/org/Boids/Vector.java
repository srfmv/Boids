package org.Boids;

public class Vector {
    private double x, y;

    public Vector(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void add(Vector v) {
        if (v != null) {
            this.x += v.x;
            this.y += v.y;
        }
    }

    public double magnitude() {
        return Math.sqrt(x * x + y * y);
    }

    public Vector subtract(Vector v) {
        return (v != null) ? new Vector(this.x - v.x, this.y - v.y) : new Vector(this.x, this.y);
    }

    public Vector multiply(double scalar) {
        this.x *= scalar;
        this.y *= scalar;
        return this; // Correctly return the current vector
    }

    public void divide(double scalar) {
        if (scalar != 0) {
            this.x /= scalar;
            this.y /= scalar;
        }
    }

    public void normalize() {
        double length = Math.sqrt(x * x + y * y);
        if (length > 0) {
            this.x /= length;
            this.y /= length;
        }
    }

    public void limit(double max) {
        double lengthSquared = x * x + y * y;
        if (lengthSquared > max * max) {
            double length = Math.sqrt(lengthSquared);
            this.x = (this.x / length) * max;
            this.y = (this.y / length) * max;
        }
    }

    public static Vector limit(Vector v, double max) {
        if (v == null) return new Vector(0, 0);
        double lengthSquared = v.x * v.x + v.y * v.y;
        if (lengthSquared > max * max) {
            double length = Math.sqrt(lengthSquared);
            return new Vector((v.x / length) * max, (v.y / length) * max);
        }
        return new Vector(v.x, v.y);
    }

    public double distanceTo(Vector v) {
        if (v == null) return Double.MAX_VALUE;
        return Math.sqrt(Math.pow(this.x - v.x, 2) + Math.pow(this.y - v.y, 2));
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}
