package esportTournamentManager.model;

import esportTournamentManager.util.Validator;

import java.time.LocalDate;

public class Organizer extends ObjectPlus {

    private String name;
    private String email;
    private String website;
    private String country;
    public Organizer(String name, String email, String website, String country) {
        super();
        this.name = Validator.requiredText(name, "nazwa organizatora");
        this.email = Validator.requiredText(email, "email organizatora");
        this.website = website;
        this.country = Validator.requiredText(country, "kraj organizatora");
    }

    public Organizer(int id, String name, String email, String website, String country) {
        super(id);
        this.name = Validator.requiredText(name, "nazwa organizatora");
        this.email = Validator.requiredText(email, "email organizatora");
        this.website = website;
        this.country = Validator.requiredText(country, "kraj organizatora");
    }
    public Tournament createTournament(String name, String game, Ruleset ruleset, LocalDate startDate, LocalDate registrationDeadline) {
        return new Tournament(name, game, startDate, registrationDeadline, this, ruleset);
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getWebsite() { return website; }
    public String getCountry() { return country; }

    @Override
    public String toString() {
        return name;
    }
}
