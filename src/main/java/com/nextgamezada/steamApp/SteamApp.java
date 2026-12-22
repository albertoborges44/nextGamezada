package com.nextgamezada.steamApp;

import com.google.gson.annotations.SerializedName;

public class SteamApp {

    private long appid;

    private String name;

    @SerializedName("last_modified")
    private long lastModified;

    @SerializedName("price_change_number")
    private long priceChangeNumber;

    public SteamApp() {
    }

    public SteamApp(long appid, String name) {
        this.appid = appid;
        this.name = name;
    }

    public long getAppid() {
        return appid;
    }

    public void setAppid(long appid) {
        this.appid = appid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getLastModified() {
        return lastModified;
    }

    public void setLastModified(long lastModified) {
        this.lastModified = lastModified;
    }

    public long getPriceChangeNumber() {
        return priceChangeNumber;
    }

    public void setPriceChangeNumber(long priceChangeNumber) {
        this.priceChangeNumber = priceChangeNumber;
    }

    @Override
    public String toString() {
        return "SteamApp{" +
                "appid=" + appid +
                ", name='" + name + '\'' +
                ", lastModified=" + lastModified +
                ", priceChangeNumber=" + priceChangeNumber +
                '}';
    }
}
