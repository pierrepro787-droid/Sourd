package fr.pierremontage.bdm;

public enum Role {
    NONE("bdm_none"),
    BLIND("bdm_blind"),
    DEAF("bdm_deaf"),
    MUTE("bdm_mute");

    private final String teamName;

    Role(String teamName) {
        this.teamName = teamName;
    }

    public String teamName() {
        return teamName;
    }

    public static Role fromTeamName(String name) {
        if (name == null) return NONE;
        for (Role role : values()) {
            if (role.teamName.equals(name)) return role;
        }
        return NONE;
    }

    public static Role parse(String input) {
        if (input == null) return null;
        return switch (input.toLowerCase()) {
            case "blind", "aveugle" -> BLIND;
            case "deaf", "sourd" -> DEAF;
            case "mute", "muet" -> MUTE;
            case "none", "aucun" -> NONE;
            default -> null;
        };
    }
}
