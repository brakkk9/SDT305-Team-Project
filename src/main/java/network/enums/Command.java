package network.enums;

public enum Command {
    LOG_IN,
    SIGN_UP,
    UNKNOWN;

    public static Command fromString(String s) {
        try {
            return valueOf(s.trim().toUpperCase().split(" ")[0]);
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}