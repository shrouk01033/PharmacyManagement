package ui;

import inventory.PharmacyInventory;
import model.CartItem;
import model.Medicine;
import model.SaleRecord;
import model.StockStatus;
import storage.InventoryStorage;
import ui.components.DashboardCard;
import ui.components.IconChip;
import ui.components.PillRenderer;
import ui.components.PlaceholderField;
import ui.components.RoundedButton;
import ui.components.RoundedPanel;
import ui.components.UserChip;
import ui.listeners.AddMedicineListener;
import ui.listeners.AddToCartListener;
import ui.listeners.CheckoutListener;
import ui.listeners.DeleteMedicineListener;
import ui.listeners.EditMedicineListener;
import ui.listeners.NavListener;
import ui.listeners.RefreshListener;
import ui.listeners.RemoveFromCartListener;
import ui.listeners.SalesReportListener;
import ui.listeners.SearchListener;
import ui.listeners.SellListener;
import ui.panels.AttentionPanel;
import ui.panels.SalesChartPanel;
import ui.panels.StockDonutPanel;
import ui.panels.TopSellingPanel;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PharmacyFrame extends JFrame {
    public static final String OVERVIEW = "Overview";
    public static final String MEDICINES = "Medicines";
    public static final String SALES = "Sales";

    private final PharmacyInventory inventory;
    private final InventoryStorage storage;
    private final List<Medicine> visibleMedicines = new ArrayList<>();
    private final List<CartItem> cart = new ArrayList<>();

    private final DashboardCard totalCard = new DashboardCard("Total medicines", Theme.CARD_TOTAL, IconChip.Shape.ROUNDED_RECT);
    private final DashboardCard lowCard = new DashboardCard("Low stock", Theme.CARD_LOW, IconChip.Shape.TRIANGLE);
    private final DashboardCard soonCard = new DashboardCard("Expiring soon", Theme.CARD_SOON, IconChip.Shape.CIRCLE);
    private final DashboardCard salesCard = new DashboardCard("Today's sales", Theme.CARD_SALES, IconChip.Shape.BARS);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel viewPanel = new JPanel(cardLayout);
    private final JLabel viewTitleLabel = new JLabel(OVERVIEW);
    private final Map<String, RoundedButton> navButtons = new LinkedHashMap<>();
    private final SalesChartPanel chartPanel = new SalesChartPanel();
    private final StockDonutPanel donutPanel = new StockDonutPanel();
    private final TopSellingPanel topSellingPanel = new TopSellingPanel();
    private final AttentionPanel attentionPanel = new AttentionPanel();
    private final DefaultTableModel latestSalesModel = newModel("Time", "Item", "Qty", "Amount");
    private final DefaultTableModel todaySalesModel = newModel("Time", "Item", "Qty", "Amount");
    private final JLabel todayTotalLabel = new JLabel("Today: 0.00");

    private final JTextField searchField = new PlaceholderField(22, "Search medicine...");
    private final RoundedButton searchButton = new RoundedButton("Search", RoundedButton.Style.PRIMARY);
    private final RoundedButton addMedicineButton = new RoundedButton("Add Medicine", RoundedButton.Style.PRIMARY);
    private final RoundedButton editButton = new RoundedButton("Edit", RoundedButton.Style.PRIMARY);
    private final RoundedButton deleteButton = new RoundedButton("Delete", RoundedButton.Style.PRIMARY);
    private final RoundedButton sellButton = new RoundedButton("Sell", RoundedButton.Style.PRIMARY);
    private final RoundedButton refreshButton = new RoundedButton("Refresh", RoundedButton.Style.SECONDARY);
    private final RoundedButton reportButton = new RoundedButton("Sales Report", RoundedButton.Style.SECONDARY);

    private final DefaultTableModel inventoryModel = newModel("Name", "Category", "Price", "Quantity", "Expiry", "Status");
    private final JTable inventoryTable = new JTable(inventoryModel);

    private final JTextField saleMedicineField = new JTextField();
    private final JTextField saleQuantityField = new JTextField("1");
    private final RoundedButton addToCartButton = new RoundedButton("Add", RoundedButton.Style.PRIMARY);
    private final RoundedButton removeFromCartButton = new RoundedButton("Remove", RoundedButton.Style.SECONDARY);
    private final RoundedButton checkoutButton = new RoundedButton("Checkout", RoundedButton.Style.PRIMARY);
    private final DefaultTableModel cartModel = newModel("Item", "Qty", "Price");
    private final JTable cartTable = new JTable(cartModel);
    private final JLabel totalLabel = new JLabel("Total: 0.00");

    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel warningLabel = new JLabel(" ");
    private final JLabel savedLabel = new JLabel("Saved automatically");

    public PharmacyFrame(PharmacyInventory inventory, InventoryStorage storage) {
        super("Pharmacy Management System");
        this.inventory = inventory;
        this.storage = storage;
        buildLayout();
        addListeners();
        enableClose();
        refreshAll();
        showView(OVERVIEW);
        setSize(1240, 840);
        setMinimumSize(new Dimension(1200, 720));
        setLocationRelativeTo(null);
    }

    private static DefaultTableModel newModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void buildLayout() {
        getContentPane().setBackground(Theme.PAGE_BACKGROUND);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.PAGE_BACKGROUND);
        content.add(buildHeader(), BorderLayout.NORTH);
        viewPanel.setOpaque(false);
        viewPanel.add(buildOverviewView(), OVERVIEW);
        viewPanel.add(buildMedicinesView(), MEDICINES);
        viewPanel.add(buildSalesView(), SALES);
        content.add(viewPanel, BorderLayout.CENTER);
        content.add(buildStatusBar(), BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR_BACKGROUND);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.HAIRLINE));

        JLabel name = new JLabel("<html>Pharmacy<br>Management</html>");
        name.setFont(Theme.heading(17));
        name.setForeground(Theme.TEXT);
        name.setBorder(BorderFactory.createEmptyBorder(22, 22, 26, 20));
        sidebar.add(name, BorderLayout.NORTH);

        JPanel nav = new JPanel(new GridLayout(0, 1, 0, 6));
        nav.setOpaque(false);
        nav.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        for (String viewName : new String[]{OVERVIEW, MEDICINES, SALES}) {
            RoundedButton button = new RoundedButton(viewName, RoundedButton.Style.NAV);
            button.addActionListener(new NavListener(this, viewName));
            navButtons.put(viewName, button);
            nav.add(button);
        }
        JPanel navHolder = new JPanel(new BorderLayout());
        navHolder.setOpaque(false);
        navHolder.add(nav, BorderLayout.NORTH);
        sidebar.add(navHolder, BorderLayout.CENTER);
        return sidebar;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Theme.HEADER_BACKGROUND);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.HAIRLINE),
                BorderFactory.createEmptyBorder(0, 24, 0, 24)));
        header.setPreferredSize(new Dimension(0, Theme.HEADER_HEIGHT));
        viewTitleLabel.setFont(Theme.TITLE_FONT);
        viewTitleLabel.setForeground(Theme.HEADER_TEXT);
        viewTitleLabel.setPreferredSize(new Dimension(200, 38));
        Ui.styleField(searchField);
        searchField.setBackground(Theme.PAGE_BACKGROUND);
        JPanel middle = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        middle.setOpaque(false);
        middle.add(searchField);
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));
        JLabel dateLabel = new JLabel(date);
        dateLabel.setFont(Theme.BASE_FONT);
        dateLabel.setForeground(Theme.MUTED_TEXT);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 12));
        right.setOpaque(false);
        right.add(dateLabel);
        right.add(new UserChip("Pharmacist"));
        header.add(viewTitleLabel, BorderLayout.WEST);
        header.add(middle, BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel page() {
        JPanel page = new JPanel(new BorderLayout(0, Theme.CARD_GAP));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(14, 21, 4, 21));
        return page;
    }

    private JPanel buildOverviewView() {
        JPanel view = page();
        JPanel cards = new JPanel(new GridLayout(1, 4, Theme.CARD_GAP, 0));
        cards.setOpaque(false);
        cards.add(totalCard);
        cards.add(lowCard);
        cards.add(soonCard);
        cards.add(salesCard);
        view.add(cards, BorderLayout.NORTH);

        JPanel charts = new JPanel(new GridLayout(1, 3, Theme.CARD_GAP, 0));
        charts.setOpaque(false);
        charts.setPreferredSize(new Dimension(0, 270));
        charts.add(titledPanel("Sales this week", chartPanel));
        charts.add(titledPanel("Stock summary", donutPanel));
        charts.add(titledPanel("Top selling", topSellingPanel));

        JTable latestTable = new JTable(latestSalesModel);
        Ui.styleTable(latestTable);
        Ui.setColumnWidths(latestTable, 110, 240, 50, 80);
        JPanel bottom = new JPanel(new GridLayout(1, 2, Theme.CARD_GAP, 0));
        bottom.setOpaque(false);
        bottom.add(titledPanel("Needs attention", attentionPanel));
        bottom.add(titledPanel("Latest sales today", Ui.scroll(latestTable)));

        JPanel rest = new JPanel(new BorderLayout(0, Theme.CARD_GAP));
        rest.setOpaque(false);
        rest.add(charts, BorderLayout.NORTH);
        rest.add(bottom, BorderLayout.CENTER);
        view.add(rest, BorderLayout.CENTER);
        return view;
    }

    private JPanel buildMedicinesView() {
        JPanel view = page();
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.CONTROL_GAP, 0));
        toolbar.setOpaque(false);
        for (RoundedButton button : new RoundedButton[]{addMedicineButton, editButton, deleteButton,
                searchButton, sellButton, refreshButton, reportButton}) {
            toolbar.add(button);
        }
        view.add(toolbar, BorderLayout.NORTH);

        Ui.styleTable(inventoryTable);
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTable.getColumnModel().getColumn(3).setCellRenderer(new PillRenderer(this, true));
        inventoryTable.getColumnModel().getColumn(5).setCellRenderer(new PillRenderer(this, false));
        int[] widths = {240, 120, 80, 110, 110, 130};
        for (int i = 0; i < widths.length; i++) {
            inventoryTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        RoundedPanel card = new RoundedPanel(new BorderLayout(), 6);
        card.add(Ui.scroll(inventoryTable), BorderLayout.CENTER);
        view.add(card, BorderLayout.CENTER);
        return view;
    }

    private JPanel buildSalesView() {
        JPanel view = page();
        JPanel row = new JPanel(new BorderLayout(Theme.CARD_GAP, 0));
        row.setOpaque(false);
        JTable todayTable = new JTable(todaySalesModel);
        Ui.styleTable(todayTable);
        Ui.setColumnWidths(todayTable, 110, 300, 60, 100);
        JPanel today = titledPanel("Today's sales", Ui.scroll(todayTable));
        todayTotalLabel.setFont(Theme.BOLD_FONT);
        todayTotalLabel.setForeground(Theme.TEXT);
        todayTotalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        today.add(todayTotalLabel, BorderLayout.SOUTH);
        row.add(today, BorderLayout.CENTER);
        row.add(buildSalePanel(), BorderLayout.EAST);
        view.add(row, BorderLayout.CENTER);
        return view;
    }

    private JPanel titledPanel(String title, Component body) {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(0, 10), Theme.CARD_PADDING);
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.CARD_TITLE_FONT);
        heading.setForeground(Theme.TEXT);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSalePanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(0, 10), Theme.CARD_PADDING);
        panel.setPreferredSize(new Dimension(340, 0));

        JLabel heading = new JLabel("New sale");
        heading.setFont(Theme.CARD_TITLE_FONT);
        heading.setForeground(Theme.TEXT);

        Ui.styleField(saleMedicineField);
        Ui.styleField(saleQuantityField);
        JLabel quantityLabel = new JLabel("Quantity");
        quantityLabel.setFont(Theme.CARD_LABEL_FONT);
        quantityLabel.setForeground(Theme.MUTED_TEXT);

        JPanel inputs = new JPanel(new GridLayout(4, 1, 0, 8));
        inputs.setOpaque(false);
        inputs.add(heading);
        inputs.add(saleMedicineField);
        JPanel quantityRow = new JPanel(new BorderLayout(10, 0));
        quantityRow.setOpaque(false);
        quantityRow.add(quantityLabel, BorderLayout.WEST);
        quantityRow.add(saleQuantityField, BorderLayout.CENTER);
        inputs.add(quantityRow);
        JPanel cartButtons = new JPanel(new GridLayout(1, 2, Theme.CONTROL_GAP, 0));
        cartButtons.setOpaque(false);
        cartButtons.add(addToCartButton);
        cartButtons.add(removeFromCartButton);
        inputs.add(cartButtons);

        Ui.styleTable(cartTable);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Ui.setColumnWidths(cartTable, 150, 40, 70);

        totalLabel.setFont(Theme.CARD_VALUE_FONT);
        totalLabel.setForeground(Theme.TEXT);
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 8));
        bottom.setOpaque(false);
        bottom.add(totalLabel);
        bottom.add(checkoutButton);

        panel.add(inputs, BorderLayout.NORTH);
        panel.add(Ui.scroll(cartTable), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.PANEL_BACKGROUND);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 24, 8, 24)));
        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);
        statusLabel.setFont(Theme.BASE_FONT);
        statusLabel.setForeground(Theme.TEXT);
        warningLabel.setFont(Theme.BOLD_FONT);
        warningLabel.setForeground(Theme.WARNING_TEXT);
        savedLabel.setFont(Theme.SMALL_FONT);
        savedLabel.setForeground(Theme.MUTED_TEXT);
        left.add(statusLabel);
        left.add(warningLabel);
        bar.add(left, BorderLayout.CENTER);
        bar.add(savedLabel, BorderLayout.EAST);
        return bar;
    }

    public void showView(String name) {
        cardLayout.show(viewPanel, name);
        viewTitleLabel.setText(name);
        for (Map.Entry<String, RoundedButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(name));
        }
    }

    private void addListeners() {
        searchButton.addActionListener(new SearchListener(this, inventory));
        searchField.addActionListener(new SearchListener(this, inventory));
        addMedicineButton.addActionListener(new AddMedicineListener(this, inventory));
        editButton.addActionListener(new EditMedicineListener(this, inventory));
        deleteButton.addActionListener(new DeleteMedicineListener(this, inventory));
        sellButton.addActionListener(new SellListener(this, inventory));
        refreshButton.addActionListener(new RefreshListener(this, inventory));
        reportButton.addActionListener(new SalesReportListener(this, inventory));
        addToCartButton.addActionListener(new AddToCartListener(this, inventory));
        removeFromCartButton.addActionListener(new RemoveFromCartListener(this, inventory));
        checkoutButton.addActionListener(new CheckoutListener(this, inventory));
    }

    private void enableClose() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                storage.saveAsync(inventory.medicineLines(), inventory.salesLines()).join();
                dispose();
                System.exit(0);
            }
        });
    }

    public List<Medicine> getVisibleMedicines() {
        return visibleMedicines;
    }

    public String getSearchText() {
        return searchField.getText().trim();
    }

    public void clearSearch() {
        searchField.setText("");
    }

    public Medicine getSelectedMedicine() {
        int row = inventoryTable.getSelectedRow();
        if (row < 0 || row >= visibleMedicines.size()) {
            return null;
        }
        return visibleMedicines.get(row);
    }

    public void refreshAll() {
        showMedicines(inventory.getAll());
        updateDashboard();
        updateWarnings();
        updateAlerts();
        updateSalesLists();
    }

    private void updateAlerts() {
        List<Medicine> needAttention = new ArrayList<>();
        for (Medicine m : inventory.getAll()) {
            if (m.getStatus() != StockStatus.OK) {
                needAttention.add(m);
            }
        }
        attentionPanel.setMedicines(needAttention);
    }

    private void updateSalesLists() {
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");
        latestSalesModel.setRowCount(0);
        todaySalesModel.setRowCount(0);
        for (SaleRecord s : inventory.todaysSales()) {
            Object[] row = {s.getTime().format(timeFormat), s.getMedicineName(),
                    s.getQuantity(), String.format("%.2f", s.getAmount())};
            todaySalesModel.addRow(row);
            latestSalesModel.insertRow(0, row);
        }
        todayTotalLabel.setText(String.format("Today: %.2f", inventory.todaysTotal()));

        String[] dayNames = new String[7];
        for (int i = 0; i < 7; i++) {
            dayNames[i] = LocalDate.now().minusDays(6 - i).format(DateTimeFormatter.ofPattern("EEE"));
        }
        chartPanel.setData(dayNames, inventory.salesPerDay(7));
        topSellingPanel.setItems(inventory.topSelling(3));
        donutPanel.setCounts(inventory.statusCounts());
    }

    public void showMedicines(List<Medicine> medicines) {
        visibleMedicines.clear();
        visibleMedicines.addAll(medicines);
        inventoryModel.setRowCount(0);
        for (Medicine m : medicines) {
            inventoryModel.addRow(new Object[]{m.getName(), m.getCategory(), String.format("%.2f", m.getPrice()),
                    m.getQuantity(), m.getExpiryDate(), m.getStatus().getLabel()});
        }
    }

    private void updateDashboard() {
        totalCard.setValue(String.valueOf(inventory.size()));
        lowCard.setValue(String.valueOf(inventory.countWithStatus(StockStatus.LOW_STOCK)));
        soonCard.setValue(String.valueOf(inventory.countWithStatus(StockStatus.EXPIRES_SOON)));
        salesCard.setValue(String.format("%.2f", inventory.todaysTotal()));
    }

    private void updateWarnings() {
        int low = inventory.countWithStatus(StockStatus.LOW_STOCK);
        int out = inventory.countWithStatus(StockStatus.OUT_OF_STOCK);
        int soon = inventory.countWithStatus(StockStatus.EXPIRES_SOON);
        int expired = inventory.countWithStatus(StockStatus.EXPIRED);
        if (low + out + soon + expired == 0) {
            warningLabel.setText("No warnings");
        } else {
            warningLabel.setText("Warnings: " + low + " low stock, " + out + " out of stock, "
                    + soon + " expiring soon, " + expired + " expired");
        }
    }

    public String getSaleSearchText() {
        return saleMedicineField.getText().trim();
    }

    public int readSaleQuantity() {
        try {
            return Integer.parseInt(saleQuantityField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number");
        }
    }

    public void clearSaleInputs() {
        saleMedicineField.setText("");
        saleQuantityField.setText("1");
    }

    public List<CartItem> getCart() {
        return cart;
    }

    public int quantityInCart(String name) {
        for (CartItem item : cart) {
            if (item.getName().equalsIgnoreCase(name)) {
                return item.getQuantity();
            }
        }
        return 0;
    }

    public void putInCart(CartItem newItem) {
        for (int i = 0; i < cart.size(); i++) {
            if (cart.get(i).getName().equalsIgnoreCase(newItem.getName())) {
                cart.set(i, newItem);
                refreshCart();
                return;
            }
        }
        cart.add(newItem);
        refreshCart();
    }

    public void removeSelectedCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            throw new IllegalArgumentException("Select an item in the cart first");
        }
        cart.remove(row);
        refreshCart();
    }

    public void clearCart() {
        cart.clear();
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        double total = 0;
        for (CartItem item : cart) {
            cartModel.addRow(new Object[]{item.getName(), item.getQuantity(),
                    String.format("%.2f", item.getLineTotal())});
            total += item.getLineTotal();
        }
        totalLabel.setText(String.format("Total: %.2f", total));
    }

    public Integer askQuantity(String medicineName) {
        String answer = JOptionPane.showInputDialog(this, "Quantity of " + medicineName + " to sell:", "1");
        if (answer == null) {
            return null;
        }
        try {
            return Integer.parseInt(answer.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number");
        }
    }

    public void showSalesReport() {
        StringBuilder report = new StringBuilder();
        report.append("Sales for ").append(LocalDate.now()).append("\n\n");
        List<SaleRecord> today = inventory.todaysSales();
        if (today.isEmpty()) {
            report.append("No sales yet today.\n");
        }
        for (SaleRecord s : today) {
            report.append(String.format("%s   %-24s x%-4d %9.2f%n",
                    s.getTime().toLocalTime(), s.getMedicineName(), s.getQuantity(), s.getAmount()));
        }
        report.append(String.format("%nTotal: %.2f%n", inventory.todaysTotal()));
        JTextArea area = new JTextArea(report.toString(), 14, 50);
        area.setEditable(false);
        area.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Sales Report", JOptionPane.PLAIN_MESSAGE);
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
    }

    public void showError(String message) {
        statusLabel.setText("Error: " + message);
        JOptionPane.showMessageDialog(this, message, "Cannot do that", JOptionPane.WARNING_MESSAGE);
    }

    public boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    public void saveInBackground(String doneMessage) {
        statusLabel.setText(doneMessage);
        savedLabel.setText("Saving...");
        storage.saveAsync(inventory.medicineLines(), inventory.salesLines())
                .thenRun(() -> SwingUtilities.invokeLater(() -> savedLabel.setText("Saved automatically")))
                .exceptionally(error -> {
                    SwingUtilities.invokeLater(() -> savedLabel.setText("Could not save the files"));
                    return null;
                });
    }
}
