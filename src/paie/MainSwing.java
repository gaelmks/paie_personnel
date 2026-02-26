package paie;

import javax.swing.*;
import java.awt.*;

/**
 * Interface Swing alternative pour l'application de gestion de paie
 *
 * @author Gaelm
 */
public class MainSwing extends JFrame {

    private BDConnexion bd;
    private JTabbedPane tabPane;
    private JLabel statusLabel;

    public MainSwing() {
        setTitle("Gestion de la Paie du Personnel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        try {
            bd = new BDConnexion();

            // Création de l'interface
            JPanel mainPanel = new JPanel(new BorderLayout());

            // Barre supérieure
            mainPanel.add(createTopBar(), BorderLayout.NORTH);

            // Onglets
            tabPane = createTabs();
            mainPanel.add(tabPane, BorderLayout.CENTER);

            // Barre inférieure
            mainPanel.add(createStatusBar(), BorderLayout.SOUTH);

            setContentPane(mainPanel);
            
            updateStatus("Application démarrée - Connexion BD: "
                    + (bd.isConnected() ? "OK" : "ERREUR"));

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(44, 62, 80));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("SYSTÈME DE GESTION DE PAIE");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);

        JButton exitBtn = new JButton("Quitter");
        exitBtn.addActionListener(e -> {
            bd.disconnect();
            System.exit(0);
        });

        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(exitBtn, BorderLayout.EAST);

        return topBar;
    }

    private JTabbedPane createTabs() {
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Gestion Personnel", new PersonnelPaneSwing(bd));
        tabs.addTab("Calcul Salaires", new SalairePaneSwing(bd));
        tabs.addTab("Gestion Primes", new PrimePaneSwing(bd));
        tabs.addTab("Gestion Congés", new CongePaneSwing(bd));
        tabs.addTab("Bulletins de Paie", new BulletinPaneSwing(bd, this));

        return tabs;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(236, 240, 241));
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel label = new JLabel("Statut: ");
        statusLabel = new JLabel("Prêt");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));

        statusBar.add(label);
        statusBar.add(statusLabel);

        return statusBar;
    }

    public void updateStatus(String message) {
        statusLabel.setText(message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainSwing frame = new MainSwing();
            frame.setVisible(true);
        });
    }
}
