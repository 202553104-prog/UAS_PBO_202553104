package id.umk.kasirkop.view;

import id.umk.kasirkop.model.Petugas;
import id.umk.kasirkop.service.LoginService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridLayout;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final LoginService service = new LoginService();

    public LoginFrame() {
        super("Login - SIKopma");
        JButton btnMasuk = new JButton("Masuk");
        JButton btnKeluar = new JButton("Keluar");

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(new JLabel("Username"));
        panel.add(txtUsername);
        panel.add(new JLabel("Password"));
        panel.add(txtPassword);
        panel.add(btnKeluar);
        panel.add(btnMasuk);
        add(panel);

        btnMasuk.addActionListener(e -> masuk());
        btnKeluar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnMasuk);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void masuk() {
        try {
            Petugas petugas = service.login(txtUsername.getText(),
                    new String(txtPassword.getPassword()));
            new MenuUtamaFrame(petugas).setVisible(true);
            dispose();
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.gagalDatabase(this, e);
        }
    }
}
