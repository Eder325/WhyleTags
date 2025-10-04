package com.soares.whyletags.team;

import com.soares.whyletags.utils.Reflection;
import com.soares.whyletags.utils.Versions;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Constructor;

public class TeamPackets {

    private static final String version = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];

    private static Object createScoreboardPacket() throws Exception {
        Class<?> clazz = Reflection.getNMSClass("PacketPlayOutScoreboardTeam");
        Constructor<?> cons = clazz.getConstructor();
        return cons.newInstance();
    }

    public static void sendTag(Player target, String prefix, String suffix, Integer position) {
        try {
            String teamName = String.format("%03d_%s", position, target.getName());
            if (teamName.length() > 16) teamName = teamName.substring(0, 16);

            TeamData team = new TeamData(teamName, prefix, suffix, target.getName());
            TeamData.teams.put(teamName, team);

            Object create = createScoreboardPacket();
            Object add = createScoreboardPacket();

            switch (version) {
                case "v1_8_R1":
                case "v1_8_R2":
                case "v1_8_R3":
                    Versions.setField1(target.getName(), create, add, teamName, prefix, suffix);
                    break;
                case "v1_9_R1":
                case "v1_9_R2":
                case "v1_9_R3":
                case "v1_10_R1":
                case "v1_11_R1":
                    Versions.setField2(target.getName(), create, add, teamName, prefix, suffix);
                    break;
            }

            for (Player online : Bukkit.getOnlinePlayers()) {
                Reflection.sendPacket(online, create);
                Reflection.sendPacket(online, add);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void sendAllTags(Player player) {
        for (TeamData team : TeamData.teams.values()) {
            try {

                Object create = createScoreboardPacket();
                Object add = createScoreboardPacket();

                switch (version) {
                    case "v1_8_R1":
                    case "v1_8_R2":
                    case "v1_8_R3":
                        Versions.setField1(team.getPlayer(), create, add, team.getTeamName(), team.getPrefix(), team.getSuffix());
                        break;
                    case "v1_9_R1":
                    case "v1_9_R2":
                    case "v1_9_R3":
                    case "v1_10_R1":
                    case "v1_11_R1":
                        Versions.setField2(team.getPlayer(), create, add, team.getTeamName(), team.getPrefix(), team.getSuffix());
                        break;
                }

                Reflection.sendPacket(player, create);
                Reflection.sendPacket(player, add);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}