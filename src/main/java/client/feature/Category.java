package client.feature;

public enum Category {
    Combat("Combat"),
    Movement("Movement"),
    Player("Player"),
    Misc("Misc"),
    Inventory("Inventory"),
    Render("Render"),
    HUD("HUD");

    public String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }
}
