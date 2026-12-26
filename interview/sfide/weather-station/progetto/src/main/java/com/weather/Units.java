package com.weather;

/** For the visitors who do not use Celsius. */
public final class Units {

    private Units() {}

    public static double toFahrenheit(double celsius) {
        return celsius * 9 / 5 + 32;
    }
}
