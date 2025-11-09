import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.sql.*;
import java.util.*;
import java.util.List;

// -------------------- MAIN CLASS --------------------


public class kosha {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SplashScreen());
    }
}

class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/ecommerce2"; // DB name
    private static final String USER = "root";  // change if needed
    private static final String PASSWORD = "root";  // change if needed

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

// -------------------- SPLASH SCREEN --------------------
class SplashScreen extends JWindow {
    public SplashScreen() {
        ImageIcon splashImage = loadImage("C:\\Users\\hemin\\Desktop\\Ecommerce2\\pics\\30.jpg"); // replace with real path
        JLabel label = new JLabel(splashImage);
        getContentPane().add(label, BorderLayout.CENTER);

        setSize(splashImage.getIconWidth(), splashImage.getIconHeight());
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation((screen.width - getSize().width) / 2, (screen.height - getSize().height) / 2);
        setVisible(true);

        // Timer to close splash and open login
        javax.swing.Timer t = new javax.swing.Timer(3000, ignored -> {
            dispose();
            new LoginWindow();
        });
        t.setRepeats(false);
        t.start();
    }

    private ImageIcon loadImage(String path) {
        ImageIcon icon = new ImageIcon(path);
        if (icon.getIconWidth() == -1) { // if image not found, create blank
            icon = new ImageIcon(new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB));
        }
        return icon;
    }
}

// -------------------- LOGIN WINDOW --------------------
class LoginWindow extends JFrame {
    JTextField userText;
    JPasswordField passText;

    public LoginWindow() {
        setTitle("Login");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main panel styling
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);

        // Title
        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBounds(100, 30, 200, 30);

        // Username label and text field
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setBounds(60, 90, 100, 25);

        userText = new JTextField();
        userText.setBounds(150, 90, 180, 30);
        userText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userText.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true));

        // Password label and text field
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passLabel.setBounds(60, 140, 100, 25);

        passText = new JPasswordField();
        passText.setBounds(150, 140, 180, 30);
        passText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passText.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true));

        // Login button
        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setBounds(140, 200, 120, 35);
        loginButton.setBackground(new Color(245, 245, 245));
        loginButton.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        loginButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                loginButton.setBackground(new Color(230, 230, 230));
            }

            public void mouseExited(MouseEvent e) {
                loginButton.setBackground(new Color(245, 245, 245));
            }
        });

        // Button action
        loginButton.addActionListener(e -> {
            if (authenticate(userText.getText(), new String(passText.getPassword()))) {
                dispose();
                new MainDashboard(userText.getText());
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password");
            }
        });

        // Add components to panel
        panel.add(title);
        panel.add(userLabel);
        panel.add(userText);
        panel.add(passLabel);
        panel.add(passText);
        panel.add(loginButton);

        add(panel);
        setVisible(true);
    }

    private boolean authenticate(String username, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM users WHERE username=? AND password=?"
            );
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database connection failed!");
            ex.printStackTrace();
        }
        return false;
    }
}



// -------------------- PRODUCT CLASS --------------------
class Product {
    int id;
    String name, description, imagePath, category;
    double price;
    int quantity = 0;

    public Product(int id, String name, String description, String imagePath, double price, String category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imagePath = imagePath;
        this.price = price;
        this.category = category;
    }
}

// -------------------- MAIN DASHBOARD --------------------
class MainDashboard extends JFrame {
    List<Product> products = new ArrayList<>();
    List<Product> cart = new ArrayList<>();
    JLabel cartCounterLabel = new JLabel();
    String username;

