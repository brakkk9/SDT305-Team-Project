package network.enums;

public enum ServerResponse {
    LOG_IN_OK,
    SIGN_UP_OK,
    USERNAME_TAKEN,
    USER_NOT_FOUND,
    ALREADY_LOGGED_IN,
    WRONG_PASSWORD,
    PASSWORD_TOO_SHORT,
    UNKNOWN;

    public static ServerResponse fromString(String s) {
        try {
            return valueOf(s.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}
