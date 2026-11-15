package com.mafiaempire.game;

public class Business {

    public static final String RESTAURANT = "RESTAURANT";
    public static final String GROCERY_STORE = "GROCERY_STORE";
    public static final String CAR_DEALERSHIP = "CAR_DEALERSHIP";
    public static final String NIGHTCLUB = "NIGHTCLUB";
    public static final String HOTEL = "HOTEL";
    public static final String FACTORY = "FACTORY";

    private final String id;
    private final String name;
    private final String type;
    private final String description;

    private final long purchasePrice;
    private final long baseDailyIncome;
    private final long upgradeCost;

    private int level;
    private boolean owned;

    public Business(
            String id,
            String name,
            String type,
            String description,
            long purchasePrice,
            long baseDailyIncome,
            long upgradeCost
    ) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.description = description;
        this.purchasePrice = purchasePrice;
        this.baseDailyIncome = baseDailyIncome;
        this.upgradeCost = upgradeCost;

        this.level = 1;
        this.owned = false;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public long getPurchasePrice() {
        return purchasePrice;
    }

    public long getBaseDailyIncome() {
        return baseDailyIncome;
    }

    public long getUpgradeCost() {
        return upgradeCost;
    }

    public int getLevel() {
        return level;
    }

    public boolean isOwned() {
        return owned;
    }

    public long getDailyIncome() {

        return baseDailyIncome * level;
    }

    public long getNextUpgradeCost() {

        return upgradeCost * level;
    }

    public void setLevel(int level) {

        if (level >= 1) {
            this.level = level;
        }
    }

    public void setOwned(boolean owned) {
        this.owned = owned;
    }
}