    public MainDashboard(String username) {
        this.username = username;
        setTitle("E-Commerce Dashboard");
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        JTextField searchBar = new JTextField();
        JButton cartButton = new JButton("Cart");
        cartCounterLabel.setForeground(Color.RED);
        cartCounterLabel.setFont(new Font("Arial", Font.BOLD, 16));
        cartCounterLabel.setText("0");
        JPanel cartPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        cartPanel.add(cartCounterLabel);
        cartPanel.add(cartButton);
        topPanel.add(searchBar, BorderLayout.CENTER);
        topPanel.add(cartPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JPanel productsPanel = new JPanel();
        productsPanel.setLayout(new BoxLayout(productsPanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(productsPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        loadProductsFromDB();
        displayProductsByCategory(productsPanel, products);

        cartButton.addActionListener(e -> new CartWindow(cart, username));

        searchBar.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String text = searchBar.getText().toLowerCase();
                productsPanel.removeAll();
                List<Product> filtered = new ArrayList<>();
                for(Product p : products) {
                    if(p.name.toLowerCase().contains(text) || p.category.toLowerCase().contains(text))
                        filtered.add(p);
                }
                displayProductsByCategory(productsPanel, filtered);
                productsPanel.revalidate();
                productsPanel.repaint();
            }
        });

        setVisible(true);
    }

    private void loadProductsFromDB() {
        try(Connection conn = DBConnection.getConnection()) {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM products");
            while(rs.next()) {
                products.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("imagePath"),
                        rs.getDouble("price"),
                        rs.getString("category")
                ));
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    void displayProductsByCategory(JPanel mainPanel, List<Product> list) {
        mainPanel.removeAll();
        Map<String, List<Product>> catMap = new LinkedHashMap<>();
        for(Product p : list) catMap.computeIfAbsent(p.category, k -> new ArrayList<>()).add(p);

        for(String cat : catMap.keySet()) {
            JLabel catLabel = new JLabel(cat);
            catLabel.setFont(new Font("Arial", Font.BOLD, 22));
            catLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            mainPanel.add(catLabel);

            JPanel rowPanel = new JPanel();
            rowPanel.setLayout(new BoxLayout(rowPanel, BoxLayout.X_AXIS));
            rowPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 20, 10));

            for(Product p : catMap.get(cat)) {
                JPanel pPanel = new JPanel();
                pPanel.setLayout(new BoxLayout(pPanel, BoxLayout.Y_AXIS));
                pPanel.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
                pPanel.setAlignmentY(Component.TOP_ALIGNMENT);

                ImageIcon originalIcon = new ImageIcon(p.imagePath);
                if(originalIcon.getIconWidth() == -1)
                    originalIcon = new ImageIcon(new BufferedImage(120,120,BufferedImage.TYPE_INT_RGB));
                Image scaledImage = originalIcon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                JLabel picLabel = new JLabel(new ImageIcon(scaledImage));
                picLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                JLabel nameLabel = new JLabel("<html><b>"+p.name+"</b><br>₹"+p.price+"</html>");
                nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                JPanel controlPanel = new JPanel();
                JButton minus = new JButton("-");
                JButton plus = new JButton("+");
                JLabel qtyLabel = new JLabel(String.valueOf(p.quantity));
                controlPanel.add(minus); controlPanel.add(qtyLabel); controlPanel.add(plus);
                controlPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

                minus.addActionListener(e -> {
                    if(p.quantity > 0) {
                        p.quantity--;
                        if(p.quantity == 0) cart.remove(p);
                        qtyLabel.setText(String.valueOf(p.quantity));
                        updateCartCounter();
                    }
                });

                plus.addActionListener(e -> {
                    p.quantity++;
                    if(!cart.contains(p)) cart.add(p);
                    qtyLabel.setText(String.valueOf(p.quantity));
                    updateCartCounter();
                });

                pPanel.add(picLabel); pPanel.add(nameLabel); pPanel.add(controlPanel);
                rowPanel.add(pPanel);
            }

            JScrollPane hScroll = new JScrollPane(rowPanel, JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                    JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            hScroll.setPreferredSize(new Dimension(950, 200));
            mainPanel.add(hScroll);
        }

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    void updateCartCounter() {
        int total = 0;
        for(Product p : cart) total += p.quantity;
        cartCounterLabel.setText(String.valueOf(total));
    }
}

// -------------------- CART WINDOW --------------------
class CartWindow extends JFrame {
    public CartWindow(List<Product> cart, String username) {
        setTitle("Your Cart");
        setSize(700, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(panel);
        add(scroll, BorderLayout.CENTER);

        double totalAmount = 0;
        for(Product p : cart) {
            JPanel itemPanel = new JPanel(new BorderLayout());
            ImageIcon originalIcon = new ImageIcon(p.imagePath);
            if(originalIcon.getIconWidth() == -1)
                originalIcon = new ImageIcon(new BufferedImage(80,80,BufferedImage.TYPE_INT_RGB));
            Image scaledImage = originalIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            JLabel pic = new JLabel(new ImageIcon(scaledImage));
            JLabel name = new JLabel(p.name + " x " + p.quantity + " (₹" + (p.price*p.quantity) + ")");
            itemPanel.add(pic, BorderLayout.WEST);
            itemPanel.add(name, BorderLayout.CENTER);
            panel.add(itemPanel);
            totalAmount += p.price*p.quantity;
        }

        double finalTotal = totalAmount;

        JPanel checkoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel totalLabel = new JLabel("Total: ₹" + String.format("%.2f", finalTotal));
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JButton checkoutButton = new JButton("Checkout");

        checkoutButton.addActionListener(e -> {
            dispose();
            new PaymentSelection(cart, username, finalTotal);
        });

        checkoutPanel.add(totalLabel);
        checkoutPanel.add(checkoutButton);
        add(checkoutPanel, BorderLayout.SOUTH);

        setVisible(true);
    }
}

// -------------------- PAYMENT SELECTION --------------------
class PaymentSelection extends JFrame {
    public PaymentSelection(List<Product> cart, String username, double total) {
        setTitle("Select Payment Method");
        setSize(400, 500);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 1, 10, 10));

        add(createButton("Credit/Debit Card", "C:\\Users\\hemin\\Desktop\\Ecommerce2\\pics\\27.jpg",
                () -> new CreditCardPayment(cart, username, total)));
        add(createButton("Net Banking", "C:\\Users\\hemin\\Desktop\\Ecommerce2\\pics\\28.jpg",
                () -> new NetBankingPayment(cart, username, total)));
        add(createButton("UPI", "C:\\Users\\hemin\\Desktop\\Ecommerce2\\pics\\29.jpg",
                () -> new UPIPayment(cart, username, total)));
        add(createButton("KoshaPay Credits", "C:\\Users\\hemin\\Desktop\\Ecommerce2\\pics\\31.jpg",
                () -> new KoshaPay(cart, username, total)));
        add(createButton("Cash on Delivery", "C:\\Users\\hemin\\Desktop\\Ecommerce2\\pics\\32.jpg",
                () -> new CODPayment(cart, username, total)));

        setVisible(true);
    }

    private JButton createButton(String text, String imgPath, Runnable action) {
        ImageIcon icon = new ImageIcon(imgPath);
        Image scaledImg = icon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH); // smaller logo
        icon = new ImageIcon(scaledImg);

        JButton btn = new JButton(text, icon);
        btn.setFont(new Font("Arial", Font.BOLD, 16));
        btn.setHorizontalAlignment(SwingConstants.LEFT); // text beside image
        btn.setIconTextGap(15); // spacing between image and text
        btn.addActionListener(e -> {
            action.run();
            this.dispose();
        });

        return btn;
    }
}


