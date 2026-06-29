package esportTournamentManager.gui;

import esportTournamentManager.model.Player;
import esportTournamentManager.model.Registration;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;

public class SuccessPanel extends JPanel {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm");

    private final MainFrame frame;
    private final JPanel detailsPanel = new JPanel(new GridLayout(0, 2, 12, 4));
    private final JPanel rosterPanel = new JPanel();

    public SuccessPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = new JLabel("Rejestracja zakończona");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 17f));
        JLabel subtitle = new JLabel("Drużyna została pomyślnie zgłoszona");
        subtitle.setForeground(Color.GRAY);
        JLabel stepsLabel = new JLabel("1. Wybór turnieju ✓   →   2. Weryfikacja składu ✓   →   3. Potwierdzenie ✓");
        stepsLabel.setOpaque(true);
        stepsLabel.setBackground(new Color(0xE7, 0xF6, 0xE7));
        stepsLabel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xA0, 0xD0, 0xA0)), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        stepsLabel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel okLabel = new JLabel("✓ Rejestracja przebiegła pomyślnie!");
        okLabel.setForeground(new Color(0x1E, 0x8E, 0x3E));
        okLabel.setFont(okLabel.getFont().deriveFont(Font.BOLD));
        okLabel.setAlignmentX(LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(2));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(8));
        header.add(stepsLabel);
        header.add(Box.createVerticalStrut(8));
        header.add(okLabel);
        add(header, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        JPanel detailsWrapper = new JPanel(new BorderLayout(0, 4));
        detailsWrapper.setOpaque(false);
        detailsWrapper.add(new JLabel("Szczegóły rejestracji:"), BorderLayout.NORTH);
        detailsPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xCC, 0xCC, 0xCC)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        detailsWrapper.add(detailsPanel, BorderLayout.CENTER);
        center.add(detailsWrapper, BorderLayout.NORTH);

        JPanel rosterWrapper = new JPanel(new BorderLayout(0, 4));
        rosterWrapper.setOpaque(false);
        rosterWrapper.add(new JLabel("Zgłoszony skład (roster):"), BorderLayout.NORTH);
        rosterPanel.setLayout(new BoxLayout(rosterPanel, BoxLayout.Y_AXIS));
        rosterPanel.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(rosterPanel);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        rosterWrapper.add(scroll, BorderLayout.CENTER);
        center.add(rosterWrapper, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        JButton backButton = new JButton("← Powrót do listy turniejów");
        backButton.addActionListener(e -> frame.showTournamentList());
        JButton anotherButton = new JButton("Zarejestruj kolejną drużynę");
        anotherButton.addActionListener(e -> frame.showTournamentList());
        footer.add(backButton);
        footer.add(anotherButton);
        add(footer, BorderLayout.SOUTH);
    }

    public void refresh(Registration registration) {
        detailsPanel.removeAll();
        addDetailRow("Turniej:", registration.getTournament().getName());
        addDetailRow("Drużyna:", registration.getTeam().getName());
        addDetailRow("Data rejestracji:", DATE_TIME_FORMAT.format(registration.getRegistrationDate()));
        addDetailRow("ID rejestracji:", registration.getRegistrationCode());
        addDetailRow("Organizator:", registration.getTournament().getOrganizer().getName());

        rosterPanel.removeAll();
        for (Player player : registration.getRoster()) {
            boolean isSubstitute = frame.getSubstitutions().containsKey(player);
            String text = "<html>" + (isSubstitute ? "<font color='#1A5FB4'>● " : "● ") + "<b>" + player.getNickname() + "</b>&nbsp;&nbsp;(" + player.getGameRole().getDisplayName() + ")"
                    + (isSubstitute ? " [ZASTĘPCA za " + frame.getSubstitutions().get(player).getNickname() + "]</font>" : "") + "</html>";
            JLabel rowLabel = new JLabel(text);
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
            row.setBackground(isSubstitute ? new Color(0xE9, 0xF1, 0xFB) : Color.WHITE);
            row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xDD, 0xDD, 0xDD)));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.add(rowLabel);
            rosterPanel.add(row);
        }
        rosterPanel.add(Box.createVerticalGlue());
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
