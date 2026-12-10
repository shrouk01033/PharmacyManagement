package ui;

import model.Medicine;
import ui.components.FormField;
import ui.components.RoundedButton;
import ui.components.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class MedicineDialog extends JDialog {
    private final FormField nameField = new FormField();
    private final FormField categoryField = new FormField();
    private final FormField priceField = new FormField();
    private final FormField quantityField = new FormField();
    private final FormField expiryField = new FormField();
    private Medicine result = null;

    public MedicineDialog(PharmacyFrame owner, String title, Medicine existing) {
        super(owner, title, true);
        if (existing != null) {
            nameField.setText(existing.getName());
            categoryField.setText(existing.getCategory());
            priceField.setText(String.valueOf(existing.getPrice()));
            quantityField.setText(String.valueOf(existing.getQuantity()));
            expiryField.setText(existing.getExpiryDate().toString());
        }
        buildLayout();
        pack();
        setLocationRelativeTo(owner);
    }

    private void buildLayout() {
        boolean editing = getTitle().toLowerCase().contains("edit");
        JLabel heading = new JLabel(editing ? "Edit medicine" : "Add medicine");
        heading.setFont(Theme.TITLE_FONT);
        heading.setForeground(Theme.TEXT);
        JLabel hint = new JLabel("Fill in the details below, then press Save.");
        hint.setFont(Theme.BASE_FONT);
        hint.setForeground(Theme.MUTED_TEXT);

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 4));
        top.setOpaque(false);
        top.add(heading);
        top.add(hint);

        // one column: a muted label above each field
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setOpaque(false);
        addRow(form, "Name", nameField);
        addRow(form, "Category", categoryField);
        addRow(form, "Price", priceField);
        addRow(form, "Quantity", quantityField);
        addRow(form, "Expiry (yyyy-MM-dd)", expiryField);

        RoundedButton save = new RoundedButton("Save", RoundedButton.Style.PRIMARY);
        RoundedButton cancel = new RoundedButton("Cancel", RoundedButton.Style.SECONDARY);
        save.addActionListener(new SaveListener());
        cancel.addActionListener(new CancelListener());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.CONTROL_GAP, 0));
        buttons.setOpaque(false);
        buttons.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        buttons.add(cancel);
        buttons.add(save);
        getRootPane().setDefaultButton(save);

        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 16), 24);
        card.add(top, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);

        getContentPane().setBackground(Theme.PAGE_BACKGROUND);
        JPanel margin = new JPanel(new BorderLayout());
        margin.setOpaque(false);
        margin.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        margin.add(card, BorderLayout.CENTER);
        add(margin, BorderLayout.CENTER);
        setResizable(false);
    }

    private void addRow(JPanel form, String labelText, FormField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.CARD_LABEL_FONT);
        label.setForeground(Theme.MUTED_TEXT);
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        row.add(label, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        form.add(row);
    }

    public Medicine getResult() {
        return result;
    }

    private Medicine readForm() {
        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        if (name.isEmpty() || category.isEmpty()) {
            throw new IllegalArgumentException("Name and category are required");
        }
        if (name.contains(",") || category.contains(",")) {
            throw new IllegalArgumentException("Name and category must not contain a comma");
        }
        double price;
        try {
            price = Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price must be a number, for example 12.5");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }
        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        LocalDate expiry;
        try {
            expiry = LocalDate.parse(expiryField.getText().trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Expiry date must look like 2027-03-31");
        }
        return new Medicine(name, category, price, quantity, expiry);
    }

    private class SaveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                result = readForm();
                dispose();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(MedicineDialog.this, ex.getMessage(),
                        "Cannot save", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private class CancelListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            result = null;
            dispose();
        }
    }
}
