package javaapplication63;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class MetroManagementSystemAbsolute extends JFrame {

    // ---------- PAGE NAMES ----------
    private static final String PAGE_HOME        = "HOME";
    private static final String PAGE_TICKET      = "TICKET";
    private static final String PAGE_CARD        = "CARD";
    private static final String PAGE_ADMIN       = "ADMIN";
    private static final String PAGE_SIGNIN      = "SIGNIN";
    private static final String PAGE_PAYMENT     = "PAYMENT";
    private static final String PAGE_PAYMENT_OK  = "PAYMENT_OK";
    private static final String PAGE_TICKET_DASH = "TICKET_DASH";

    private CardLayout centerCards;
    private JPanel centerPanel;

    // fonts
    private static final Font TITLE_FONT   = new Font("SansSerif", Font.BOLD, 38);
    private static final Font HEADING_FONT = new Font("SansSerif", Font.BOLD, 26);
    private static final Font TEXT_FONT    = new Font("SansSerif", Font.PLAIN, 20);
    private static final Font BUTTON_FONT  = new Font("SansSerif", Font.BOLD, 20);

    // shared stations list
    private static final String[] STATIONS = {
            "Uttara North", "Uttara Center", "Uttara South", "Pallabi",
            "Mirpur-11", "Mirpur-10", "Kazipara", "Shewrapara",
            "Agargaon", "Bijoy Sarani", "Farmgate", "Karwan Bazar",
            "Shahbagh", "Dhaka University", "Motijheel"
    };

    // ============ PASSENGER REGISTRATION DB (no SQL) ============
    private static int nextPassengerCode = 10001; // for P-10001, P-10002...
    private static final Map<String, Passenger> PASSENGER_DB = new HashMap<>();

    // Passenger ticket history table (Admin + Ticket Dashboard)
    private static final DefaultTableModel PASSENGER_MODEL = new DefaultTableModel(
            new Object[]{"Booking ID", "Passenger ID", "Name", "Phone", "From", "To", "Date", "Type", "Count", "Fare"}, 0
    );
    private static int nextPassengerId = 1; // Booking ID counter

    // Passenger info table (Admin -> Passenger Info tab)
    private static final DefaultTableModel PASSENGER_INFO_MODEL = new DefaultTableModel(
            new Object[]{"Passenger ID", "Name", "Phone", "Address", "Category", "Balance"}, 0
    );

    // in-memory schedule table
    private static final DefaultTableModel SCHEDULE_MODEL = new DefaultTableModel(
            new Object[]{"ID", "Train", "From", "To", "Departure", "Arrival"}, 0
    );
    private static int nextScheduleId = 1;

    // train tracking
    private static String currentStation = STATIONS[0];

    // ---------- ADMIN / EMPLOYEE MANAGEMENT MODELS ----------
    private static final DefaultTableModel EMPLOYEE_MODEL = new DefaultTableModel(
            new Object[]{"Emp ID", "First Name", "Last Name", "Mobile No", "Role"}, 0
    );
    private static final DefaultTableModel ADMIN_EMP_MODEL = new DefaultTableModel(
            new Object[]{"Admin ID", "Emp ID", "First Name", "Last Name", "Mobile No", "Role"}, 0
    );
    private static final DefaultTableModel TRAIN_ASSIGN_MODEL = new DefaultTableModel(
            new Object[]{"Emp ID", "First Name", "Last Name", "Train ID", "Role"}, 0
    );
    private static final DefaultTableModel STATION_ASSIGN_MODEL = new DefaultTableModel(
            new Object[]{"Station No", "Station Name", "City", "Emp ID", "First Name", "Last Name", "Role"}, 0
    );

    // ---------- NEW: FINANCIAL TRANSACTIONS LOG ----------
    private static final DefaultTableModel TRANSACTION_MODEL = new DefaultTableModel(
            new Object[]{"Pay Date", "Amount", "User ID", "User Name", "Ticket ID"}, 0
    );

    private static final Map<String, String> ADMIN_CREDENTIALS = new HashMap<>();
    private static int nextAdminId = 1;
    private static int nextEmployeeId = 1;
    private static int nextStationNo = 101;

    static {
        // Seed one example numeric admin + employee
        String empId = "2";
        String firstName = "Musayeb";
        String lastName = "Hossain";
        String mobile = "012";
        String role = "Admin";

        EMPLOYEE_MODEL.addRow(new Object[]{empId, firstName, lastName, mobile, role});
        ADMIN_EMP_MODEL.addRow(new Object[]{nextAdminId++, empId, firstName, lastName, mobile, role});
        ADMIN_CREDENTIALS.put(empId, "123"); // default admin password
        nextEmployeeId = 3;

        // Built-in admins from your requirement:
        // Samia / 135 and sayma / 123
        ADMIN_CREDENTIALS.put("Samia", "135");
        ADMIN_CREDENTIALS.put("sayma", "123");

        // Also add them as employees so profile/employee list looks nice
        EMPLOYEE_MODEL.addRow(new Object[]{"Samia", "Samia", "", "", "Admin"});
        ADMIN_EMP_MODEL.addRow(new Object[]{nextAdminId++, "Samia", "Samia", "", "", "Admin"});

        EMPLOYEE_MODEL.addRow(new Object[]{"sayma", "sayma", "", "", "Admin"});
        ADMIN_EMP_MODEL.addRow(new Object[]{nextAdminId++, "sayma", "sayma", "", "", "Admin"});

        // Example staff assignment
        TRAIN_ASSIGN_MODEL.addRow(new Object[]{"3", "Mr", "Train", "701", "Train Operator"});
        TRAIN_ASSIGN_MODEL.addRow(new Object[]{"4", "Mr", "Conductor", "701", "Train Conductor"});

        // Example station staff assignment
        STATION_ASSIGN_MODEL.addRow(new Object[]{
                nextStationNo++, "Kamalapur Railway Station", "Dhaka",
                "5", "Mr", "Station", "Station Staff"
        });
    }

    // ===== payment flow state =====
    private JLabel unpaidTicketsLabel;
    private JLabel totalDueLabel;
    private JLabel paymentSuccessAmountLabel;

    private String   pendingPid;
    private Passenger pendingPassenger;
    private String   pendingFrom;
    private String   pendingTo;
    private String   pendingDate;
    private String   pendingType;
    private int      pendingCount;
    private double   pendingFare;

    // ===== Admin session UI references =====
    private String loggedInAdminEmpId;
    private JLabel adminWelcomeLabel;
    private JLabel adminProfileAdminIdValue;
    private JLabel adminProfileEmpIdValue;
    private JLabel adminProfileNameValue;
    private JLabel adminProfileRoleValue;
    private JLabel adminProfileMobileValue;

    // ========== CONSTRUCTOR ==========
    public MetroManagementSystemAbsolute() {
        setTitle("Bangladesh Metro Rail Management System");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ---------- COLORFUL BACKGROUND PANEL ----------
        GradientPanel root = new GradientPanel(
                new Color(135, 206, 250),
                new Color(193, 225, 193));
        root.setLayout(null);
        setContentPane(root);

        // ---------- TOP TITLE ----------
        JLabel title = new JLabel("Bangladesh Metro Rail Management System");
        title.setFont(TITLE_FONT);
        title.setForeground(Color.WHITE);
        title.setBounds(40, 20, 900, 45);
        root.add(title);

        JLabel subtitle = new JLabel("Dhaka Mass Rapid Transit • Line-6");
        subtitle.setFont(TEXT_FONT);
        subtitle.setForeground(Color.WHITE);
        subtitle.setBounds(40, 70, 500, 30);
        root.add(subtitle);

        // ---------- LEFT MENU ----------
        JPanel menuPanel = new JPanel(null);
        menuPanel.setOpaque(true);
        menuPanel.setBackground(new Color(255, 255, 255, 230));
        menuPanel.setBounds(30, 120, 260, 520);
        root.add(menuPanel);

        JLabel menuTitle = new JLabel("BD METRO", SwingConstants.CENTER);
        menuTitle.setFont(HEADING_FONT);
        menuTitle.setForeground(new Color(0, 102, 0));
        menuTitle.setBounds(20, 15, 220, 35);
        menuPanel.add(menuTitle);

        JButton signinBtn = createMenuButton("👤 Passenger Sign-In");
        JButton homeBtn   = createMenuButton("🏠 Dashboard");
        JButton ticketBtn = createMenuButton("🎫 Ticket Booking");
        JButton cardBtn   = createMenuButton("💳 Smart Card");
        JButton adminBtn  = createMenuButton("🛠 Admin Panel");
        JButton exitBtn   = createMenuButton("⛔ Exit");

        signinBtn.setBounds(20, 70, 220, 45);
        homeBtn.setBounds(20, 125, 220, 45);
        ticketBtn.setBounds(20, 180, 220, 45);
        cardBtn.setBounds(20, 235, 220, 45);
        adminBtn.setBounds(20, 290, 220, 45);
        exitBtn.setBounds(20, 345, 220, 45);

        menuPanel.add(signinBtn);
        menuPanel.add(homeBtn);
        menuPanel.add(ticketBtn);
        menuPanel.add(cardBtn);
        menuPanel.add(adminBtn);
        menuPanel.add(exitBtn);

        exitBtn.addActionListener(e -> System.exit(0));

        // ---------- CENTER PAGES ----------
        centerCards = new CardLayout();
        centerPanel = new JPanel(centerCards);
        centerPanel.setOpaque(false);
        centerPanel.setBounds(310, 120, 860, 520);
        root.add(centerPanel);

        centerPanel.add(createPassengerSignInPage(),     PAGE_SIGNIN);
        centerPanel.add(createHomePage(),               PAGE_HOME);
        centerPanel.add(createTicketPage(),             PAGE_TICKET);
        centerPanel.add(createCardPage(),               PAGE_CARD);
        centerPanel.add(createAdminPage(),              PAGE_ADMIN);
        centerPanel.add(createPaymentGatewayPage(),      PAGE_PAYMENT);
        centerPanel.add(createPaymentConfirmationPage(), PAGE_PAYMENT_OK);
        centerPanel.add(createTicketDashboardPage(),     PAGE_TICKET_DASH);

        signinBtn.addActionListener(e -> centerCards.show(centerPanel, PAGE_SIGNIN));
        homeBtn.addActionListener(e   -> centerCards.show(centerPanel, PAGE_HOME));
        ticketBtn.addActionListener(e -> centerCards.show(centerPanel, PAGE_TICKET));
        cardBtn.addActionListener(e   -> centerCards.show(centerPanel, PAGE_CARD));
        adminBtn.addActionListener(e  -> centerCards.show(centerPanel, PAGE_ADMIN));

        centerCards.show(centerPanel, PAGE_HOME);
    }

    // ---------- GRADIENT BACKGROUND PANEL ----------
    private static class GradientPanel extends JPanel {
        private final Color c1, c2;
        public GradientPanel(Color c1, Color c2) {
            this.c1 = c1; this.c2 = c2;
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, c1, 0, h, c2);
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(255, 255, 255, 80));
            for (int i = 0; i < w; i += 80) {
                int buildingHeight = 30 + (i % 100);
                g2.fillRect(i + 20, 100 - buildingHeight, 40, buildingHeight);
            }
        }
    }

    private JButton createMenuButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BUTTON_FONT);
        b.setFocusPainted(false);
        b.setBackground(new Color(250, 250, 255));
        b.setBorder(BorderFactory.createLineBorder(new Color(0, 102, 102)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ========== PASSENGER SIGN-IN PAGE + DASHBOARD ==========

    private JPanel createPassengerSignInPage() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(true);
        p.setBackground(new Color(255, 255, 240, 230));
        p.setBorder(new EmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        JLabel dashTitle = new JLabel("Dashboard Overview");
        dashTitle.setFont(HEADING_FONT);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        p.add(dashTitle, gbc);

        row++;

        JPanel dashPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        dashPanel.setOpaque(false);

        JLabel regCountLabel = new JLabel("", SwingConstants.CENTER);
        JLabel bookingCountLabel = new JLabel("", SwingConstants.CENTER);
        JLabel stationLabel = new JLabel("", SwingConstants.CENTER);

        regCountLabel.setFont(TEXT_FONT);
        bookingCountLabel.setFont(TEXT_FONT);
        stationLabel.setFont(TEXT_FONT);

        JPanel card1 = new JPanel(new BorderLayout());
        card1.setBackground(new Color(230, 248, 255));
        card1.setBorder(BorderFactory.createTitledBorder("Registered Passengers"));
        card1.add(regCountLabel, BorderLayout.CENTER);

        JPanel card2 = new JPanel(new BorderLayout());
        card2.setBackground(new Color(230, 255, 240));
        card2.setBorder(BorderFactory.createTitledBorder("Total Bookings"));
        card2.add(bookingCountLabel, BorderLayout.CENTER);

        JPanel card3 = new JPanel(new BorderLayout());
        card3.setBackground(new Color(245, 235, 255));
        card3.setBorder(BorderFactory.createTitledBorder("Current Station"));
        card3.add(stationLabel, BorderLayout.CENTER);

        dashPanel.add(card1);
        dashPanel.add(card2);
        dashPanel.add(card3);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.weightx = 1.0; gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        p.add(dashPanel, gbc);

        Timer dashTimer = new Timer(1000, e -> {
            regCountLabel.setText(String.valueOf(PASSENGER_INFO_MODEL.getRowCount()));
            bookingCountLabel.setText(String.valueOf(PASSENGER_MODEL.getRowCount()));
            stationLabel.setText(currentStation);
        });
        dashTimer.start();

        row++;
        gbc.gridwidth = 2;
        JLabel title = new JLabel("Passenger Registration (Sign-In)");
        title.setFont(HEADING_FONT);
        gbc.gridx = 0; gbc.gridy = row;
        p.add(title, gbc);

        gbc.gridwidth = 1;

        JLabel nameL = new JLabel("Name:");       nameL.setFont(TEXT_FONT);
        JLabel phoneL = new JLabel("Phone:");     phoneL.setFont(TEXT_FONT);
        JLabel addrL = new JLabel("Address:");    addrL.setFont(TEXT_FONT);
        JLabel catL  = new JLabel("Category:");   catL.setFont(TEXT_FONT);

        JTextField nameField   = new JTextField(22);
        JTextField phoneField  = new JTextField(22);
        JTextField addrField   = new JTextField(22);
        JComboBox<String> catBox = new JComboBox<>(new String[]{
                "Regular", "Student", "Senior Citizen"
        });

        nameField.setFont(TEXT_FONT);
        phoneField.setFont(TEXT_FONT);
        addrField.setFont(TEXT_FONT);
        catBox.setFont(TEXT_FONT);

        Color fieldBg = new Color(255, 255, 255);
        nameField.setBackground(fieldBg);
        phoneField.setBackground(fieldBg);
        addrField.setBackground(fieldBg);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(nameL, gbc);
        gbc.gridx = 1;               p.add(nameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(phoneL, gbc);
        gbc.gridx = 1;               p.add(phoneField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(addrL, gbc);
        gbc.gridx = 1;               p.add(addrField,	gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(catL, gbc);
        gbc.gridx = 1;               p.add(catBox,	gbc);

        JButton regBtn   = new JButton("Register & Get Passenger ID");
        JButton clearBtn = new JButton("Clear");
        JButton exitBtn  = new JButton("Exit");
        regBtn.setFont(BUTTON_FONT);
        clearBtn.setFont(BUTTON_FONT);
        exitBtn.setFont(BUTTON_FONT);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setOpaque(false);
        btnPanel.add(regBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(exitBtn);

        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.weighty = 0;
        p.add(btnPanel, gbc);

        JTextArea infoArea = new JTextArea(2, 70);
        infoArea.setFont(TEXT_FONT);
        infoArea.setEditable(false);
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoArea.setBackground(new Color(250, 255, 255));
        infoArea.setBorder(BorderFactory.createTitledBorder("Your Registration Details"));

        JScrollPane infoScroll = new JScrollPane(infoArea);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        p.add(infoScroll, gbc);

        nameField.addActionListener(e -> phoneField.requestFocusInWindow());
        phoneField.addActionListener(e -> addrField.requestFocusInWindow());
        addrField.addActionListener(e -> catBox.requestFocusInWindow());

        exitBtn.addActionListener(e -> centerCards.show(centerPanel, PAGE_TICKET));

        clearBtn.addActionListener(e -> {
            nameField.setText("");
            phoneField.setText("");
            addrField.setText("");
            catBox.setSelectedIndex(0);
            infoArea.setText("");
        });

        regBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter passenger name.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            String phone = phoneField.getText().trim();
            String addr = addrField.getText().trim();
            String cat = (String) catBox.getSelectedItem();

            String pid = "P-" + (nextPassengerCode++);

            Passenger pass = new Passenger(pid, name, phone, addr, cat, 0.0);
            PASSENGER_DB.put(pid, pass);

            PASSENGER_INFO_MODEL.addRow(new Object[]{
                    pid, name, phone, addr, cat,
                    String.format("%.2f", pass.balance)
            });

            infoArea.setText("Registration Successful!\n");
            infoArea.append("Passenger ID: " + pid + " | Name: " + name +
                    " | Category: " + cat);
        });

        return p;
    }

    // ========== HOME PAGE ==========

    private JPanel createHomePage() {
        JPanel p = new JPanel(null);
        p.setOpaque(false);

        JLabel heading = new JLabel("Welcome to Bangladesh Metro Rail");
        heading.setFont(HEADING_FONT);
        heading.setForeground(new Color(0, 77, 64));
        heading.setBounds(20, 10, 650, 35);
        p.add(heading);

        JLabel info = new JLabel("Fast • Safe • Modern — Watch the metro move along Line-6.");
        info.setFont(TEXT_FONT);
        info.setForeground(Color.BLACK);
        info.setBounds(20, 50, 750, 30);
        p.add(info);

        MetroAnimationPanel anim = new MetroAnimationPanel();
        anim.setBounds(20, 100, 820, 380);
        p.add(anim);

        return p;
    }

    private static class MetroAnimationPanel extends JPanel {
        private int trainX = -350;
        private int stationIndex = 0;
        private final String[] stations = STATIONS;
        private final Timer timer;

        public MetroAnimationPanel() {
            setOpaque(false);
            timer = new Timer(30, e -> {
                int width = getWidth();
                if (width <= 0) width = 800;
                int trainWidth = 280;
                trainX += 4;
                if (trainX > width) {
                    trainX = -trainWidth;
                    stationIndex = (stationIndex + 1) % stations.length;
                    currentStation = stations[stationIndex];
                }
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int trackY = h / 2 + 40;

            g2.setColor(new Color(215, 215, 215));
            g2.fillRect(0, trackY - 10, w, 20);

            g2.setColor(new Color(190, 190, 190));
            for (int x = 40; x < w; x += 140) {
                g2.fillRoundRect(x, trackY, 30, 70, 10, 10);
            }

            g2.setColor(new Color(210, 235, 210));
            g2.fillRect(0, trackY + 70, w, h - trackY - 70);
            g2.setColor(new Color(160, 200, 160));
            for (int x = 50; x < w; x += 120) {
                g2.fillOval(x, trackY + 40, 40, 40);
                g2.setColor(new Color(120, 160, 120));
                g2.drawLine(x + 20, trackY + 40, x + 20, trackY + 80);
                g2.setColor(new Color(160, 200, 160));
            }

            int trainY = trackY - 80;
            int bodyW = 280;
            int bodyH = 60;

            g2.setColor(new Color(230, 230, 230));
            g2.fillRoundRect(trainX, trainY, bodyW, bodyH, 20, 20);

            g2.setColor(new Color(25, 135, 84));
            g2.fillRoundRect(trainX, trainY, 80, bodyH, 20, 20);
            g2.setColor(new Color(220, 53, 69));
            g2.fillRoundRect(trainX, trainY + 35, 80, 25, 0, 0);

            g2.setColor(new Color(70, 70, 70));
            g2.fillRoundRect(trainX + 15, trainY + 10, 60, 25, 10, 10);
            g2.setColor(new Color(180, 180, 180));
            for (int i = 0; i < 4; i++) {
                g2.fillRoundRect(trainX + 90 + i * 45, trainY + 15, 30, 22, 6, 6);
            }

            g2.setColor(new Color(40, 40, 40));
            for (int i = 0; i < 4; i++) {
                g2.fillOval(trainX + 40 + i * 55, trainY + bodyH - 5, 18, 18);
            }

            g2.setFont(HEADING_FONT);
            g2.setColor(new Color(0, 77, 64));
            g2.drawString("Current Station: " + stations[stationIndex], 20, h - 20);
        }
    }

    // ========== TICKET PAGE ==========

    private JPanel createTicketPage() {
        JPanel p = new JPanel();
        p.setOpaque(true);
        p.setBackground(new Color(235, 250, 255, 235));
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Ticket Booking");
        title.setFont(HEADING_FONT);
        p.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lPID = new JLabel("Passenger ID:");
        lPID.setFont(TEXT_FONT);
        JTextField passengerIdField = new JTextField(20);
        passengerIdField.setFont(TEXT_FONT);
        passengerIdField.setBackground(Color.WHITE);

        JComboBox<String> fromBox = new JComboBox<>(STATIONS);
        JComboBox<String> toBox   = new JComboBox<>(STATIONS);
        JTextField dateField      = new JTextField("2025-01-01", 12);
        String[] types = {"Regular", "Student", "Senior Citizen"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        JSpinner countSpinner     = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

        JTextField nameField  = new JTextField(20);
        JTextField phoneField = new JTextField(20);

        fromBox.setFont(TEXT_FONT);
        toBox.setFont(TEXT_FONT);
        dateField.setFont(TEXT_FONT);
        typeBox.setFont(TEXT_FONT);
        countSpinner.setFont(TEXT_FONT);
        nameField.setFont(TEXT_FONT);
        phoneField.setFont(TEXT_FONT);

        Color fieldBg = new Color(255, 255, 255);
        nameField.setBackground(fieldBg);
        phoneField.setBackground(fieldBg);
        dateField.setBackground(fieldBg);

        JLabel lName  = new JLabel("Passenger Name:");  lName.setFont(TEXT_FONT);
        JLabel lPhone = new JLabel("Phone:");           lPhone.setFont(TEXT_FONT);
        JLabel l1 = new JLabel("From Station:");        l1.setFont(TEXT_FONT);
        JLabel l2 = new JLabel("To Station:");          l2.setFont(TEXT_FONT);
        JLabel l3 = new JLabel("Journey Date:");        l3.setFont(TEXT_FONT);
        JLabel l4 = new JLabel("Passenger Type:");      l4.setFont(TEXT_FONT);
        JLabel l5 = new JLabel("Passengers:");          l5.setFont(TEXT_FONT);

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; form.add(lPID, gbc);
        gbc.gridx = 1;               form.add(passengerIdField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(lName, gbc);
        gbc.gridx = 1;               form.add(nameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(lPhone, gbc);
        gbc.gridx = 1;               form.add(phoneField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(l1, gbc);
        gbc.gridx = 1;               form.add(fromBox,	gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(l2, gbc);
        gbc.gridx = 1;               form.add(toBox, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(l3, gbc);
        gbc.gridx = 1;               form.add(dateField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(l4, gbc);
        gbc.gridx = 1;               form.add(typeBox,	gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(l5,	gbc);
        gbc.gridx = 1;               form.add(countSpinner, gbc);

        JButton calcBtn  = new JButton("Calculate Fare");
        JButton bookBtn  = new JButton("Proceed to Payment");
        JButton clearBtn = new JButton("Clear");
        JButton exitBtn  = new JButton("Exit");
        calcBtn.setFont(BUTTON_FONT);
        bookBtn.setFont(BUTTON_FONT);
        clearBtn.setFont(BUTTON_FONT);
        exitBtn.setFont(BUTTON_FONT);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setOpaque(false);
        btnPanel.add(calcBtn);
        btnPanel.add(bookBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(exitBtn);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        form.add(btnPanel,	gbc);

        JTextArea result = new JTextArea(7, 32);
        result.setFont(TEXT_FONT);
        result.setEditable(false);
        result.setBackground(new Color(255, 255, 250));
        result.setBorder(BorderFactory.createTitledBorder("Booking Details"));
        row++;
        gbc.gridx = 0; gbc.gridy = row;	gbc.gridwidth = 2;
        form.add(new JScrollPane(result), gbc);

        p.add(form, BorderLayout.CENTER);

        passengerIdField.addActionListener(e -> nameField.requestFocusInWindow());
        nameField.addActionListener(e -> phoneField.requestFocusInWindow());
        phoneField.addActionListener(e -> dateField.requestFocusInWindow());
        dateField.addActionListener(e -> countSpinner.requestFocusInWindow());

        exitBtn.addActionListener(e -> centerCards.show(centerPanel, PAGE_CARD));

        clearBtn.addActionListener(e -> {
            passengerIdField.setText("");
            nameField.setText("");
            phoneField.setText("");
            dateField.setText("2025-01-01");
            fromBox.setSelectedIndex(0);
            toBox.setSelectedIndex(0);
            typeBox.setSelectedIndex(0);
            countSpinner.setValue(1);
            result.setText("");
        });

        calcBtn.addActionListener(e -> {
            String pid = passengerIdField.getText().trim();
            if (pid.isEmpty() || !PASSENGER_DB.containsKey(pid)) {
                JOptionPane.showMessageDialog(this,
                        "Invalid Passenger ID.\nPlease register first in Passenger Sign-In.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Passenger pass = PASSENGER_DB.get(pid);
            nameField.setText(pass.name);
            phoneField.setText(pass.phone);
            typeBox.setSelectedItem(pass.category);

            int d = Math.abs(fromBox.getSelectedIndex() - toBox.getSelectedIndex());
            if (d == 0) {
                JOptionPane.showMessageDialog(this, "Source and destination cannot be same.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double base = 20;
            double perStation = 5;
            int n = (Integer) countSpinner.getValue();
            String type = (String) typeBox.getSelectedItem();

            double singleBaseFare = base + d * perStation;
            double disc = 0;
            if ("Student".equals(type)) disc = 0.25;
            else if ("Senior Citizen".equals(type)) disc = 0.15;

            double singleAfterDiscount = singleBaseFare * (1 - disc);
            double totalFare = singleAfterDiscount * n;

            result.setText("");
            result.append("Passenger ID        : " + pid + "\n");
            result.append("Passenger Name      : " + pass.name + "\n");
            result.append("Fare per Passenger  : " + String.format("%.2f", singleAfterDiscount) + " BDT\n");
            result.append("Passengers          : " + n + "\n");
            result.append("TOTAL FARE          : " + String.format("%.2f", totalFare) + " BDT\n");
            result.append("----------------------------------------\n");
            result.append("Distance            : " + d + " stations\n");
            result.append("Type                : " + type + "\n");
            result.append("Date                : " + dateField.getText() + "\n");
        });

        bookBtn.addActionListener(e -> {
            String pid = passengerIdField.getText().trim();
            if (pid.isEmpty() || !PASSENGER_DB.containsKey(pid)) {
                JOptionPane.showMessageDialog(this,
                        "Invalid Passenger ID.\nPlease register first in Passenger Sign-In.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Passenger pass = PASSENGER_DB.get(pid);
            nameField.setText(pass.name);
            phoneField.setText(pass.phone);
            typeBox.setSelectedItem(pass.category);

            int d = Math.abs(fromBox.getSelectedIndex() - toBox.getSelectedIndex());
            if (d == 0) {
                JOptionPane.showMessageDialog(this, "Source and destination cannot be same.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double base = 20;
            double perStation = 5;
            int n = (Integer) countSpinner.getValue();
            String type = (String) typeBox.getSelectedItem();

            double singleBaseFare = base + d * perStation;
            double disc = 0;
            if ("Student".equals(type)) disc = 0.25;
            else if ("Senior Citizen".equals(type)) disc = 0.15;
            double singleAfterDiscount = singleBaseFare * (1 - disc);
            double totalFare = singleAfterDiscount * n;

            pendingPid       = pid;
            pendingPassenger = pass;
            pendingFrom      = (String) fromBox.getSelectedItem();
            pendingTo        = (String) toBox.getSelectedItem();
            pendingDate      = dateField.getText().trim();
            pendingType      = type;
            pendingCount     = n;
            pendingFare      = totalFare;

            updatePaymentGatewayView();
            centerCards.show(centerPanel, PAGE_PAYMENT);
        });

        return p;
    }

    private static void updatePassengerInfoBalanceRow(String pid, double newBalance) {
        for (int i = 0; i < PASSENGER_INFO_MODEL.getRowCount(); i++) {
            Object v = PASSENGER_INFO_MODEL.getValueAt(i, 0);
            if (v != null && v.toString().equals(pid)) {
                PASSENGER_INFO_MODEL.setValueAt(String.format("%.2f", newBalance), i, 5);
                break;
            }
        }
    }

    private void updatePaymentGatewayView() {
        if (unpaidTicketsLabel == null || totalDueLabel == null) return;

        if (pendingPassenger == null) {
            unpaidTicketsLabel.setText("You have no unpaid tickets.");
            totalDueLabel.setText("Total Due: 0 BDT");
        } else {
            String html = "<html>Your Unpaid Ticket:<br>" +
                    "Passenger: <b>" + pendingPassenger.name + "</b><br>" +
                    "Route: " + pendingFrom + " → " + pendingTo + "<br>" +
                    "Date: " + pendingDate + "<br>" +
                    "Passengers: " + pendingCount + "</html>";
            unpaidTicketsLabel.setText(html);
            totalDueLabel.setText(String.format("Total Due: %.2f BDT", pendingFare));
        }
    }

    // ========== SMART CARD PAGE ==========

    private JPanel createCardPage() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(true);
        p.setBackground(new Color(255, 250, 255, 235));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Metro Smart Card / Recharge");
        title.setFont(HEADING_FONT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        p.add(title,	gbc);

        gbc.gridwidth = 1;

        JLabel pidL = new JLabel("Passenger ID:"); pidL.setFont(TEXT_FONT);
        JTextField pidField = new JTextField(20);
        pidField.setFont(TEXT_FONT);
        pidField.setBackground(Color.WHITE);

        JLabel l1 = new JLabel("Card Number:"); l1.setFont(TEXT_FONT);
        JLabel l2 = new JLabel("Holder Name:"); l2.setFont(TEXT_FONT);
        JLabel l3 = new JLabel("Recharge Amount (BDT):"); l3.setFont(TEXT_FONT);

        JTextField cardField  = new JTextField(20);
        JTextField nameField  = new JTextField(20);
        JSpinner amountSpin   = new JSpinner(new SpinnerNumberModel(100, 50, 5000, 50));
        cardField.setFont(TEXT_FONT);
        nameField.setFont(TEXT_FONT);
        amountSpin.setFont(TEXT_FONT);

        cardField.setBackground(Color.WHITE);
        nameField.setBackground(Color.WHITE);

        JLabel balanceLabel = new JLabel("Current Balance: (enter Passenger ID and Check)");
        balanceLabel.setFont(TEXT_FONT);

        JButton checkBtn    = new JButton("Check Balance");
        JButton rechargeBtn = new JButton("Recharge");
        JButton clearBtn    = new JButton("Clear");
        JButton exitBtn     = new JButton("Exit");
        checkBtn.setFont(BUTTON_FONT);
        rechargeBtn.setFont(BUTTON_FONT);
        clearBtn.setFont(BUTTON_FONT);
        exitBtn.setFont(BUTTON_FONT);

        int row = 1;
        gbc.gridx = 0; gbc.gridy = row; p.add(pidL, gbc);
        gbc.gridx = 1;               p.add(pidField,	gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(l1, gbc);
        gbc.gridx = 1;               p.add(cardField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(l2, gbc);
        gbc.gridx = 1;               p.add(nameField,	gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(l3, gbc);
        gbc.gridx = 1;               p.add(amountSpin,	gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        p.add(balanceLabel, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setOpaque(false);
        btnPanel.add(checkBtn);
        btnPanel.add(rechargeBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(exitBtn);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        p.add(btnPanel, gbc);

        pidField.addActionListener(e -> cardField.requestFocusInWindow());
        cardField.addActionListener(e -> nameField.requestFocusInWindow());

        exitBtn.addActionListener(e -> centerCards.show(centerPanel, PAGE_HOME));

        clearBtn.addActionListener(e -> {
            pidField.setText("");
            cardField.setText("");
            nameField.setText("");
            amountSpin.setValue(100);
            balanceLabel.setText("Current Balance: (enter Passenger ID and Check)");
        });

        checkBtn.addActionListener(e -> {
            String pid = pidField.getText().trim();
            if (pid.isEmpty() || !PASSENGER_DB.containsKey(pid)) {
                JOptionPane.showMessageDialog(this,
                        "Invalid Passenger ID.\nPlease register first.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Passenger pass = PASSENGER_DB.get(pid);
            nameField.setText(pass.name);
            balanceLabel.setText("Current Balance: " + String.format("%.2f", pass.balance) + " BDT");
        });

        rechargeBtn.addActionListener(e -> {
            String pid = pidField.getText().trim();
            if (pid.isEmpty() || !PASSENGER_DB.containsKey(pid)) {
                JOptionPane.showMessageDialog(this,
                        "Invalid Passenger ID.\nPlease register first.",
                        "Error",	JOptionPane.ERROR_MESSAGE);
                return;
            }
            Passenger pass = PASSENGER_DB.get(pid);
            double amount = ((Number) amountSpin.getValue()).doubleValue();
            pass.balance += amount;
            updatePassengerInfoBalanceRow(pid, pass.balance);
            balanceLabel.setText("Current Balance: " + String.format("%.2f", pass.balance) + " BDT");
            JOptionPane.showMessageDialog(this,
                    "Recharge successful!\nNew Balance: " +
                            String.format("%.2f", pass.balance) + " BDT",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        return p;
    }

    // ========== ADMIN PAGE (SIGNUP + LOGIN + DASHBOARD) ==========

    private JPanel createAdminPage() {
        CardLayout adminCL = new CardLayout();
        JPanel root = new JPanel(adminCL);
        root.setOpaque(false);

        // LOGIN PANEL
        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setOpaque(true);
        loginPanel.setBackground(new Color(240, 248, 255, 235));
        loginPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel loginTitle = new JLabel("Admin Login");
        loginTitle.setFont(HEADING_FONT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        loginPanel.add(loginTitle,	gbc);

        gbc.gridwidth = 1;
        JLabel empIdL = new JLabel("Employee ID:"); empIdL.setFont(TEXT_FONT);
        JLabel passL = new JLabel("Admin Password:"); passL.setFont(TEXT_FONT);
        JTextField empIdFieldLogin = new JTextField(15);
        JPasswordField passFieldLogin = new JPasswordField(15);
        empIdFieldLogin.setFont(TEXT_FONT);
        passFieldLogin.setFont(TEXT_FONT);

        gbc.gridx = 0; gbc.gridy = 1; loginPanel.add(empIdL, gbc);
        gbc.gridx = 1; loginPanel.add(empIdFieldLogin, gbc);
        gbc.gridx = 0; gbc.gridy = 2; loginPanel.add(passL, gbc);
        gbc.gridx = 1; loginPanel.add(passFieldLogin,	gbc);

        JButton loginBtn = new JButton("Login as Admin");
        loginBtn.setFont(BUTTON_FONT);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        loginPanel.add(loginBtn, gbc);

        JButton gotoSignupBtn = new JButton("Not an admin? Register admin");
        gotoSignupBtn.setFont(new Font("SansSerif", Font.PLAIN, 16));
        gotoSignupBtn.setBorderPainted(false);
        gotoSignupBtn.setContentAreaFilled(false);
        gotoSignupBtn.setForeground(new Color(0, 102, 204));
        gbc.gridy = 4;
        loginPanel.add(gotoSignupBtn, gbc);

        // SIGNUP PANEL
        JPanel signupPanel = new JPanel(new GridBagLayout());
        signupPanel.setOpaque(true);
        signupPanel.setBackground(new Color(240, 255, 250, 235));
        signupPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(10, 10, 10, 10);
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        JLabel signupTitle = new JLabel("Admin Signup");
        signupTitle.setFont(HEADING_FONT);
        gbc2.gridx = 0; gbc2.gridy = 0; gbc2.gridwidth = 2;
        signupPanel.add(signupTitle, gbc2);

        gbc2.gridwidth = 1;
        JLabel empIdSignupL = new JLabel("Employee ID:"); empIdSignupL.setFont(TEXT_FONT);
        JLabel passSignupL = new JLabel("Set Password:"); passSignupL.setFont(TEXT_FONT);
        JTextField empIdFieldSignup = new JTextField(15);
        JPasswordField passFieldSignup = new JPasswordField(15);
        empIdFieldSignup.setFont(TEXT_FONT);
        passFieldSignup.setFont(TEXT_FONT);

        gbc2.gridx = 0; gbc2.gridy = 1; signupPanel.add(empIdSignupL, gbc2);
        gbc2.gridx = 1; signupPanel.add(empIdFieldSignup, gbc2);
        gbc2.gridx = 0; gbc2.gridy = 2; signupPanel.add(passSignupL, gbc2);
        gbc2.gridx = 1; signupPanel.add(passFieldSignup, gbc2);

        JButton signupBtn = new JButton("Sign Up");
        signupBtn.setFont(BUTTON_FONT);
        gbc2.gridx = 0; gbc2.gridy = 3; gbc2.gridwidth = 2;
        signupPanel.add(signupBtn, gbc2);

        JButton gotoLoginBtn = new JButton("Already have an account? Login");
        gotoLoginBtn.setFont(new Font("SansSerif", Font.PLAIN, 16));
        gotoLoginBtn.setBorderPainted(false);
        gotoLoginBtn.setContentAreaFilled(false);
        gotoLoginBtn.setForeground(new Color(0, 102, 204));
        gbc2.gridy = 4;
        signupPanel.add(gotoLoginBtn,	gbc2);

        // DASHBOARD PANEL
        JPanel dashboardPanel = createAdminDashboardPanel(adminCL, root);

        root.add(loginPanel, "LOGIN");
        root.add(signupPanel, "SIGNUP");
        root.add(dashboardPanel, "DASH");

        adminCL.show(root, "LOGIN");

        gotoSignupBtn.addActionListener(e -> adminCL.show(root, "SIGNUP"));
        gotoLoginBtn.addActionListener(e -> adminCL.show(root, "LOGIN"));

        signupBtn.addActionListener(e -> {
            String emp = empIdFieldSignup.getText().trim();
            String pw = new String(passFieldSignup.getPassword());
            if (emp.isEmpty() || pw.isEmpty()) {
                JOptionPane.showMessageDialog(root, "Please enter Employee ID and Password.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (ADMIN_CREDENTIALS.containsKey(emp)) {
                JOptionPane.showMessageDialog(root,
                        "This Employee ID is already registered as admin.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            ADMIN_CREDENTIALS.put(emp, pw);

            String first = "Employee";
            String last = emp;
            String mobile = "";
            String role = "Admin";
            boolean found = false;
            for (int i = 0; i < EMPLOYEE_MODEL.getRowCount(); i++) {
                if (EMPLOYEE_MODEL.getValueAt(i, 0).toString().equals(emp)) {
                    first = EMPLOYEE_MODEL.getValueAt(i, 1).toString();
                    last = EMPLOYEE_MODEL.getValueAt(i, 2).toString();
                    mobile = EMPLOYEE_MODEL.getValueAt(i, 3).toString();
                    role = EMPLOYEE_MODEL.getValueAt(i, 4).toString();
                    found = true;
                    break;
                }
            }
            if (!found) {
                EMPLOYEE_MODEL.addRow(new Object[]{emp, first, last, mobile, role});
            }

            ADMIN_EMP_MODEL.addRow(new Object[]{nextAdminId++, emp, first, last, mobile, "Admin"});

            JOptionPane.showMessageDialog(root,
                    "Admin registered successfully! Please login.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            adminCL.show(root, "LOGIN");
        });

        loginBtn.addActionListener(e -> {
            String emp = empIdFieldLogin.getText().trim();
            String pw = new String(passFieldLogin.getPassword());
            if (!ADMIN_CREDENTIALS.containsKey(emp) ||
                    !ADMIN_CREDENTIALS.get(emp).equals(pw)) {
                JOptionPane.showMessageDialog(root,
                        "Invalid Employee ID or Password.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            loggedInAdminEmpId = emp;
            updateAdminSessionUI();
            adminCL.show(root, "DASH");
        });

        return root;
    }

    private JPanel createAdminDashboardPanel(CardLayout adminCL, JPanel root) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(new Color(245, 255, 245));

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new EmptyBorder(10, 10, 10, 10));
        top.setOpaque(false);

        adminWelcomeLabel = new JLabel("Welcome Admin");
        adminWelcomeLabel.setFont(HEADING_FONT);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(BUTTON_FONT);
        logoutBtn.addActionListener(e -> {
            loggedInAdminEmpId = null;
            adminWelcomeLabel.setText("Welcome Admin");
            adminCL.show(root, "LOGIN");
        });

        top.add(adminWelcomeLabel, BorderLayout.WEST);
        top.add(logoutBtn, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(TEXT_FONT);

        tabs.addTab("Admin Profile", createAdminProfilePanel());
        tabs.addTab("Employee Management", createEmployeeManagementPanel());
        tabs.addTab("Admin Directory", createAdminDirectoryPanel());
        tabs.addTab("Staff Assignment", createStaffAssignmentPanel());
        tabs.addTab("Station Staff", createStationStaffPanel());
        tabs.addTab("Add Employee", createEmployeeRegistrationPanel());
        tabs.addTab("Metro Operations", createMetroOperationsPanel());
        // NEW: Financial Transactions Log tab (with its own Samia-only login)
        tabs.addTab("Transactions Log", createTransactionsLogPanel());

        p.add(top, BorderLayout.NORTH);
        p.add(tabs, BorderLayout.CENTER);
        return p;
    }

    private JPanel createAdminProfilePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(true);
        p.setBackground(new Color(245, 255, 255));
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("Employee Information (Admin Profile)");
        title.setFont(HEADING_FONT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        p.add(title, gbc);

        gbc.gridwidth = 1;
        int row = 1;

        JLabel adminIdL = new JLabel("Admin ID:"); adminIdL.setFont(TEXT_FONT);
        JLabel empIdL = new JLabel("Employee ID:"); empIdL.setFont(TEXT_FONT);
        JLabel nameL = new JLabel("Name:"); nameL.setFont(TEXT_FONT);
        JLabel roleL = new JLabel("Role:"); roleL.setFont(TEXT_FONT);
        JLabel mobileL = new JLabel("Mobile:"); mobileL.setFont(TEXT_FONT);

        adminProfileAdminIdValue = new JLabel("-");
        adminProfileEmpIdValue = new JLabel("-");
        adminProfileNameValue = new JLabel("-");
        adminProfileRoleValue = new JLabel("-");
        adminProfileMobileValue = new JLabel("-");

        adminProfileAdminIdValue.setFont(TEXT_FONT);
        adminProfileEmpIdValue.setFont(TEXT_FONT);
        adminProfileNameValue.setFont(TEXT_FONT);
        adminProfileRoleValue.setFont(TEXT_FONT);
        adminProfileMobileValue.setFont(TEXT_FONT);

        gbc.gridx = 0; gbc.gridy = row; p.add(adminIdL, gbc);
        gbc.gridx = 1; p.add(adminProfileAdminIdValue, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(empIdL, gbc);
        gbc.gridx = 1; p.add(adminProfileEmpIdValue, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(nameL, gbc);
        gbc.gridx = 1; p.add(adminProfileNameValue, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(roleL, gbc);
        gbc.gridx = 1; p.add(adminProfileRoleValue, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(mobileL, gbc);
        gbc.gridx = 1; p.add(adminProfileMobileValue, gbc);

        return p;
    }

    private void updateAdminSessionUI() {
        if (loggedInAdminEmpId == null) return;

        String empId = loggedInAdminEmpId;
        String first = "";
        String last = "";
        String mobile = "";
        String role = "";

        for (int i = 0; i < EMPLOYEE_MODEL.getRowCount(); i++) {
            if (EMPLOYEE_MODEL.getValueAt(i, 0).toString().equals(empId)) {
                first = EMPLOYEE_MODEL.getValueAt(i, 1).toString();
                last = EMPLOYEE_MODEL.getValueAt(i, 2).toString();
                mobile = EMPLOYEE_MODEL.getValueAt(i, 3).toString();
                role = EMPLOYEE_MODEL.getValueAt(i, 4).toString();
                break;
            }
        }

        String adminId = "-";
        for (int i = 0; i < ADMIN_EMP_MODEL.getRowCount(); i++) {
            if (ADMIN_EMP_MODEL.getValueAt(i, 1).toString().equals(empId)) {
                adminId = ADMIN_EMP_MODEL.getValueAt(i, 0).toString();
                break;
            }
        }

        String fullName = (first + " " + last).trim();
        if (adminWelcomeLabel != null) {
            adminWelcomeLabel.setText("Welcome Admin " + fullName + " (Emp ID: " + empId + ")");
        }
        if (adminProfileAdminIdValue != null) {
            adminProfileAdminIdValue.setText(adminId);
            adminProfileEmpIdValue.setText(empId);
            adminProfileNameValue.setText(fullName);
            adminProfileRoleValue.setText(role);
            adminProfileMobileValue.setText(mobile);
        }
    }

    private JPanel createEmployeeManagementPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(new Color(250, 255, 250));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("All Employees");
        title.setFont(HEADING_FONT);
        p.add(title, BorderLayout.NORTH);

        JTable table = new JTable(EMPLOYEE_MODEL);
        table.setFont(TEXT_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(BUTTON_FONT);

        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(EMPLOYEE_MODEL);
        table.setRowSorter(sorter);

        JScrollPane scroll = new JScrollPane(table);
        p.add(scroll, BorderLayout.CENTER);

        JButton viewAllBtn = new JButton("View All");
        JButton viewAdminsBtn = new JButton("View Admins");
        JButton viewTrainControlsBtn = new JButton("View Train Controls");
        JButton viewStationStaffBtn = new JButton("View Station Staff");

        viewAllBtn.setFont(BUTTON_FONT);
        viewAdminsBtn.setFont(BUTTON_FONT);
        viewTrainControlsBtn.setFont(BUTTON_FONT);
        viewStationStaffBtn.setFont(BUTTON_FONT);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        bottom.add(viewAllBtn);
        bottom.add(viewAdminsBtn);
        bottom.add(viewTrainControlsBtn);
        bottom.add(viewStationStaffBtn);

        viewAllBtn.addActionListener(e -> sorter.setRowFilter(null));
        viewAdminsBtn.addActionListener(e ->
                sorter.setRowFilter(RowFilter.regexFilter("(?i)admin", 4)));
        viewTrainControlsBtn.addActionListener(e ->
                sorter.setRowFilter(RowFilter.regexFilter("(?i)Train Operator|Train Conductor|Train Attendant", 4)));
        viewStationStaffBtn.addActionListener(e ->
                sorter.setRowFilter(RowFilter.regexFilter("(?i)Station Staff", 4)));

        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createAdminDirectoryPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(new Color(245, 245, 255));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Admin Employees");
        title.setFont(HEADING_FONT);
        p.add(title, BorderLayout.NORTH);

        JTable table = new JTable(ADMIN_EMP_MODEL);
        table.setFont(TEXT_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(BUTTON_FONT);

        JScrollPane scroll = new JScrollPane(table);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel createStaffAssignmentPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(new Color(255, 250, 245));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Train Control Assignments");
        title.setFont(HEADING_FONT);
        p.add(title, BorderLayout.NORTH);

        JTable table = new JTable(TRAIN_ASSIGN_MODEL);
        table.setFont(TEXT_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(BUTTON_FONT);

        JScrollPane scroll = new JScrollPane(table);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel createStationStaffPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(new Color(250, 250, 255));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Station Staff Assignments");
        title.setFont(HEADING_FONT);
        p.add(title, BorderLayout.NORTH);

        JTable table = new JTable(STATION_ASSIGN_MODEL);
        table.setFont(TEXT_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(BUTTON_FONT);

        JScrollPane scroll = new JScrollPane(table);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel createEmployeeRegistrationPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(true);
        p.setBackground(new Color(240, 255, 250));
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Add Employee");
        title.setFont(HEADING_FONT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        p.add(title, gbc);

        gbc.gridwidth = 1;
        int row = 1;

        JLabel firstL = new JLabel("First Name:"); firstL.setFont(TEXT_FONT);
        JLabel lastL = new JLabel("Last Name:"); lastL.setFont(TEXT_FONT);
        JLabel mobL = new JLabel("Mobile No:"); mobL.setFont(TEXT_FONT);
        JLabel roleL = new JLabel("Role:"); roleL.setFont(TEXT_FONT);

        JTextField firstField = new JTextField(20); firstField.setFont(TEXT_FONT);
        JTextField lastField = new JTextField(20); lastField.setFont(TEXT_FONT);
        JTextField mobField = new JTextField(20); mobField.setFont(TEXT_FONT);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{
                "Admin", "Train Operator", "Train Conductor",
                "Train Attendant", "Station Staff"
        });
        roleBox.setFont(TEXT_FONT);

        gbc.gridx = 0; gbc.gridy = row; p.add(firstL, gbc);
        gbc.gridx = 1; p.add(firstField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(lastL, gbc);
        gbc.gridx = 1; p.add(lastField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(mobL,	gbc);
        gbc.gridx = 1; p.add(mobField,	gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; p.add(roleL,	gbc);
        gbc.gridx = 1; p.add(roleBox,	gbc);

        JButton saveBtn = new JButton("Save Employee");
        saveBtn.setFont(BUTTON_FONT);
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        p.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            String first = firstField.getText().trim();
            String last = lastField.getText().trim();
            String mob = mobField.getText().trim();
            String role = (String) roleBox.getSelectedItem();

            if (first.isEmpty() || last.isEmpty()) {
                JOptionPane.showMessageDialog(p, "Please fill in name fields.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String empId = String.valueOf(nextEmployeeId++);
            EMPLOYEE_MODEL.addRow(new Object[]{empId, first, last, mob, role});

            if ("Admin".equalsIgnoreCase(role)) {
                ADMIN_EMP_MODEL.addRow(new Object[]{nextAdminId++, empId, first, last, mob, role});
            }

            JOptionPane.showMessageDialog(p,
                    "Employee added. Generated Employee ID: " + empId +
                            "\n(For admin login, also register in Admin Signup with this ID.)",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            firstField.setText("");
            lastField.setText("");
            mobField.setText("");
            roleBox.setSelectedIndex(0);
        });

        return p;
    }

    private JPanel createMetroOperationsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(TEXT_FONT);

        tabs.addTab("Passenger Info", createPassengerInfoAdminPanel());
        tabs.addTab("Passengers", createPassengerAdminPanel());
        tabs.addTab("Schedule", createScheduleAdminPanel());
        tabs.addTab("Train Tracking", createTrainTrackingPanel());

        p.add(tabs, BorderLayout.CENTER);
        return p;
    }

    // NEW: FINANCIAL TRANSACTIONS LOG PANEL
    // Only Samia (user ID "Samia", password "135") can log in here
    private JPanel createTransactionsLogPanel() {
        CardLayout cl = new CardLayout();
        JPanel root = new JPanel(cl);
        root.setOpaque(true);
        root.setBackground(new Color(250, 250, 250));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        // ---------- LOGIN PANEL (inside tab) ----------
        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Transactions Log - Restricted Access");
        title.setFont(HEADING_FONT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        loginPanel.add(title, gbc);

        gbc.gridwidth = 1;

        JLabel userL = new JLabel("User ID (Samia):");
        userL.setFont(TEXT_FONT);
        JLabel passL = new JLabel("Password:");
        passL.setFont(TEXT_FONT);

        JTextField userField = new JTextField(15);
        userField.setFont(TEXT_FONT);
        JPasswordField passField = new JPasswordField(15);
        passField.setFont(TEXT_FONT);

        gbc.gridx = 0; gbc.gridy = 1;
        loginPanel.add(userL, gbc);
        gbc.gridx = 1;
        loginPanel.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        loginPanel.add(passL, gbc);
        gbc.gridx = 1;
        loginPanel.add(passField, gbc);

        JButton loginBtn = new JButton("Login to View Transactions");
        loginBtn.setFont(BUTTON_FONT);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        loginPanel.add(loginBtn, gbc);

        JLabel hint = new JLabel("Only Samia (ID: Samia, Password: 135) is allowed.");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 16));
        gbc.gridy = 4;
        loginPanel.add(hint, gbc);

        // ---------- TRANSACTION LOG PANEL ----------
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setOpaque(false);

        JLabel logTitle = new JLabel("All Transactions (Samia Only)");
        logTitle.setFont(HEADING_FONT);
        logPanel.add(logTitle, BorderLayout.NORTH);

        JTable table = new JTable(TRANSACTION_MODEL);
        table.setFont(TEXT_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(BUTTON_FONT);

        JScrollPane scroll = new JScrollPane(table);
        logPanel.add(scroll, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout from Transactions");
        logoutBtn.setFont(BUTTON_FONT);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(logoutBtn);
        logPanel.add(bottom, BorderLayout.SOUTH);

        // add both to root
        root.add(loginPanel, "LOGIN");
        root.add(logPanel, "LOG");
        cl.show(root, "LOGIN");

        // ---------- ACTIONS ----------
        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());

            // Only allow Samia / 135
            if (!"Samia".equals(user)) {
                JOptionPane.showMessageDialog(root,
                        "Only user 'Samia' is allowed to view the Transactions Log.",
                        "Access Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!ADMIN_CREDENTIALS.containsKey(user) ||
                    !ADMIN_CREDENTIALS.get(user).equals(pass)) {
                JOptionPane.showMessageDialog(root,
                        "Invalid credentials for Samia.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // successful login to transactions
            cl.show(root, "LOG");
        });

        logoutBtn.addActionListener(e -> {
            // clear fields and go back to login panel
            userField.setText("");
            passField.setText("");
            cl.show(root, "LOGIN");
        });

        return root;
    }

    // ---------- Old admin subtabs ----------

    private JPanel createPassengerInfoAdminPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(new Color(240, 250, 255));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Registered Passengers (All Info & Balance)");
        title.setFont(HEADING_FONT);
        p.add(title, BorderLayout.NORTH);

        JTable table = new JTable(PASSENGER_INFO_MODEL);
        table.setFont(TEXT_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(BUTTON_FONT);
        table.setEnabled(false);
        JScrollPane scroll = new JScrollPane(table);
        p.add(scroll, BorderLayout.CENTER);

        return p;
    }

    private JPanel createPassengerAdminPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(new Color(250, 255, 250));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Passenger Ticket Management");
        title.setFont(HEADING_FONT);
        p.add(title, BorderLayout.NORTH);

        JTable table = new JTable(PASSENGER_MODEL);
        table.setFont(TEXT_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(BUTTON_FONT);
        JScrollPane scroll = new JScrollPane(table);
        p.add(scroll, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField    = new JTextField(6); idField.setEditable(false); idField.setFont(TEXT_FONT);
        JTextField nameField  = new JTextField(16); nameField.setFont(TEXT_FONT);
        JTextField phoneField = new JTextField(16); phoneField.setFont(TEXT_FONT);
        JComboBox<String> fromBox = new JComboBox<>(STATIONS); fromBox.setFont(TEXT_FONT);
        JComboBox<String> toBox   = new JComboBox<>(STATIONS); toBox.setFont(TEXT_FONT);
        JTextField dateField  = new JTextField(12); dateField.setFont(TEXT_FONT);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Regular", "Student", "Senior Citizen"});
        typeBox.setFont(TEXT_FONT);
        JSpinner countSpin    = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1)); countSpin.setFont(TEXT_FONT);
        JTextField fareField  = new JTextField(10); fareField.setFont(TEXT_FONT);

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Booking ID:"), gbc);
        gbc.gridx = 1; form.add(idField, gbc);
        gbc.gridx = 2; form.add(new JLabel("Name:"), gbc);
        gbc.gridx = 3; form.add(nameField,	gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; form.add(phoneField, gbc);
        gbc.gridx = 2; form.add(new JLabel("From:"), gbc);
        gbc.gridx = 3; form.add(fromBox, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("To:"),	gbc);
        gbc.gridx = 1; form.add(toBox, gbc);
        gbc.gridx = 2; form.add(new JLabel("Date:"),	gbc);
        gbc.gridx = 3; form.add(dateField,	gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1; form.add(typeBox, gbc);
        gbc.gridx = 2; form.add(new JLabel("Count:"),	gbc);
        gbc.gridx = 3; form.add(countSpin, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Fare:"), gbc);
        gbc.gridx = 1; form.add(fareField, gbc);

        JButton addBtn    = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn  = new JButton("Clear");
        addBtn.setFont(BUTTON_FONT);
        updateBtn.setFont(BUTTON_FONT);
        deleteBtn.setFont(BUTTON_FONT);
        clearBtn.setFont(BUTTON_FONT);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4;
        form.add(btnPanel, gbc);

        p.add(form, BorderLayout.SOUTH);

        JTable finalTable = table;
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && finalTable.getSelectedRow() != -1) {
                int r = finalTable.getSelectedRow();
                idField.setText(String.valueOf(finalTable.getValueAt(r, 0)));
                nameField.setText(String.valueOf(finalTable.getValueAt(r, 2)));
                phoneField.setText(String.valueOf(finalTable.getValueAt(r, 3)));
                fromBox.setSelectedItem(finalTable.getValueAt(r, 4));
                toBox.setSelectedItem(finalTable.getValueAt(r, 5));
                dateField.setText(String.valueOf(finalTable.getValueAt(r, 6)));
                typeBox.setSelectedItem(finalTable.getValueAt(r, 7));
                countSpin.setValue(Integer.parseInt(String.valueOf(finalTable.getValueAt(r, 8))));
                fareField.setText(String.valueOf(finalTable.getValueAt(r, 9)));
            }
        });

        addBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                double fare = Double.parseDouble(fareField.getText().trim());
                int count = (Integer) countSpin.getValue();
                int id = nextPassengerId++;
                PASSENGER_MODEL.addRow(new Object[]{
                        id,
                        "",
                        name,
                        phoneField.getText().trim(),
                        fromBox.getSelectedItem(),
                        toBox.getSelectedItem(),
                        dateField.getText().trim(),
                        typeBox.getSelectedItem(),
                        count,
                        fare
                });
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(p, "Invalid fare.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        updateBtn.addActionListener(e -> {
            int rowIndex = finalTable.getSelectedRow();
            if (rowIndex == -1) {
                JOptionPane.showMessageDialog(p, "Select a passenger row first.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                PASSENGER_MODEL.setValueAt(nameField.getText().trim(), rowIndex, 2);
                PASSENGER_MODEL.setValueAt(phoneField.getText().trim(), rowIndex, 3);
                PASSENGER_MODEL.setValueAt(fromBox.getSelectedItem(), rowIndex, 4);
                PASSENGER_MODEL.setValueAt(toBox.getSelectedItem(), rowIndex, 5);
                PASSENGER_MODEL.setValueAt(dateField.getText().trim(), rowIndex, 6);
                PASSENGER_MODEL.setValueAt(typeBox.getSelectedItem(), rowIndex, 7);
                PASSENGER_MODEL.setValueAt((Integer) countSpin.getValue(), rowIndex, 8);
                PASSENGER_MODEL.setValueAt(Double.parseDouble(fareField.getText().trim()), rowIndex, 9);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(p, "Invalid fare.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        deleteBtn.addActionListener(e -> {
            int rowIndex = finalTable.getSelectedRow();
            if (rowIndex == -1) {
                JOptionPane.showMessageDialog(p, "Select a passenger row first.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            PASSENGER_MODEL.removeRow(rowIndex);
            idField.setText("");
            nameField.setText("");
            phoneField.setText("");
            dateField.setText("");
            fareField.setText("");
        });

        clearBtn.addActionListener(e -> {
            finalTable.clearSelection();
            idField.setText("");
            nameField.setText("");
            phoneField.setText("");
            dateField.setText("");
            fareField.setText("");
            countSpin.setValue(1);
            fromBox.setSelectedIndex(0);
            toBox.setSelectedIndex(0);
            typeBox.setSelectedIndex(0);
        });

        return p;
    }

    private JPanel createScheduleAdminPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(new Color(255, 245, 255));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Train Schedule Management");
        title.setFont(HEADING_FONT);
        p.add(title, BorderLayout.NORTH);

        JTable table = new JTable(SCHEDULE_MODEL);
        table.setFont(TEXT_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(BUTTON_FONT);
        JScrollPane scroll = new JScrollPane(table);
        p.add(scroll, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField        = new JTextField(6); idField.setEditable(false); idField.setFont(TEXT_FONT);
        JTextField trainNameField = new JTextField(16); trainNameField.setFont(TEXT_FONT);
        JComboBox<String> fromBox = new JComboBox<>(STATIONS); fromBox.setFont(TEXT_FONT);
        JComboBox<String> toBox   = new JComboBox<>(STATIONS); toBox.setFont(TEXT_FONT);
        JTextField depField       = new JTextField(12); depField.setFont(TEXT_FONT);
        JTextField arrField       = new JTextField(12); arrField.setFont(TEXT_FONT);

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; form.add(idField, gbc);
        gbc.gridx = 2; form.add(new JLabel("Train:"), gbc);
        gbc.gridx = 3; form.add(trainNameField,	gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("From:"), gbc);
        gbc.gridx = 1; form.add(fromBox, gbc);
        gbc.gridx = 2; form.add(new JLabel("To:"), gbc);
        gbc.gridx = 3; form.add(toBox,	gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Departure:"), gbc);
        gbc.gridx = 1; form.add(depField, gbc);
        gbc.gridx = 2; form.add(new JLabel("Arrival:"),	gbc);
        gbc.gridx = 3; form.add(arrField,	gbc);

        JButton addBtn    = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn  = new JButton("Clear");
        addBtn.setFont(BUTTON_FONT);
        updateBtn.setFont(BUTTON_FONT);
        deleteBtn.setFont(BUTTON_FONT);
        clearBtn.setFont(BUTTON_FONT);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4;
        form.add(btnPanel, gbc);

        p.add(form, BorderLayout.SOUTH);

        JTable finalTable = table;
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && finalTable.getSelectedRow() != -1) {
                int r = finalTable.getSelectedRow();
                idField.setText(String.valueOf(finalTable.getValueAt(r, 0)));
                trainNameField.setText(String.valueOf(finalTable.getValueAt(r, 1)));
                fromBox.setSelectedItem(finalTable.getValueAt(r, 2));
                toBox.setSelectedItem(finalTable.getValueAt(r, 3));
                depField.setText(String.valueOf(finalTable.getValueAt(r, 4)));
                arrField.setText(String.valueOf(finalTable.getValueAt(r, 5)));
            }
        });

        addBtn.addActionListener(e -> {
            int id = nextScheduleId++;
            SCHEDULE_MODEL.addRow(new Object[]{
                    id,
                    trainNameField.getText().trim(),
                    fromBox.getSelectedItem(),
                    toBox.getSelectedItem(),
                    depField.getText().trim(),
                    arrField.getText().trim()
            });
        });

        updateBtn.addActionListener(e -> {
            int rowIndex = finalTable.getSelectedRow();
            if (rowIndex == -1) {
                JOptionPane.showMessageDialog(p, "Select a schedule row first.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            SCHEDULE_MODEL.setValueAt(trainNameField.getText().trim(), rowIndex, 1);
            SCHEDULE_MODEL.setValueAt(fromBox.getSelectedItem(), rowIndex, 2);
            SCHEDULE_MODEL.setValueAt(toBox.getSelectedItem(), rowIndex, 3);
            SCHEDULE_MODEL.setValueAt(depField.getText().trim(), rowIndex, 4);
            SCHEDULE_MODEL.setValueAt(arrField.getText().trim(), rowIndex, 5);
        });

        deleteBtn.addActionListener(e -> {
            int rowIndex = finalTable.getSelectedRow();
            if (rowIndex == -1) {
                JOptionPane.showMessageDialog(p, "Select a schedule row first.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            SCHEDULE_MODEL.removeRow(rowIndex);
            idField.setText("");
            trainNameField.setText("");
            depField.setText("");
            arrField.setText("");
        });

        clearBtn.addActionListener(e -> {
            finalTable.clearSelection();
            idField.setText("");
            trainNameField.setText("");
            depField.setText("");
            arrField.setText("");
            fromBox.setSelectedIndex(0);
            toBox.setSelectedIndex(0);
        });

        return p;
    }

    private JPanel createTrainTrackingPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(true);
        p.setBackground(new Color(245, 255, 245));
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Train Live Tracking");
        title.setFont(HEADING_FONT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        p.add(title, gbc);

        JLabel currentLabel = new JLabel("Current Station: " + currentStation);
        currentLabel.setFont(TEXT_FONT);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        p.add(currentLabel, gbc);

        JComboBox<String> stationBox = new JComboBox<>(STATIONS);
        stationBox.setFont(TEXT_FONT);
        stationBox.setSelectedItem(currentStation);

        JButton updateBtn = new JButton("Update Train Location");
        updateBtn.setFont(BUTTON_FONT);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2;
        p.add(new JLabel("Set Current Station:"), gbc);
        gbc.gridx = 1;
        p.add(stationBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        p.add(updateBtn, gbc);

        updateBtn.addActionListener(e -> {
            currentStation = (String) stationBox.getSelectedItem();
            currentLabel.setText("Current Station: " + currentStation);
            JOptionPane.showMessageDialog(p, "Train location updated.", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        return p;
    }

    // ========== PAYMENT GATEWAY PAGE ==========

    private JPanel createPaymentGatewayPage() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(true);
        p.setBackground(new Color(250, 255, 250));
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Payment Gateway");
        title.setFont(HEADING_FONT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        p.add(title, gbc);

        unpaidTicketsLabel = new JLabel("You have no unpaid tickets.");
        unpaidTicketsLabel.setFont(TEXT_FONT);

        totalDueLabel = new JLabel("Total Due: 0 BDT");
        totalDueLabel.setFont(HEADING_FONT);
        totalDueLabel.setForeground(new Color(0, 128, 0));

        gbc.gridy = 1;
        p.add(unpaidTicketsLabel, gbc);

        gbc.gridy = 2;
        p.add(totalDueLabel, gbc);

        JButton bkashBtn   = new JButton("Pay with bKash");
        JButton mobileBtn  = new JButton("Pay with Mobile Banking");
        JButton backBtn    = new JButton("Back to Booking");
        bkashBtn.setFont(BUTTON_FONT);
        mobileBtn.setFont(BUTTON_FONT);
        backBtn.setFont(BUTTON_FONT);

        JPanel payRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        payRow.setOpaque(false);
        payRow.add(bkashBtn);
        payRow.add(mobileBtn);

        gbc.gridy = 3;
        p.add(payRow,	gbc);

        gbc.gridy = 4;
        p.add(backBtn,	gbc);

        bkashBtn.addActionListener(e -> performPayment("bKash"));
        mobileBtn.addActionListener(e -> performPayment("Mobile Banking"));
        backBtn.addActionListener(e -> centerCards.show(centerPanel, PAGE_TICKET));

        return p;
    }

    // complete the payment, insert row and show receipt
    private void performPayment(String method) {
        if (pendingPassenger == null || pendingPid == null) {
            JOptionPane.showMessageDialog(this,
                    "There is no unpaid ticket to pay for.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int bookingId = nextPassengerId++;
        PASSENGER_MODEL.addRow(new Object[]{
                bookingId,
                pendingPid,
                pendingPassenger.name,
                pendingPassenger.phone,
                pendingFrom,
                pendingTo,
                pendingDate,
                pendingType,
                pendingCount,
                pendingFare
        });

        // --- NEW: add to Financial Transactions Log ---
        String payDate = LocalDate.now().toString(); // payment date (today)
        TRANSACTION_MODEL.addRow(new Object[]{
                payDate,
                String.format("%.2f", pendingFare),
                pendingPid,
                pendingPassenger.name,
                bookingId
        });

        // receipt popup
        StringBuilder receipt = new StringBuilder();
        receipt.append("Bangladesh Metro Rail – E-Ticket\n");
        receipt.append("================================\n");
        receipt.append("Booking ID   : ").append(bookingId).append("\n");
        receipt.append("Passenger ID : ").append(pendingPid).append("\n");
        receipt.append("Name         : ").append(pendingPassenger.name).append("\n");
        receipt.append("Phone        : ").append(pendingPassenger.phone).append("\n");
        receipt.append("Route        : ").append(pendingFrom)
                .append(" → ").append(pendingTo).append("\n");
        receipt.append("Journey Date : ").append(pendingDate).append("\n");
        receipt.append("Passenger(s) : ").append(pendingCount).append("\n");
        receipt.append("Type         : ").append(pendingType).append("\n");
        receipt.append("--------------------------------\n");
        receipt.append(String.format("Total Paid   : %.2f BDT\n", pendingFare));
        receipt.append("Payment Mode : ").append(method).append("\n");
        receipt.append("Thank you for traveling with BD Metro!");

        JOptionPane.showMessageDialog(
                this,
                receipt.toString(),
                "Ticket Receipt",
                JOptionPane.INFORMATION_MESSAGE
        );

        if (paymentSuccessAmountLabel != null) {
            paymentSuccessAmountLabel.setText(
                    String.format("Total Paid: %.2f BDT via %s", pendingFare, method)
            );
        }

        pendingPid = null;
        pendingPassenger = null;
        pendingFrom = pendingTo = pendingDate = pendingType = null;
        pendingCount = 0;
        pendingFare = 0.0;
        updatePaymentGatewayView();

        centerCards.show(centerPanel, PAGE_PAYMENT_OK);
    }

    // ========== PAYMENT CONFIRMATION PAGE ==========

    private JPanel createPaymentConfirmationPage() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(true);
        p.setBackground(new Color(240, 255, 255));
        p.setBorder(new EmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Payment Successful!");
        title.setFont(HEADING_FONT);
        title.setForeground(new Color(0, 153, 102));

        JLabel msg1 = new JLabel("Thank you for your payment.");
        msg1.setFont(TEXT_FONT);

        JLabel msg2 = new JLabel("We hope you have a comfortable and safe journey.");
        msg2.setFont(TEXT_FONT);

        paymentSuccessAmountLabel = new JLabel("Total Paid: 0 BDT");
        paymentSuccessAmountLabel.setFont(TEXT_FONT);

        JButton viewTicketsBtn = new JButton("View My Tickets");
        JButton homeBtn        = new JButton("Back to Home");
        viewTicketsBtn.setFont(BUTTON_FONT);
        homeBtn.setFont(BUTTON_FONT);

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row++; p.add(title, gbc);
        gbc.gridy = row++; p.add(msg1, gbc);
        gbc.gridy = row++; p.add(msg2, gbc);
        gbc.gridy = row++; p.add(paymentSuccessAmountLabel, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnRow.setOpaque(false);
        btnRow.add(viewTicketsBtn);
        btnRow.add(homeBtn);
        gbc.gridy = row; p.add(btnRow, gbc);

        viewTicketsBtn.addActionListener(e -> centerCards.show(centerPanel, PAGE_TICKET_DASH));
        homeBtn.addActionListener(e -> centerCards.show(centerPanel, PAGE_HOME));

        return p;
    }

    // ========== TICKET DASHBOARD (MY TICKETS) ==========

    private JPanel createTicketDashboardPage() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(new Color(245, 255, 250));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Ticket Management Dashboard (My Tickets)");
        title.setFont(HEADING_FONT);
        p.add(title, BorderLayout.NORTH);

        JTable table = new JTable(PASSENGER_MODEL);
        table.setFont(TEXT_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(BUTTON_FONT);
        JScrollPane scroll = new JScrollPane(table);
        p.add(scroll, BorderLayout.CENTER);

        JButton backBtn = new JButton("Back to Home");
        backBtn.setFont(BUTTON_FONT);
        backBtn.addActionListener(e -> centerCards.show(centerPanel, PAGE_HOME));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(backBtn);
        p.add(bottom, BorderLayout.SOUTH);

        return p;
    }

    // ========== MAIN ==========

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            MetroManagementSystemAbsolute app = new MetroManagementSystemAbsolute();
            app.setVisible(true);
        });
    }

    // ========== PASSENGER CLASS ==========

    private static class Passenger {
        String id;
        String name;
        String phone;
        String address;
        String category;
        double balance;

        Passenger(String id, String name, String phone, String address,
                  String category, double balance) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.address = address;
            this.category = category;
            this.balance = balance;
        }
    }
}
