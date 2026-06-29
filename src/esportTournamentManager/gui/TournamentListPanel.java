package esportTournamentManager.gui;

import esportTournamentManager.model.ObjectPlus;
import esportTournamentManager.model.Team;
import esportTournamentManager.model.Tournament;
import esportTournamentManager.model.enums.TournamentStatus;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class TournamentListPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final MainFrame frame;
    private final TournamentTableModel tableModel = new TournamentTableModel();
    private final JTable table = new JTable(tableModel);
    private final JComboBox<Team> teamCombo = new JComboBox<>();
    private final JLabel loggedAsLabel = new JLabel();

    public TournamentListPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = new JLabel("Lista turniejów");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 17f));
        JLabel subtitle = new JLabel("Wybierz turniej, wskaż drużynę i kliknij 'Zarejestruj'");
        subtitle.setForeground(Color.GRAY);
        header.add(title);
        header.add(Box.createVerticalStrut(2));
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.setDefaultRenderer(Object.class, new StatusRowRenderer());
        table.getTableHeader().setReorderingAllowed(false);
        JPanel center = new JPanel(new BorderLayout(0, 4));
        center.setOpaque(false);
        JLabel tableCaption = new JLabel("Dostępne turnieje:");
        center.add(tableCaption, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        footer.add(loggedAsLabel);
        footer.add(new JLabel("Drużyna:"));
        teamCombo.addActionListener(e -> updateLoggedAsLabel());
        footer.add(teamCombo);
        JButton registerButton = new JButton("Zarejestruj wybraną drużynę →");
        registerButton.addActionListener(e -> onRegisterClicked());
        footer.add(registerButton);
        add(footer, BorderLayout.SOUTH);
    }

    public void refresh() {
        tableModel.setTournaments(ObjectPlus.getExtent(Tournament.class));
        Team previous = (Team) teamCombo.getSelectedItem();
        teamCombo.removeAllItems();
        for (Team team : frame.getLoggedOwner().getTeams()) {
            teamCombo.addItem(team);
        }
        if (previous != null) {
            teamCombo.setSelectedItem(previous);
        }
        updateLoggedAsLabel();
    }

    private void updateLoggedAsLabel() {
        Team team = (Team) teamCombo.getSelectedItem();
        loggedAsLabel.setText("Zalogowany jako: Owner · " + frame.getLoggedOwner().getNickname() + (team != null ? "  |" : ""));
    }

    private void onRegisterClicked() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Najpierw wybierz turniej z listy.", "Brak wyboru", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Team team = (Team) teamCombo.getSelectedItem();
        if (team == null) {
            JOptionPane.showMessageDialog(this, "Brak drużyny do zgłoszenia.", "Brak drużyny", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        frame.startRegistration(tableModel.getTournamentAt(row), team);
    }

    private static class TournamentTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"Nazwa turnieju", "Gra", "Region", "Format", "Status", "Pula nagród", "Rejestracja do"};

        private List<Tournament> tournaments = List.of();

        void setTournaments(List<Tournament> tournaments) {
            this.tournaments = tournaments;
            fireTableDataChanged();
        }

        Tournament getTournamentAt(int row) {
            return tournaments.get(row);
        }

        @Override
        public int getRowCount() {
            return tournaments.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            Tournament t = tournaments.get(row);
            return switch (column) {
                case 0 -> t.getName();
                case 1 -> t.getGame();
                case 2 -> t.getLocation() != null ? t.getLocation() : "—";
                case 3 -> t.getRuleset().getMatchFormat().name();
                case 4 -> t.getStatus().getDisplayName();
                case 5 -> t.getPrizePool() != null ? "$" + NumberFormat.getIntegerInstance(Locale.US).format(t.getPrizePool()).replace(",", " ") : "—";
                case 6 -> t.getStatus() == TournamentStatus.UPCOMING && t.getRegistrationDeadline() != null ? DATE_FORMAT.format(t.getRegistrationDeadline()) : "—";
                default -> "";
            };
        }
    }

    private class StatusRowRenderer extends DefaultTableCellRenderer {

        private final Color upcoming = new Color(0xE7, 0xF6, 0xE7);
        private final Color ongoing = new Color(0xFD, 0xF6, 0xDD);
        private final Color finished = Color.WHITE;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                Tournament t = tableModel.getTournamentAt(row);
                c.setBackground(switch (t.getStatus()) {
                    case UPCOMING -> upcoming;
                    case ONGOING -> ongoing;
                    case FINISHED -> finished;
                });
            }
            return c;
        }
    }
}
