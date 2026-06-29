package esportTournamentManager.gui;

import esportTournamentManager.model.Player;
import esportTournamentManager.model.Team;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SubstituteSelectionPanel extends JPanel {

    private final MainFrame frame;
    private final JLabel titleLabel = new JLabel("Wybór zastępcy");
    private final JLabel subtitleLabel = new JLabel();
    private final JLabel replacedLabel = new JLabel();
    private final ReserveTableModel tableModel = new ReserveTableModel();
    private final JTable table = new JTable(tableModel);

    private Player replacedPlayer;

    public SubstituteSelectionPanel(MainFrame frame) {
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
        stepsLabel.setAlignmentX(LEFT_ALIGNMENT);
        replacedLabel.setOpaque(true);
        replacedLabel.setBackground(new Color(0xFB, 0xE9, 0xE9));
        replacedLabel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xE0, 0xB0, 0xB0)), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        replacedLabel.setAlignmentX(LEFT_ALIGNMENT);
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(2));
        header.add(subtitleLabel);
        header.add(Box.createVerticalStrut(8));
        header.add(stepsLabel);
        header.add(Box.createVerticalStrut(8));
        JLabel replacedCaption = new JLabel("Zastępowany gracz:");
        replacedCaption.setAlignmentX(LEFT_ALIGNMENT);
        header.add(replacedCaption);
        header.add(Box.createVerticalStrut(3));
        header.add(replacedLabel);
        add(header, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        JPanel center = new JPanel(new BorderLayout(0, 4));
        center.setOpaque(false);
        center.add(new JLabel("Lista rezerwowych (posortowana wg roli):"), BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 12, 4));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xCC, 0xCC, 0xCC)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        JLabel noteKey = new JLabel("Uwaga:");
        noteKey.setForeground(Color.GRAY);
        infoPanel.add(noteKey);
        infoPanel.add(new JLabel("Zastępca zapisywany jest tylko do Registration.roster"));
        JLabel impactKey = new JLabel("Wpływ na activeRoster:");
        impactKey.setForeground(Color.GRAY);
        infoPanel.add(impactKey);
        infoPanel.add(new JLabel("Brak"));
        center.add(infoPanel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        JButton backButton = new JButton("← Wróć");
        backButton.addActionListener(e -> frame.showVerification());
        JButton confirmButton = new JButton("Potwierdź zastępstwo →");
        confirmButton.addActionListener(e -> onConfirm());
        footer.add(backButton);
        footer.add(confirmButton);
        add(footer, BorderLayout.SOUTH);
    }

    public void prepareFor(Player notReadyPlayer) {
        this.replacedPlayer = notReadyPlayer;
        Team team = frame.getSelectedTeam();
        subtitleLabel.setText("Zastąp niedostępnego gracza — " + notReadyPlayer.getNickname() + " (" + notReadyPlayer.getGameRole().getDisplayName() + ")");
        replacedLabel.setText(notReadyPlayer.getNickname() + "   (" + notReadyPlayer.getGameRole().getDisplayName() + ")   ● NotReady");

        List<Player> available = new ArrayList<>(team.getReadyReservePlayers());
        available.removeAll(frame.getWorkingRoster());
        available.sort(Comparator.comparing((Player p) -> p.getGameRole() != notReadyPlayer.getGameRole()).thenComparing(Player::getNickname, String.CASE_INSENSITIVE_ORDER));
        tableModel.setReserves(available);
        if (!available.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    private void onConfirm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Najpierw wybierz rezerwowego z listy.", "Brak wyboru", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        frame.applySubstitution(replacedPlayer, tableModel.getReserveAt(row));
    }

    private static class ReserveTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"Nick", "Rola", "Status"};

        private List<Player> reserves = List.of();

        void setReserves(List<Player> reserves) {
            this.reserves = reserves;
            fireTableDataChanged();
        }

        Player getReserveAt(int row) {
            return reserves.get(row);
        }

        @Override
        public int getRowCount() {
            return reserves.size();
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
            Player player = reserves.get(row);
            return switch (column) {
                case 0 -> player.getNickname();
                case 1 -> player.getGameRole().getDisplayName();
                case 2 -> player.isReady() ? "Ready" : "NotReady";
                default -> "";
            };
        }
    }
}
