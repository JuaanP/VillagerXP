package com.juaanp.villagerxp.platform;

import java.util.Iterator;
import java.util.ServiceLoader;

public class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    public static <T> T load(Class<T> clazz) {
        Iterator<T> iterator = ServiceLoader.load(clazz).iterator();
        if (!iterator.hasNext()) {
            throw new NullPointerException("Failed to load service for " + clazz.getName());
        }
        return iterator.next();
    }
}