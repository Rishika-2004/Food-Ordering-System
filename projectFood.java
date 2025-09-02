import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.DecimalFormat;
import java.net.URL;
import javax.imageio.ImageIO;
import java.io.IOException;

public class projectFood extends JFrame {
    // Main components
    private JPanel cardsPanel;
    private JPanel menuPanel;
    private JPanel cartPanel;
    private JPanel adminPanel;
    private CardLayout cardLayout;

    // Menu components
    private JList<FoodItem> menuList;
    private DefaultListModel<FoodItem> menuModel;
    private JComboBox<String> categoryFilter;

    // Cart components
    private JList<FoodItem> cartList;
    private DefaultListModel<FoodItem> cartModel;
    private JLabel totalLabel;
    private double total = 0.0;

    // Admin components
    private JTextField nameField;
    private JTextField priceField;
    private JTextField categoryField;
    private JTextField imageUrlField;

    // Menu data
    private ArrayList<FoodItem> allItems = new ArrayList<>();
    private final String ADMIN_PASSWORD = "admin123";

    // Background colors
    private final Color MENU_BG_COLOR = new Color(240, 248, 255); // Alice Blue
    private final Color CART_BG_COLOR = new Color(240, 255, 240); // Honeydew
    private final Color ADMIN_BG_COLOR = new Color(255, 240, 245); // Lavender Blush
    private final Color HEADER_BG_COLOR = new Color(70, 130, 180);  // Steel Blue

    public projectFood() {
        // Set up the JFrame
        super("Food Shop System");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Set a gradient background for the main frame
        setContentPane(new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(230, 230, 250); // Lavender
                Color color2 = new Color(176, 224, 230); // Powder Blue
                GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        });

