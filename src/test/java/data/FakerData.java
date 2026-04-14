package data;

import com.github.javafaker.Faker;

public final class FakerData {
    private static final Faker FAKER = new Faker();

    private FakerData() {
    }

    public record UserData(String user_name, String user_email, String user_password) {
    }

    public record NoteData(String title, String description, String category, int completed) {
    }

    public record InvalidNoteData(String title, String description) {
    }

    public record UserProfileUpdateData(String name, String phone, String company) {
    }

    public record NoteUpdateData(String title, String description, boolean completed) {
    }

    public static UserData generateUserData() {
        return new UserData(
                FAKER.name().fullName(),
                FAKER.internet().safeEmailAddress().toLowerCase(),
                FAKER.internet().password(8, 12)
        );
    }

    public static NoteData generateNoteData() {
        String[] categories = new String[] {"Home", "Work", "Personal"};
        return new NoteData(
                FAKER.lorem().words(3).stream().reduce((left, right) -> left + " " + right).orElse("note title"),
                FAKER.lorem().words(5).stream().reduce((left, right) -> left + " " + right).orElse("note description"),
                categories[FAKER.number().numberBetween(0, categories.length)],
                FAKER.number().numberBetween(1, 3)
        );
    }

    public static InvalidNoteData generateInvalidNoteData() {
        return new InvalidNoteData(
                FAKER.regexify("[A-Za-z]{3}"),
                FAKER.regexify("[A-Za-z]{3}")
        );
    }

    public static UserProfileUpdateData generateUserProfileUpdateData() {
        return new UserProfileUpdateData(
                FAKER.name().fullName(),
                FAKER.number().digits(12),
                FAKER.name().username()
        );
    }

    public static String generatePassword() {
        return FAKER.internet().password(8, 12);
    }

    public static NoteUpdateData generateNoteUpdateData() {
        return new NoteUpdateData(
                FAKER.lorem().words(3).stream().reduce((left, right) -> left + " " + right).orElse("updated title"),
                FAKER.lorem().words(5).stream().reduce((left, right) -> left + " " + right).orElse("updated description"),
                FAKER.bool().bool()
        );
    }

    public static String generateInvalidPhone() {
        return FAKER.number().digits(2);
    }
}



