package esportTournamentManager.model;

import esportTournamentManager.util.Validator;

public abstract class ClubMember extends ObjectPlus {

    private String nickname;
    private String realName;
    private String country;

    protected ClubMember(String nickname, String realName, String country) {
        super();
        this.nickname = Validator.requiredText(nickname, "nickname");
        this.realName = Validator.requiredText(realName, "imię i nazwisko");
        this.country = Validator.requiredText(country, "kraj");
    }

    protected ClubMember(int id, String nickname, String realName, String country) {
        super(id);
        this.nickname = Validator.requiredText(nickname, "nickname");
        this.realName = Validator.requiredText(realName, "imię i nazwisko");
        this.country = Validator.requiredText(country, "kraj");
    }

    public abstract String getMemberDescription();

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = Validator.requiredText(nickname, "nickname"); }

    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = Validator.requiredText(realName, "imię i nazwisko"); }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = Validator.requiredText(country, "kraj"); }

    @Override
    public String toString() {
        return nickname;
    }
}
