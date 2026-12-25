package ui;

import java.awt.*;
import javax.swing.*;
import bank.Client;
import dao.ClientDAO;

public class BankFrame extends JFrame {
    private final ClientDAO clientDAO = new ClientDAO();
    private final JTextField[] fields = new JTextField[6];
    private final JTextArea output = new JTextArea();

    public BankFrame() {
        super("Bank Management");

        String[] labels = {"Id", "Last name", "First name", "Phone", "Address", "Email"};
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        for (int i = 0; i < labels.length; i++) {
            fields[i] = new JTextField();
            form.add(new JLabel(labels[i]));
            form.add(fields[i]);
        }

        JButton add = new JButton("Add client");
        add.addActionListener(e -> addClient());
        form.add(add);

        output.setEditable(false);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);

        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        showClients();
    }

    private void addClient() {
        try {
            Client c = new Client(fields[0].getText(), fields[1].getText(), fields[2].getText(),
                    fields[3].getText(), fields[4].getText(), fields[5].getText());
            clientDAO.save(c);
            for (JTextField f : fields) f.setText("");
            showClients();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void showClients() {
        try {
            output.setText("");
            for (Client c : clientDAO.findAll()) output.append(c + "\n");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankFrame().setVisible(true));
    }
}