        // Initialize card layout for switching between menu, cart, and admin panels
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);
        cardsPanel.setOpaque(false);

        // Create initial food items
        initializeMenu();

        // Set up the three main panels
        setupMenuPanel();
        setupCartPanel();
        setupAdminPanel();

        // Add panels to card layout
        cardsPanel.add(menuPanel, "menu");
        cardsPanel.add(cartPanel, "cart");
        cardsPanel.add(adminPanel, "admin");

        // Create navigation buttons with a stylish look
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        navPanel.setBackground(HEADER_BG_COLOR);

        JButton menuButton = createStyledButton("Menu", new Color(65, 195, 225));
        JButton cartButton = createStyledButton("Cart", new Color(46, 139, 87));
        JButton adminButton = createStyledButton("Admin", new Color(205, 92, 92));

        menuButton.addActionListener(e -> cardLayout.show(cardsPanel, "menu"));
        cartButton.addActionListener(e -> cardLayout.show(cardsPanel, "cart"));
        adminButton.addActionListener(e -> {
            String password = JOptionPane.showInputDialog(
                this, "Enter admin password:", "Admin Authentication", JOptionPane.PLAIN_MESSAGE);
            if (password != null && password.equals(ADMIN_PASSWORD)) {
                cardLayout.show(cardsPanel, "admin");
            } else if (password != null) {
                JOptionPane.showMessageDialog(this, "Incorrect password!", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Add a logo or title to the header
        JLabel titleLabel = new JLabel("Welcome to the Food Shop", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        navPanel.add(titleLabel);
        navPanel.add(menuButton);
        navPanel.add(cartButton);
        navPanel.add(adminButton);

        // Add components to frame
        setLayout(new BorderLayout());
        add(navPanel, BorderLayout.NORTH);
        add(cardsPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setPreferredSize(new Dimension(120, 40));

        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    /**
     * 
     */
    private void initializeMenu() {
        allItems.add(new FoodItem("Burger", 199.00, "Fast Food",
            "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&h=200"));
        allItems.add(new FoodItem("Pizza", 299.00, "Fast Food",
            "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=300&h=200"));
        allItems.add(new FoodItem("Salad", 100.00, "Healthy",
            "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=300&h=200"));
        allItems.add(new FoodItem("Sushi", 220.00, "Japanese",
            "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=300&h=200"));
        allItems.add(new FoodItem("Pasta", 199.00, "Italian",
            "https://images.unsplash.com/photo-1563379926898-05f4575a45d8?w=300&h=200"));
        allItems.add(new FoodItem("Taco", 150.00, "Mexican",
            "https://images.unsplash.com/photo-1565299543923-37dd37887442?w=300&h=200"));
        allItems.add(new FoodItem("Dumplings", 250.00, "Chinese Dumplings",
            "https://media.istockphoto.com/id/1210846015/photo/korean-dumplings-in-a-traditional-bamboo-steamer-top-view-rustic-old-vintage-black-background.jpg?s=612x612&w=is&k=20&c=mjX8lhTEonkHtB14TgpLhK1JZ_sUg53XM36GOZKuA8g="));   
    }

    private void setupMenuPanel() {
        menuPanel = new JPanel(new BorderLayout(10, 10));
        menuPanel.setBackground(MENU_BG_COLOR);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Add a decorative header
        JLabel menuHeader = new JLabel("Our Delicious Menu", JLabel.CENTER);
        menuHeader.setFont(new Font("Arial", Font.BOLD, 24));
        menuHeader.setForeground(new Color(70, 130, 180));
        menuHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Create menu list with custom renderer
        menuModel = new DefaultListModel<>();
        updateMenuList("All Categories");
        menuList = new JList<>(menuModel);
        menuList.setCellRenderer(new FoodItemRenderer());
        menuList.setFixedCellHeight(100);
        menuList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Add "Add to Cart" button with styling
        JButton addToCartButton = new JButton("Add to Cart");
        addToCartButton.setBackground(new Color(46, 139, 87)); // Sea Green
        addToCartButton.setForeground(Color.WHITE);
        addToCartButton.setFont(new Font("Arial", Font.BOLD, 14));
        addToCartButton.setFocusPainted(false);
        addToCartButton.addActionListener(e -> {
            FoodItem selected = menuList.getSelectedValue();
            if (selected != null) {
                cartModel.addElement(selected);
                total += selected.getPrice();
                updateTotalLabel();

                // Show toast-like message
                JOptionPane.showMessageDialog(
                    this,
                    selected.getName() + " added to cart!",
                    "Added to Cart",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        // Create category filter
        Set<String> categories = new HashSet<>();
        for (FoodItem item : allItems) {
            categories.add(item.getCategory());
        }
        String[] categoryArray = new String[categories.size() + 1];
        categoryArray[0] = "All Categories";
        int i = 1;
        for (String category : categories) {
            categoryArray[i++] = category;
        }

        categoryFilter = new JComboBox<>(categoryArray);
        categoryFilter.setBackground(Color.WHITE);
        categoryFilter.setFont(new Font("Arial", Font.PLAIN, 14));
        categoryFilter.addActionListener(e -> {
            String selected = (String) categoryFilter.getSelectedItem();
            updateMenuList(selected);
        });

        // Add components to panel
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setOpaque(false);
        topPanel.add(new JLabel("Filter by Category:", JLabel.RIGHT), BorderLayout.WEST);
        topPanel.add(categoryFilter, BorderLayout.CENTER);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(menuHeader, BorderLayout.NORTH);
        headerPanel.add(topPanel, BorderLayout.SOUTH);

        menuPanel.add(headerPanel, BorderLayout.NORTH);

        // Create a scroll pane with custom styling
        JScrollPane scrollPane = new JScrollPane(menuList);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180), 1));
        menuPanel.add(scrollPane, BorderLayout.CENTER);
        menuPanel.add(addToCartButton, BorderLayout.SOUTH);
    }

    private void updateMenuList(String selected) {
        menuModel.clear();
        for (FoodItem item : allItems) {
            if (selected.equals("All Categories") || item.getCategory().equals(selected)) {
                menuModel.addElement(item);
            }
        }
    }

    private void setupCartPanel() {
        cartPanel = new JPanel(new BorderLayout(10, 10));
        cartPanel.setBackground(CART_BG_COLOR);
        cartPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Add a decorative header
        JLabel cartHeader = new JLabel("Your Shopping Cart", JLabel.CENTER);
        cartHeader.setFont(new Font("Arial", Font.BOLD, 24));
        cartHeader.setForeground(new Color(46, 139, 87));
        cartHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Create cart list with custom renderer
        cartModel = new DefaultListModel<>();
        cartList = new JList<>(cartModel);
        cartList.setCellRenderer(new FoodItemRenderer());
        cartList.setFixedCellHeight(100);

        // Add checkout and remove buttons with styling
        JButton removeButton = new JButton("Remove Selected");
        removeButton.setBackground(new Color(205, 92, 92)); // Indian Red
        removeButton.setForeground(Color.WHITE);
        removeButton.setFont(new Font("Arial", Font.BOLD, 14));
        removeButton.setFocusPainted(false);
        removeButton.addActionListener(e -> {
            int index = cartList.getSelectedIndex();
            if (index != -1) {
                total -= cartList.getSelectedValue().getPrice();
                cartModel.remove(index);
                updateTotalLabel();
            }
        });

        JButton checkoutButton = new JButton("Checkout");
        checkoutButton.setBackground(new Color(70, 130, 180)); // Steel Blue
        checkoutButton.setForeground(Color.WHITE);
        checkoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        checkoutButton.setFocusPainted(false);
        checkoutButton.addActionListener(e -> {
            if (cartModel.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Your cart is empty!",
                    "Checkout",
                    JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Total: ₹" + new DecimalFormat("0.00").format(total) + "\nProceed with checkout?",
                "Confirm Purchase",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                JOptionPane.showMessageDialog(
                    this,
                    "Thank you for your purchase!\nYour food will be ready shortly.",
                    "Order Confirmed",
                    JOptionPane.INFORMATION_MESSAGE
                );
                cartModel.clear();
                total = 0.0;
                updateTotalLabel();
            }
        });

        // Create total label with styling
        totalLabel = new JLabel("Total: ₹0.00", JLabel.CENTER); // Updated to use rupee sign
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalLabel.setForeground(new Color(46, 139, 87));
        totalLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(46, 139, 87)),
            BorderFactory.createEmptyBorder(10, 0, 10, 0)
        ));

        // Add components to panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(removeButton);
        buttonPanel.add(checkoutButton);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 10));
        bottomPanel.setOpaque(false);
        bottomPanel.add(totalLabel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        cartPanel.add(cartHeader, BorderLayout.NORTH);
        cartPanel.add(new JScrollPane(cartList), BorderLayout.CENTER);
        cartPanel.add(bottomPanel, BorderLayout.SOUTH);
    }

    private void updateTotalLabel() {
        totalLabel.setText("Total: ₹" + new DecimalFormat("0.00").format(total));
    }

    private void setupAdminPanel() {
        adminPanel = new JPanel(new BorderLayout(10, 10));
        adminPanel.setBackground(ADMIN_BG_COLOR);
        adminPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Add a decorative header
        JLabel adminHeader = new JLabel("Admin Control Panel", JLabel.CENTER);
        adminHeader.setFont(new Font("Arial", Font.BOLD, 24));
        adminHeader.setForeground(new Color(205, 92, 92));
        adminHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // Create form for adding new items with improved styling
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(205, 92, 92), 1), "Add New Food Item"));

        nameField = new JTextField();
        priceField = new JTextField();
        categoryField = new JTextField();
        imageUrlField = new JTextField();

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Price:"));
        formPanel.add(priceField);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryField);
        formPanel.add(new JLabel("Image URL:"));
        formPanel.add(imageUrlField);

        JButton addButton = new JButton("Add Item");
        addButton.setBackground(new Color(46, 139, 87)); // Sea Green
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Arial", Font.BOLD, 14));
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> {
            String name = nameField.getText();
            double price;
            String category = categoryField.getText();
            String imageUrl = imageUrlField.getText();

            try {
                price = Double.parseDouble(priceField.getText());
                FoodItem newItem = new FoodItem(name, price, category, imageUrl);
                allItems.add(newItem);
                updateMenuList(categoryFilter.getSelectedItem().toString());
                JOptionPane.showMessageDialog(this, "Item added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                nameField.setText("");
                priceField.setText("");
                categoryField.setText("");
                imageUrlField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid price!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        adminPanel.add(adminHeader, BorderLayout.NORTH);
        adminPanel.add(formPanel, BorderLayout.CENTER);
        adminPanel.add(addButton, BorderLayout.SOUTH);
    }

    // Food item class
    static class FoodItem {
        private String name;
        private double price;
        private String category;
        private String imageUrl;
        private ImageIcon image;

        public FoodItem(String name, double price, String category, String imageUrl) {
            this.name = name;
            this.price = price;
            this.category = category;
            this.imageUrl = imageUrl;
            loadImage();
        }

        private void loadImage() {
            try {
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    URL url = new URL(imageUrl);
                    Image img = ImageIO.read(url);
                    Image resized = img.getScaledInstance(400, 150, Image.SCALE_SMOOTH);
                    image = new ImageIcon(resized);
                }
            } catch (IOException e) {
                System.out.println("Error loading image: " + e.getMessage());
                image = null; // Use a default image if loading fails
            }
        }

        public String getName() { return name; }
        public double getPrice() { return price; }
        public String getCategory() { return category; }
        public ImageIcon getImage() { return image; }

        @Override
        public String toString() {
            return name + " - ₹" + new DecimalFormat("0.00").format(price);
        }
    }

    // Custom list cell renderer for food items
    class FoodItemRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {

            JPanel panel = new JPanel(new BorderLayout(10, 5));
            panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            if (isSelected) {
                panel.setBackground(new Color(173, 216, 230)); // Light blue when selected
            } else {
                panel.setBackground(new Color(255, 255, 240)); // Light cream background
            }

            if (value instanceof FoodItem) {
                FoodItem item = (FoodItem) value;

                JLabel imageLabel = new JLabel();
                if (item.getImage() != null) {
                    imageLabel.setIcon(item.getImage());
                } else {
                    imageLabel.setPreferredSize(new Dimension(400, 150));
                    imageLabel.setText("No Image");
                    imageLabel.setHorizontalAlignment(JLabel.CENTER);
                }

                JPanel infoPanel = new JPanel(new GridLayout(2, 1));
                infoPanel.setOpaque(false);

                JLabel nameLabel = new JLabel(item.getName());
                nameLabel.setFont(new Font("Arial", Font.BOLD, 14));

                JLabel priceLabel = new JLabel("₹" + new DecimalFormat("0.00").format(item.getPrice()) +
                        " - " + item.getCategory());
                priceLabel.setFont(new Font("Arial", Font.PLAIN, 12));

                infoPanel.add(nameLabel);
                infoPanel.add(priceLabel);

                panel.add(imageLabel, BorderLayout.WEST);
                panel.add(infoPanel, BorderLayout.CENTER);
            }

            return panel;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(projectFood::new);
    }
}