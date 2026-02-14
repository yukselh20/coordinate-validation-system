package com.hamza.lab4.service;

import jakarta.ejb.Stateless;

@Stateless
public class AreaCheckService {

    public boolean check(double x, double y, double r) {
        if (r < 0) {
            return check(-x, -y, -r);
        }

        if (r == 0)
            return false;

        if (x >= 0 && y >= 0) {
            return (x * x + y * y) <= (r * r);
        }

        if (x <= 0 && y >= 0) {
            return (2 * y - x) <= r;
        }

        if (x <= 0 && y <= 0) {
            return (x >= -r / 2.0) && (y >= -r);
        }

        return false;
    }
}