// -------------------- CREDIT/DEBIT CARD --------------------
class CreditCardPayment extends JFrame {
    public CreditCardPayment(List<Product> cart, String username, double total) {
        setTitle("Credit/Debit Card Payment");
        setSize(400, 500);
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        // --- Small logo ---
        ImageIcon originalIcon = new ImageIcon("C:\\Users\\hemin\\Desktop\\Ecommerce2\\pics\\27.jpg");
        Image scaledImg = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        JLabel logo = new JLabel(new ImageIcon(scaledImg));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(logo);
        add(Box.createRigidArea(new Dimension(0, 20)));

        JTextField nameField = new JTextField("Cardholder Name");
        JTextField numberField = new JTextField("Card Number");
        JTextField expiryField = new JTextField("MM/YY");
        JTextField cvvField = new JTextField("CVV");
        JTextField billField = new JTextField("Billing Address");
        JButton payButton = new JButton("Pay ₹" + total);

        nameField.setMaximumSize(new Dimension(300, 30));
        numberField.setMaximumSize(new Dimension(300, 30));
        expiryField.setMaximumSize(new Dimension(300, 30));
        cvvField.setMaximumSize(new Dimension(300, 30));
        billField.setMaximumSize(new Dimension(300, 30));
        payButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(nameField);
        add(numberField);
        add(expiryField);
        add(cvvField);
        add(billField);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(payButton);

        payButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Payment Successful!");
            this.dispose();
        });

        setVisible(true);
    }
}

