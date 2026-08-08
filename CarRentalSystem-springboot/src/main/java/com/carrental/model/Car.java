package com.carrental.model;

/**
 * Simple read-only catalog entry for the "Book Now" fleet page.
 * The original project hardcoded these cards directly into fleet.jsp;
 * here they're just data, so adding a new car doesn't require touching a view.
 */
public class Car {

    private final String name;
    private final String image;
    private final int pricePerDay;
    private final int strikePricePerDay;

    public Car(String name, String image, int pricePerDay, int strikePricePerDay) {
        this.name = name;
        this.image = image;
        this.pricePerDay = pricePerDay;
        this.strikePricePerDay = strikePricePerDay;
    }

    public String getName() {
        return name;
    }

    public String getImage() {
        return image;
    }

    public int getPricePerDay() {
        return pricePerDay;
    }

    public int getStrikePricePerDay() {
        return strikePricePerDay;
    }
}
