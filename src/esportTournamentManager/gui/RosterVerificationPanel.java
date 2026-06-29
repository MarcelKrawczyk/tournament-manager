package esportTournamentManager.gui;

import esportTournamentManager.model.Player;
import esportTournamentManager.model.Ruleset;
import esportTournamentManager.model.Team;
import esportTournamentManager.model.Tournament;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class RosterVerificationPanel extends JPanel {

    private static final Color READY_GREEN = new Color(0x1E, 0x8E, 0x3E);
    private static final Color NOT_READY_RED = new Color(0xC0, 0x29, 0x29);
    private static final Color WARNING_BG = new Color(0xFD, 0xF6, 0xDD);
    private static final Color WARNING_BORDER = new Color(0xE0, 0xC0, 0x60);
    private static final Color NOT_READY_BG = new Color(0xFB, 0xE9, 0xE9);
    private static final Color EXCESS_BG = new Color(0xFD, 0xF0, 0xDD);
    private static final Color SUBSTITUTE_BG = new Color(0xE9, 0xF1, 0xFB);

    private final MainFrame frame;
    private final JLabel titleLabel = new JLabel();
    private final JLabel subtitleLabel = new JLabel();
    private final JPanel warningPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    private final JLabel warningLabel = new JLabel();
    private final JPanel rosterPanel = new JPanel();
    private final JPanel summaryPanel = new JPanel(new GridLayout(0, 2, 12, 4));
    private final JButton registerButton = new JButton("Zarejestruj drużynę →");

    public RosterVerificationPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 17f));
        subtitleLabel.setForeground(Color.GRAY);
        JLabel stepsLabel = new JLabel("1. Wybór turnieju ✓   →   2. Weryfikacja składu   →   3. Potwierdzenie");
        stepsLabel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xCC, 0xCC, 0xCC)), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(2));
        header.add(subtitleLabel);
        header.add(Box.createVerticalStrut(8));
        stepsLabel.setAlignmentX(LEFT_ALIGNMENT);
        header.add(stepsLabel);
        header.add(Box.createVerticalStrut(8));
        warningPanel.setBackground(WARNING_BG);
        warningPanel.setBorder(BorderFactory.createLineBorder(WARNING_BORDER));
        warningPanel.add(warningLabel);
        warningPanel.setAlignmentX(LEFT_ALIGNMENT);
        warningPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        header.add(warningPanel);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setOpaque(false);
        rosterPanel.setLayout(new BoxLayout(rosterPanel, BoxLayout.Y_AXIS));
        rosterPanel.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(rosterPanel);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        center.add(scroll, BorderLayout.CENTER);
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCC, 0xCC, 0xCC)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        center.add(summaryPanel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        JButton cancelButton = new JButton("Anuluj");
        cancelButton.addActionListener(e -> frame.showTournamentList());
        registerButton.addActionListener(e -> frame.confirmRegistration());
        footer.add(cancelButton);
        footer.add(registerButton);
        add(footer, BorderLayout.SOUTH);
    }

    public void refresh() {
        Tournament tournament = frame.getSelectedTournament();
        Team team = frame.getSelectedTeam();
        Ruleset ruleset = tournament.getRuleset();
        List<Player> roster = frame.getWorkingRoster();

        titleLabel.setText("Rejestracja drużyny");
        subtitleLabel.setText(tournament.getName() + " · " + tournament.getGame()
                + " · " + ruleset.getMatchFormat());
        int notReadyCount = 0;
        for (Player p : roster) {
            if (!p.isReady()) {
                notReadyCount++;
            }
        }
        int excessCount = roster.size() - ruleset.getRosterSize();

        if (excessCount > 0) {
            warningLabel.setText("\u26A0 Uwaga: skład liczy " + roster.size() + " graczy, a regulamin wymaga " + ruleset.getRosterSize() + ". Usuń " + excessCount + " nadmiarowych graczy ze zgłoszenia.");
            warningPanel.setVisible(true);
        } else if (notReadyCount > 0) {
            warningLabel.setText("\u26A0 Uwaga: " + notReadyCount + " graczy ma status NotReady. Wskaż zastępców z listy rezerwowych.");
            warningPanel.setVisible(true);
        } else {
            warningPanel.setVisible(false);
        }

        rosterPanel.removeAll();
        JLabel caption = new JLabel("Aktywny skład drużyny — " + team.getName() + ":");
        caption.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        caption.setAlignmentX(LEFT_ALIGNMENT);
        rosterPanel.add(caption);
        for (Player player : roster) {
            rosterPanel.add(buildPlayerRow(player, excessCount > 0));
        }
        rosterPanel.add(Box.createVerticalGlue());

        summaryPanel.removeAll();
        addSummaryRow("Turniej:", tournament.getName());
        addSummaryRow("Wymagany skład:", ruleset.getRosterSize() + " graczy");
        int readyCount = 0;
        for (Player p : roster) {
            if (p.isReady()) {
                readyCount++;
            }
        }
        addSummaryRow("Gracze Ready:", readyCount + " / " + roster.size());
        if (!frame.getSubstitutions().isEmpty() || notReadyCount > 0) {
            addSummaryRow("Zastępcy wybrani:", frame.getSubstitutions().size() + " / " + (frame.getSubstitutions().size() + notReadyCount));
        }
        boolean canRegister = excessCount == 0 && notReadyCount == 0
                && roster.size() == ruleset.getRosterSize();
        if (canRegister) {
            addSummaryRow("Status:", "Gotowe do rejestracji ✓");
        } else if (excessCount > 0) {
            addSummaryRow("Status:", "Wymagana korekta składu");
        } else {
            addSummaryRow("Status:", "Wymagane zastępstwa");
        }
        registerButton.setEnabled(canRegister);

        revalidate();
        repaint();
    }

    private JPanel buildPlayerRow(Player player, boolean excessMode) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xDD, 0xDD, 0xDD)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        row.setAlignmentX(LEFT_ALIGNMENT);

        boolean isSubstitute = frame.getSubstitutions().containsKey(player);
        String name = "<html><b>" + player.getNickname() + "</b>&nbsp;&nbsp;(" + player.getGameRole().getDisplayName() + ")" + (isSubstitute ? "&nbsp;&nbsp;<font color='#1A5FB4'>[ZASTĘPCA za "
                + frame.getSubstitutions().get(player).getNickname() + "]</font>" : "") + "</html>";
        row.add(new JLabel(name), BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JLabel statusLabel = new JLabel(player.isReady() ? "● Ready" : "● NotReady");
        statusLabel.setForeground(player.isReady() ? READY_GREEN : NOT_READY_RED);
        right.add(statusLabel);

        if (!player.isReady()) {
            JButton substituteButton = new JButton("Wybierz zastępstwo");
            substituteButton.addActionListener(e -> frame.showSubstituteSelection(player));
            right.add(substituteButton);
            row.setBackground(NOT_READY_BG);
        } else if (isSubstitute) {
            row.setBackground(SUBSTITUTE_BG);
        } else {
            row.setBackground(Color.WHITE);
        }

        if (excessMode) {
            JButton removeButton = new JButton("Usuń ze zgłoszenia");
            removeButton.addActionListener(e -> frame.removeFromWorkingRoster(player));
            right.add(removeButton);
            if (player.isReady() && !isSubstitute) {
                row.setBackground(EXCESS_BG);
            }
        }
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private void addSummaryRow(String key, String value) {
        JLabel keyLabel = new JLabel(key);
        keyLabel.setForeground(Color.GRAY);
        summaryPanel.add(keyLabel);
        JLabel valueLabel = new JLabel(value);
        summaryPanel.add(valueLabel);
    }

    @Override
    public Dimension getPreferredSize() {
        Component parent = getParent();
        return parent != null ? parent.getSize() : super.getPreferredSize();
    }
}