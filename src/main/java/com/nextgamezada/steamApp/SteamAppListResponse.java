package com.nextgamezada.steamApp;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SteamAppListResponse {

    private List<SteamApp> apps;

    @SerializedName("have_more_results")
    private boolean haveMoreResults;

    @SerializedName("last_appid")
    private long lastAppId;

    public List<SteamApp> getApps() {
        return apps;
    }

    public void setApps(List<SteamApp> apps) {
        this.apps = apps;
    }

    public boolean isHaveMoreResults() {
        return haveMoreResults;
    }

    public void setHaveMoreResults(boolean haveMoreResults) {
        this.haveMoreResults = haveMoreResults;
    }

    public long getLastAppId() {
        return lastAppId;
    }

    public void setLastAppId(long lastAppId) {
        this.lastAppId = lastAppId;
    }
}
