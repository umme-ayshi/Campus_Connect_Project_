package main;

import javax.swing.SwingUtilities;
import ui.CampusConnectGUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CampusConnectGUI());
    }
}
