package com.accuweather.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeatherData {
    
    @JsonProperty("Key")
    private String key;
    
    @JsonProperty("LocalizedName")
    private String localizedName;
    
    @JsonProperty("Temperature")
    private Temperature temperature;
    
    @JsonProperty("WeatherText")
    private String weatherText;
    
    @JsonProperty("WeatherIcon")
    private Integer weatherIcon;
    
    @JsonProperty("IsDayTime")
    private Boolean isDayTime;
    
    @JsonProperty("RelativeHumidity")
    private Integer relativeHumidity;
    
    @JsonProperty("Wind")
    private Wind wind;
    
    @JsonProperty("DailyForecasts")
    private List<DailyForecast> dailyForecasts;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Temperature {
        @JsonProperty("Metric")
        private Metric metric;
        
        @JsonProperty("Imperial")
        private Imperial imperial;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Metric {
        @JsonProperty("Value")
        private Double value;
        
        @JsonProperty("Unit")
        private String unit;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Imperial {
        @JsonProperty("Value")
        private Double value;
        
        @JsonProperty("Unit")
        private String unit;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyForecast {
        @JsonProperty("Date")
        private String date;
        
        @JsonProperty("Temperature")
        private TemperatureRange temperature;
        
        @JsonProperty("Day")
        private DayNightInfo day;
        
        @JsonProperty("Night")
        private DayNightInfo night;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TemperatureRange {
        @JsonProperty("Minimum")
        private Temperature minimum;
        
        @JsonProperty("Maximum")
        private Temperature maximum;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DayNightInfo {
        @JsonProperty("Icon")
        private Integer icon;
        
        @JsonProperty("IconPhrase")
        private String iconPhrase;
        
        @JsonProperty("HasPrecipitation")
        private Boolean hasPrecipitation;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Wind {
        @JsonProperty("Speed")
        private WindSpeed speed;
        
        @JsonProperty("Direction")
        private WindDirection direction;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WindSpeed {
        @JsonProperty("Metric")
        private Metric metric;
        
        @JsonProperty("Imperial")
        private Imperial imperial;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WindDirection {
        @JsonProperty("Degrees")
        private Integer degrees;
        
        @JsonProperty("Localized")
        private String localized;
        
        @JsonProperty("English")
        private String english;
    }
}
