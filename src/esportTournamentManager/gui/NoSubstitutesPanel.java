package esportTournamentManager.gui;

import esportTournamentManager.model.Player;
import esportTournamentManager.model.Team;
import esportTournamentManager.model.Tournament;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class NoSubstitutesPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final MainFrame frame;
    private final JLabel subtitleLabel = new JLabel();
    private final JPanel detailsPanel = new JPanel(new GridLayout(0, 2, 12, 8));

    public NoSubstitutesPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = new JLabel("Rejestracja niemożliwa");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 17f));
        subtitleLabel.setForeground(Color.GRAY);
        header.add(title);
        header.add(Box.createVerticalStrut(2));
        header.add(subtitleLabel);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        JLabel xLabel = new JLabel("X", SwingConstants.CENTER);
        xLabel.setFont(xLabel.getFont().deriveFont(Font.BOLD, 42f));
        xLabel.setForeground(new Color(0xC0, 0x29, 0x29));
        xLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel headline = new JLabel("Brak dostępnych rezerwowych");
        headline.setFont(headline.getFont().deriveFont(Font.BOLD, 16f));
        headline.setAlignmentX(CENTER_ALIGNMENT);

        JLabel explanation = new JLabel("<html><div style='text-align:center;width:480px'>" + "W aktywnym składzie znajdują się gracze ze statusem NotReady, a liczba dostępnych " + "rezerwowych jest niewystarczająca do ich zastąpienia.</div></html>");
        explanation.setForeground(Color.GRAY);
        explanation.setAlignmentX(CENTER_ALIGNMENT);

        JLabel quote = new JLabel("<html><div style='text-align:center'><i>„Liczba dostępnych rezerwowych " + "jest niewystarczająca.<br>Rejestracja niemożliwa bez pełnego składu.\"</i></div></html>");
        quote.setForeground(new Color(0xA0, 0x20, 0x20));
        quote.setOpaque(true);
        quote.setBackground(new Color(0xFB, 0xE9, 0xE9));
        quote.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xE0, 0xB0, 0xB0)), BorderFactory.createEmptyBorder(10, 24, 10, 24)));
        quote.setAlignmentX(CENTER_ALIGNMENT);

        detailsPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xCC, 0xCC, 0xCC)), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        detailsPanel.setAlignmentX(CENTER_ALIGNMENT);

        center.add(Box.createVerticalStrut(16));
        center.add(xLabel);
        center.add(Box.createVerticalStrut(8));
        center.add(headline);
        center.add(Box.createVerticalStrut(6));
        center.add(explanation);
        center.add(Box.createVerticalStrut(14));
        center.add(quote);
        center.add(Box.createVerticalStrut(14));
        center.add(detailsPanel);
        center.add(Box.createVerticalGlue());
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        JButton backButton = new JButton("← Wróć do listy turniejów");
        backButton.addActionListener(e -> frame.showTournamentList());
        footer.add(backButton);
        add(footer, BorderLayout.SOUTH);
    }

    public void refresh() {
        Tournament tournament = frame.getSelectedTournament();
        Team team = frame.getSelectedTeam();
        subtitleLabel.setText(tournament.getName() + " · " + tournament.getGame());
        List<Player> notReady = new ArrayList<>();
        for (Player p : team.getActiveRoster()) {
            if (!p.isReady()) {
                notReady.add(p);
            }
        }
        List<String> nicks = new ArrayList<>();
        for (Player p : notReady) {
            nicks.add(p.getNickname());
        }
        nicks.sort(String.CASE_INSENSITIVE_ORDER);
        String notReadyNames = String.join(", ", nicks);
        int readyReserves = team.getReadyReservePlayers().size();

        detailsPanel.removeAll();
        addDetailRow("Gracze NotReady:", notReady.size() + " (" + notReadyNames + ")");
        addDetailRow("Rezerwowi Ready:", readyReserves + " / " + notReady.size() + " wymaganych");
        addDetailRow("Turniej:", tournament.getName());
        addDetailRow("Deadline rejestracji:", tournament.getRegistrationDeadline() != null ? DATE_FORMAT.format(tournament.getRegistrationDeadline()) : "—");
        revalidate();
        repaint();
    }

    private void addDetailRow(String key, String value) {
        JLabel keyLabel = new JLabel(key);
        keyLabel.setForeground(Color.GRAY);
        detailsPanel.add(keyLabel);
        detailsPanel.add(new JLabel(value));
    }
}