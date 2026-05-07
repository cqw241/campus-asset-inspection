package com.example.campus;

import java.io.Serializable;

public class AssetItem implements Serializable {
    private int id;
    private String name;
    private String type;
    private double latitude;
    private double longitude;
    private int status; // 0: Normal, 1: Broken
    private String photoPath;
    private long createTime;

    public AssetItem() {
    }

    public AssetItem(String name, String type, double latitude, double longitude, int status, String photoPath, long createTime) {
        this.name = name;
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
        this.photoPath = photoPath;
        this.createTime = createTime;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public long getCreateTime() { return createTime; }
    public void setCreateTime(long createTime) { this.createTime = createTime; }
}
