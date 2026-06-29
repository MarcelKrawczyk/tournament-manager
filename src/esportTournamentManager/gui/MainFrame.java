package esportTournamentManager.gui;

import esportTournamentManager.model.Owner;
import esportTournamentManager.model.Player;
import esportTournamentManager.model.Registration;
import esportTournamentManager.model.Team;
import esportTournamentManager.model.Tournament;
import esportTournamentManager.persistence.Storage;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    private final TournamentListPanel listPanel;
    private final RosterVerificationPanel verificationPanel;
    private final SubstituteSelectionPanel substitutePanel;
    private final NoSubstitutesPanel noSubstitutesPanel;
    private final SuccessPanel successPanel;

    private final Owner loggedOwner;

    private Tournament selectedTournament;
    private Team selectedTeam;
    private List<Player> workingRoster;
    private final Map<Player, Player> substitutions = new LinkedHashMap<>();

    public MainFrame(Owner loggedOwner) {
        super("TournamentManager — Rejestracja drużyny na turniej");
        this.loggedOwner = loggedOwner;

        listPanel = new TournamentListPanel(this);
        verificationPanel = new RosterVerificationPanel(this);
        substitutePanel = new SubstituteSelectionPanel(this);
        noSubstitutesPanel = new NoSubstitutesPanel(this);
        successPanel = new SuccessPanel(this);

        cards.add(listPanel, "list");
        cards.add(verificationPanel, "verification");
        cards.add(substitutePanel, "substitute");
        cards.add(noSubstitutesPanel, "noSubstitutes");
        cards.add(successPanel, "success");

        setContentPane(cards);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(880, 620));
        setSize(940, 660);
        setLocationRelativeTo(null);

        showTournamentList();
    }

    public Owner getLoggedOwner() {
        return loggedOwner;
    }

    public Tournament getSelectedTournament() {
        return selectedTournament;
    }

    public Team getSelectedTeam() {
        return selectedTeam;
    }

    public List<Player> getWorkingRoster() {
        return workingRoster;
    }

    public Map<Player, Player> getSubstitutions() {
        return substitutions;
    }

    public void showTournamentList() {
        selectedTournament = null;
        selectedTeam = null;
        workingRoster = null;
        substitutions.clear();
        listPanel.refresh();
        cardLayout.show(cards, "list");
    }

    public void startRegistration(Tournament tournament, Team team) {
        if (!tournament.isRegistrationOpen()) {
            JOptionPane.showMessageDialog(this,
                    "Turniej \"" + tournament.getName() + "\" już się rozpoczął lub rejestracja została zamknięta.\n" + "Wybierz inny turniej z listy.", "Rejestracja zamknięta", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (tournament.isTeamRegistered(team)) {
            JOptionPane.showMessageDialog(this,
                    "Drużyna \"" + team.getName() + "\" jest już zarejestrowana na ten turniej.\n" + "Ponowne zgłoszenie nie jest możliwe.", "Drużyna już zarejestrowana", JOptionPane.WARNING_MESSAGE);
            return;
        }
        selectedTournament = tournament;
        selectedTeam = team;
        workingRoster = new ArrayList<>(team.getActiveRoster());
        substitutions.clear();
        int notReadyCount = 0;
        for (Player p : workingRoster) {
            if (!p.isReady()) {
                notReadyCount++;
            }
        }
        int availableReserves = team.getReadyReservePlayers().size();
        if (notReadyCount > 0 && availableReserves < notReadyCount) {
            noSubstitutesPanel.refresh();
            cardLayout.show(cards, "noSubstitutes");
            return;
        }
        showVerification();
    }

    public void showVerification() {
        verificationPanel.refresh();
        cardLayout.show(cards, "verification");
    }

    public void showSubstituteSelection(Player notReadyPlayer) {
        substitutePanel.prepareFor(notReadyPlayer);
        cardLayout.show(cards, "substitute");
    }

    public void applySubstitution(Player notReadyPlayer, Player substitute) {
        int index = workingRoster.indexOf(notReadyPlayer);
        workingRoster.set(index, substitute);
        substitutions.put(substitute, notReadyPlayer);
        showVerification();
    }

    public void removeFromWorkingRoster(Player player) {
        workingRoster.remove(player);
        verificationPanel.refresh();
    }

    public void confirmRegistration() {
        try {
            Registration registration = selectedTournament.register(selectedTeam, workingRoster);
            Storage.save();
            successPanel.refresh(registration);
            cardLayout.show(cards, "success");
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Rejestracja niemożliwa", JOptionPane.ERROR_MESSAGE);
        }
    }
}