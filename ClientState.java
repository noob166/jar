package com.bloxfruits.client;

import com.bloxfruits.FruitType;
import java.util.*;

public final class ClientState {
    public static final Map<UUID, Integer> FRUIT = new HashMap<>();
    public static final Set<UUID> TF = new HashSet<>();
    public static final long[] CD_END = new long[5];
    public static final int[] CD_MAX = new int[5];

    public static FruitType fruit(UUID id) { return FruitType.byId(FRUIT.getOrDefault(id, 0)); }

    public static void clear() {
        FRUIT.clear(); TF.clear();
        Arrays.fill(CD_END, 0); Arrays.fill(CD_MAX, 0);
    }
}
