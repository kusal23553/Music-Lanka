package com.vidu.musiclanka;

public class showclass {
    private String id;
    private String title;
    private String date;
    private String time;
    private String venue;
    private String description;
    private Double latitude;
    private Double longitude;

    // Constructor
    public showclass(String id, String title, String date, String time, String venue,
                String description, Double latitude, Double longitude) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.time = time;
        this.venue = venue;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getVenue() { return venue; }
    public String getDescription() { return description; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
}
