package zad1;

import java.util.List;

record HourlyWeatherInfo(
        List<String> time,
        List<Double> temperature_2m,
        List<Float> visibility,
        List<Float> wind_speed_10m,
        List<Float> temperature_180m
) {
}
