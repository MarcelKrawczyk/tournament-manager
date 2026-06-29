package esportTournamentManager.util;

public final class Validator {
    private Validator() {}

    public static String requiredText(String v, String pole) {
        if (v == null || v.isBlank()) {
            throw new IllegalArgumentException(pole + " jest wymagany i nie może być pusty");
        }
        return v.trim();
    }
}
