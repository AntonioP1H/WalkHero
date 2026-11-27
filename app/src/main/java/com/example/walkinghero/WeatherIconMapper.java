package com.example.walkinghero;
public class WeatherIconMapper {

    public static int getIconResId(int conditionId) {
        if (conditionId == 800) {
            return R.drawable.ic_clear_day;
        }
        if (conditionId >= 801 && conditionId <= 802) {
            return R.drawable.ic_partly_cloudy;
        }
        if (conditionId >= 803 && conditionId <= 804) {
            return R.drawable.ic_cloudy;
        }
        if (conditionId >= 200 && conditionId <= 232) {
            return R.drawable.ic_thunderstorm;
        }
        if ((conditionId >= 300 && conditionId <= 321) || (conditionId >= 500 && conditionId <= 531)) {
            return R.drawable.ic_rain;
        }
        if (conditionId >= 600 && conditionId <= 622) {
            return R.drawable.ic_snow;
        }
        if (conditionId >= 701 && conditionId <= 781) {
            return R.drawable.ic_fog;
        }
        return R.drawable.ic_clear_day;
    }
}