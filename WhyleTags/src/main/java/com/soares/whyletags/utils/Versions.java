package com.soares.whyletags.utils;

import java.util.Collections;

public class Versions {

    public static void setField1(String playerName, Object create, Object add,  String teamName, String prefix, String suffix) {
        try {
            Reflection.setField(create, "a", teamName);
            Reflection.setField(create, "b", teamName);
            Reflection.setField(create, "c", prefix);
            Reflection.setField(create, "d", suffix);
            Reflection.setField(create, "e", "always");
            Reflection.setField(create, "f", 0);
            Reflection.setField(create, "g", Collections.singletonList(playerName));
            Reflection.setField(create, "h", 0);
            Reflection.setField(create, "i", 0);

            Reflection.setField(add, "a", teamName);
            Reflection.setField(add, "h", 3);
            Reflection.setField(add, "g", Collections.singletonList(playerName));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void setField2(String playerName, Object create, Object add,  String teamName, String prefix, String suffix) {
        try {
            Reflection.setField(create, "a", teamName);
            Reflection.setField(create, "b", teamName);
            Reflection.setField(create, "c", prefix);
            Reflection.setField(create, "d", suffix);
            Reflection.setField(create, "e", "always");
            Reflection.setField(create, "f", "always");
            Reflection.setField(create, "g", 0);
            Reflection.setField(create, "h", Collections.singletonList(playerName));
            Reflection.setField(create, "i", 0);

            Reflection.setField(add, "a", teamName);
            Reflection.setField(add, "i", 3);
            Reflection.setField(add, "h", Collections.singletonList(playerName));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
