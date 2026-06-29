package esportTournamentManager;

import esportTournamentManager.gui.MainFrame;
import esportTournamentManager.model.ObjectPlus;
import esportTournamentManager.model.Owner;
import esportTournamentManager.persistence.Storage;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        Owner loggedOwner;
        if (Storage.extentFileExists()) {
            Storage.load();
            loggedOwner = ObjectPlus.getExtent(Owner.class).get(0);
        } else {
            loggedOwner = SampleData.seed();
            Storage.save();
        }

        final Owner owner = loggedOwner;
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new MainFrame(owner).setVisible(true);
        });
    }
}