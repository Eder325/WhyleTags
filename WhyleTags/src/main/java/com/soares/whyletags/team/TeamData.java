package com.soares.whyletags.team;

import java.util.HashMap;

public class TeamData {

    public static final HashMap<String, TeamData> teams = new HashMap<>();

    private final String teamName;

    private final String prefix;

    private final String suffix;

    private final String player;

    public TeamData(String teamName, String prefix, String suffix, String player) {
        this.teamName = teamName;
        this.prefix = prefix;
        this.suffix = suffix;
        this.player = player;
    }

    public String getTeamName() {
        return this.teamName;
    }

    public String getPrefix() {
        return this.prefix;
    }

    public String getSuffix() {
        return this.suffix;
    }

    public String getPlayer() {
        return this.player;
    }
}
