package com.alangmanja;

import com.alangmanja.view.MainFrame;
import com.alangmanja.view.UI;
import javax.swing.SwingUtilities;

/** Program entry point. Right-click this file in NetBeans > Run File. */
public class Main {

    public static void main(String[] args) {
        UI.installLookAndFeel();
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