// -------------------- NET BANKING --------------------
class NetBankingPayment extends JFrame {
    public NetBankingPayment(List<Product> cart, String username, double total) {
        setTitle("Net Banking Payment");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        // --- Small logo ---
        ImageIcon originalIcon = new ImageIcon("C:\\Users\\hemin\\Desktop\\Ecommerce2\\pics\\28.jpg");
        Image scaledImg = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        JLabel logo = new JLabel(new ImageIcon(scaledImg));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(logo);
        add(Box.createRigidArea(new Dimension(0, 20)));

        String[] banks = {"SBI", "HDFC", "ICICI", "Axis Bank", "Kotak"};
        JComboBox<String> bankField = new JComboBox<>(banks);
        JTextField userField = new JTextField("Username/Customer ID");
        JTextField passField = new JTextField("Password");
        JButton otpButton = new JButton("Generate OTP");
        JLabel otpLabel = new JLabel();
        JButton payButton = new JButton("Pay ₹" + total);

        bankField.setMaximumSize(new Dimension(300, 30));
        userField.setMaximumSize(new Dimension(300, 30));
        passField.setMaximumSize(new Dimension(300, 30));
        payButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        otpButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(bankField);
        add(userField);
        add(passField);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(otpButton);
        add(otpLabel);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(payButton);

        otpButton.addActionListener(e -> {
            int otp = new Random().nextInt(9000) + 1000;
            otpLabel.setText("OTP: " + otp);
        });

        payButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Payment Successful!");
            this.dispose();
        });

        setVisible(true);
    }
}

// -------------------- UPI PAYMENT --------------------
class UPIPayment extends JFrame {
    public UPIPayment(List<Product> cart, String username, double total) {
        setTitle("UPI Payment");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        // --- Small logo ---
        ImageIcon originalIcon = new ImageIcon("C:\\Users\\hemin\\Desktop\\Ecommerce2\\pics\\29.jpg");
        Image scaledImg = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        JLabel logo = new JLabel(new ImageIcon(scaledImg));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(logo);
        add(Box.createRigidArea(new Dimension(0, 20)));

        JTextField upiField = new JTextField("UPI ID");
        JButton otpButton = new JButton("Generate OTP");
        JLabel otpLabel = new JLabel();
        JButton payButton = new JButton("Pay ₹" + total);

        upiField.setMaximumSize(new Dimension(300, 30));
        otpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        payButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(upiField);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(otpButton);
        add(otpLabel);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(payButton);

        otpButton.addActionListener(e -> {
            int otp = new Random().nextInt(900000) + 100000;
            otpLabel.setText("OTP: " + otp);
        });

        payButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Payment Successful!");
            this.dispose();
        });

        setVisible(true);
    }
}

// -------------------- KOSHA PAY --------------------
class KoshaPay extends JFrame {
    public KoshaPay(List<Product> cart, String username, double total) {
        setTitle("KoshaPay Credits");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        // --- Small logo ---
        ImageIcon originalIcon = new ImageIcon("C:\\Users\\hemin\\Desktop\\Ecommerce2\\pics\\31.jpg");
        Image scaledImg = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        JLabel logo = new JLabel(new ImageIcon(scaledImg));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(logo);
        add(Box.createRigidArea(new Dimension(0, 20)));

        float balance = 5000f;
        JLabel balanceLabel = new JLabel("Current Balance: ₹" + balance);
        JTextField amountField = new JTextField("Amount to Pay");
        JButton otpButton = new JButton("Generate OTP");
        JLabel otpLabel = new JLabel();
        JButton payButton = new JButton("Pay");

        balanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        amountField.setMaximumSize(new Dimension(300, 30));
        otpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        payButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(balanceLabel);
        add(amountField);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(otpButton);
        add(otpLabel);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(payButton);

        otpButton.addActionListener(e -> {
            int otp = new Random().nextInt(900000) + 100000;
            otpLabel.setText("OTP: " + otp);
        });

        payButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Payment Successful!");
            this.dispose();
        });

        setVisible(true);
    }
}

// -------------------- CASH ON DELIVERY --------------------
class CODPayment extends JFrame {
    public CODPayment(List<Product> cart, String username, double total) {
        setTitle("Cash on Delivery");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        // --- Small logo ---
        ImageIcon originalIcon = new ImageIcon("C:\\Users\\hemin\\Desktop\\Ecommerce2\\pics\\32.jpg");
        Image scaledImg = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        JLabel logo = new JLabel(new ImageIcon(scaledImg));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(logo);
        add(Box.createRigidArea(new Dimension(0, 20)));

        JTextField nameField = new JTextField("Name");
        JTextField addressField = new JTextField("Delivery Address");
        JTextField contactField = new JTextField("Contact Number");
        JButton confirmButton = new JButton("Confirm Order");

        nameField.setMaximumSize(new Dimension(300, 30));
        addressField.setMaximumSize(new Dimension(300, 30));
        contactField.setMaximumSize(new Dimension(300, 30));
        confirmButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(nameField);
        add(addressField);
        add(contactField);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(confirmButton);

        confirmButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Order Placed Successfully!");
            this.dispose();
        });

        setVisible(true);
    }
}
