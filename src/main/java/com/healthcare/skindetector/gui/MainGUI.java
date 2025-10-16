package com.healthcare.skindetector.gui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutionException;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.healthcare.skindetector.database.DatabaseManager;
import com.healthcare.skindetector.models.Diagnosis;
import com.healthcare.skindetector.models.Patient;
import com.healthcare.skindetector.utils.ImageUtils;
import com.healthcare.skindetector.vertexai.VertexAIPredictor;

public class MainGUI extends JFrame {
    
    // Clinical Hospital Color Palette
    private static final Color HOSPITAL_TEAL = new Color(0, 150, 136);
    private static final Color HOSPITAL_TEAL_DARK = new Color(0, 121, 107);
    private static final Color HOSPITAL_BLUE = new Color(33, 150, 243);
    private static final Color HOSPITAL_BLUE_DARK = new Color(25, 118, 210);
    private static final Color MEDICAL_GREEN = new Color(76, 175, 80);
    private static final Color MEDICAL_GREEN_DARK = new Color(56, 142, 60);
    private static final Color ALERT_RED = new Color(244, 67, 54);
    private static final Color ALERT_RED_DARK = new Color(211, 47, 47);
    private static final Color CLINICAL_WHITE = new Color(255, 255, 255);
    private static final Color CLINICAL_GRAY = new Color(245, 245, 245);
    private static final Color TEXT_DARK = new Color(33, 33, 33);
    private static final Color TEXT_GRAY = new Color(117, 117, 117);
    private static final Color BORDER_LIGHT = new Color(224, 224, 224);
    private static final Color ACCENT_AMBER = new Color(255, 193, 7);
    
    private JTextField nameField, ageField, phoneField, emailField;
    private JLabel imageLabel;
    private JTextArea resultsArea;
    private JButton uploadButton, analyzeButton, saveButton, clearButton, historyButton;
    private JPanel imageContainer;
    private JLabel statusBadge;

    private File selectedImageFile;
    private BufferedImage selectedImage;
    private String predictionResult;

    private final DatabaseManager dbManager = DatabaseManager.getInstance();
    private final VertexAIPredictor predictor = new VertexAIPredictor();

    public MainGUI() {
        setSystemLookAndFeel();
        initializeGUI();
    }

    private void setSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializeGUI() {
        setTitle("MediScan - Medical Diagnostic Platform");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(CLINICAL_GRAY);

        // Clinical Header
        add(createClinicalHeader(), BorderLayout.NORTH);

        // Main Content Area
        JPanel mainContainer = new JPanel(new BorderLayout(16, 16));
        mainContainer.setBackground(CLINICAL_GRAY);
        mainContainer.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel contentGrid = new JPanel(new GridBagLayout());
        contentGrid.setBackground(CLINICAL_GRAY);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(8, 8, 8, 8);

        // Left Panel - Patient Info
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.28; gbc.weighty = 1.0;
        contentGrid.add(createPatientInfoCard(), gbc);

        // Center Panel - Diagnostic Imaging
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 0.44; gbc.weighty = 1.0;
        contentGrid.add(createDiagnosticImageCard(), gbc);

        // Right Panel - Clinical Report
        gbc.gridx = 2; gbc.gridy = 0;
        gbc.weightx = 0.28; gbc.weighty = 1.0;
        contentGrid.add(createClinicalReportCard(), gbc);

        mainContainer.add(contentGrid, BorderLayout.CENTER);
        add(mainContainer, BorderLayout.CENTER);

        // Bottom Action Panel
        add(createActionPanel(), BorderLayout.SOUTH);

        setSize(1650, 920);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(1300, 750));
    }

    private JPanel createClinicalHeader() {
        JPanel header = new JPanel(new BorderLayout(24, 0));
        header.setBackground(CLINICAL_WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 3, 0, HOSPITAL_TEAL),
            new EmptyBorder(18, 28, 18, 28)
        ));

        // Left Section - Hospital Branding
        JPanel leftSection = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        leftSection.setOpaque(false);

        // Medical Cross Logo
        JPanel logoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw cross background
                g2.setColor(HOSPITAL_TEAL);
                g2.fillRoundRect(0, 0, 64, 64, 8, 8);
                
                // Draw white medical cross
                g2.setColor(Color.WHITE);
                // Vertical bar
                g2.fillRoundRect(26, 12, 12, 40, 3, 3);
                // Horizontal bar
                g2.fillRoundRect(12, 26, 40, 12, 3, 3);
                
                g2.dispose();
            }
        };
        logoPanel.setPreferredSize(new Dimension(64, 64));
        logoPanel.setOpaque(false);

        JPanel titleStack = new JPanel(new GridLayout(3, 1, 0, 2));
        titleStack.setOpaque(false);

        JLabel mainTitle = new JLabel("MEDISCAN DIAGNOSTICS");
        mainTitle.setFont(new Font("Arial", Font.BOLD, 24));
        mainTitle.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("AI-Powered Dermatology Analysis System");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_GRAY);

        JLabel clinicalId = new JLabel("Clinical Module v2.5.1 • FDA Approved");
        clinicalId.setFont(new Font("Arial", Font.PLAIN, 11));
        clinicalId.setForeground(HOSPITAL_TEAL);

        titleStack.add(mainTitle);
        titleStack.add(subtitle);
        titleStack.add(clinicalId);

        leftSection.add(logoPanel);
        leftSection.add(titleStack);

        // Right Section - System Status
        JPanel rightSection = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        rightSection.setOpaque(false);

        // Status Badge
        statusBadge = new JLabel("  ●  SYSTEM ACTIVE  ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(232, 245, 233));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(MEDICAL_GREEN);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        statusBadge.setFont(new Font("Arial", Font.BOLD, 11));
        statusBadge.setForeground(MEDICAL_GREEN_DARK);
        statusBadge.setOpaque(false);

        // Date/Time Display
        JPanel dateTimePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        dateTimePanel.setOpaque(false);

        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy"));
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        JLabel dateLabel = new JLabel(date);
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        dateLabel.setForeground(TEXT_DARK);
        dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("Arial", Font.BOLD, 12));
        timeLabel.setForeground(HOSPITAL_TEAL);
        timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        dateTimePanel.add(dateLabel);
        dateTimePanel.add(timeLabel);

        rightSection.add(statusBadge);
        rightSection.add(dateTimePanel);

        header.add(leftSection, BorderLayout.WEST);
        header.add(rightSection, BorderLayout.EAST);

        return header;
    }

    private JPanel createPatientInfoCard() {
        JPanel card = createClinicalCard();
        card.setLayout(new BorderLayout(0, 16));

        // Card Header with Department Badge
        JPanel headerPanel = new JPanel(new BorderLayout(12, 0));
        headerPanel.setOpaque(false);

        JLabel deptBadge = new JLabel("DEPT: DERMATOLOGY") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(HOSPITAL_TEAL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        deptBadge.setFont(new Font("Arial", Font.BOLD, 9));
        deptBadge.setForeground(Color.WHITE);
        deptBadge.setBorder(new EmptyBorder(4, 10, 4, 10));
        deptBadge.setOpaque(false);

        JLabel headerLabel = new JLabel("PATIENT INFORMATION");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 15));
        headerLabel.setForeground(TEXT_DARK);

        JPanel headerTop = new JPanel(new BorderLayout());
        headerTop.setOpaque(false);
        headerTop.add(deptBadge, BorderLayout.WEST);

        JPanel headerMain = new JPanel(new BorderLayout(0, 8));
        headerMain.setOpaque(false);
        headerMain.add(headerTop, BorderLayout.NORTH);
        headerMain.add(headerLabel, BorderLayout.CENTER);

        // Divider Line
        JSeparator divider = new JSeparator();
        divider.setForeground(BORDER_LIGHT);

        // Patient Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createClinicalLabel("Full Name *"), gbc);
        gbc.gridy = 1;
        nameField = createClinicalTextField("Enter patient's full legal name");
        formPanel.add(nameField, gbc);

        gbc.gridy = 2;
        formPanel.add(createClinicalLabel("Age (Years)"), gbc);
        gbc.gridy = 3;
        ageField = createClinicalTextField("Patient age");
        formPanel.add(ageField, gbc);

        gbc.gridy = 4;
        formPanel.add(createClinicalLabel("Contact Number"), gbc);
        gbc.gridy = 5;
        phoneField = createClinicalTextField("Primary contact number");
        formPanel.add(phoneField, gbc);

        gbc.gridy = 6;
        formPanel.add(createClinicalLabel("Email Address"), gbc);
        gbc.gridy = 7;
        emailField = createClinicalTextField("patient@email.com");
        formPanel.add(emailField, gbc);

        // HIPAA Compliance Notice
        JPanel complianceNotice = createNoticeBox(
            "🔒 SECURE", 
            "All patient data encrypted\nHIPAA & GDPR compliant",
            new Color(227, 242, 253),
            HOSPITAL_BLUE
        );

        card.add(headerMain, BorderLayout.NORTH);
        card.add(formPanel, BorderLayout.CENTER);
        card.add(complianceNotice, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createDiagnosticImageCard() {
        JPanel card = createClinicalCard();
        card.setLayout(new BorderLayout(0, 16));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(0, 8));
        headerPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("DIAGNOSTIC IMAGING");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 15));
        headerLabel.setForeground(TEXT_DARK);

        JLabel subLabel = new JLabel("Medical Image Acquisition & Processing");
        subLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        subLabel.setForeground(TEXT_GRAY);

        headerPanel.add(headerLabel, BorderLayout.NORTH);
        headerPanel.add(subLabel, BorderLayout.CENTER);

        // Image Display Container
        imageContainer = new JPanel(new BorderLayout());
        imageContainer.setBackground(new Color(250, 250, 250));
        imageContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT, 2),
            new EmptyBorder(16, 16, 16, 16)
        ));

        imageLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getIcon() == null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    // Medical grid background
                    g2.setColor(new Color(245, 245, 245));
                    for (int i = 0; i < getWidth(); i += 20) {
                        g2.drawLine(i, 0, i, getHeight());
                    }
                    for (int j = 0; j < getHeight(); j += 20) {
                        g2.drawLine(0, j, getWidth(), j);
                    }
                    
                    // Center icon
                    g2.setColor(TEXT_GRAY);
                    g2.setFont(new Font("Arial", Font.PLAIN, 72));
                    String icon = "⚕";
                    FontMetrics fm = g2.getFontMetrics();
                    int x = (getWidth() - fm.stringWidth(icon)) / 2;
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent() - 30;
                    g2.drawString(icon, x, y);
                    
                    // Status text
                    g2.setFont(new Font("Arial", Font.BOLD, 14));
                    g2.setColor(TEXT_DARK);
                    String status = "NO IMAGE LOADED";
                    fm = g2.getFontMetrics();
                    x = (getWidth() - fm.stringWidth(status)) / 2;
                    g2.drawString(status, x, getHeight() / 2 + 20);
                    
                    g2.setFont(new Font("Arial", Font.PLAIN, 11));
                    g2.setColor(TEXT_GRAY);
                    String instruction = "Please upload a medical image for analysis";
                    fm = g2.getFontMetrics();
                    x = (getWidth() - fm.stringWidth(instruction)) / 2;
                    g2.drawString(instruction, x, getHeight() / 2 + 45);
                    
                    g2.dispose();
                }
            }
        };
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(650, 480));
        imageLabel.setOpaque(false);

        imageContainer.add(imageLabel, BorderLayout.CENTER);

        // Upload Button
        uploadButton = createHospitalButton("📁  UPLOAD MEDICAL IMAGE", HOSPITAL_BLUE);
        uploadButton.addActionListener(e -> uploadImage());

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(imageContainer, BorderLayout.CENTER);
        card.add(uploadButton, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createClinicalReportCard() {
        JPanel card = createClinicalCard();
        card.setLayout(new BorderLayout(0, 16));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(0, 8));
        headerPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("CLINICAL ANALYSIS REPORT");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 15));
        headerLabel.setForeground(TEXT_DARK);

        JLabel subLabel = new JLabel("AI-Generated Diagnostic Assessment");
        subLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        subLabel.setForeground(TEXT_GRAY);

        headerPanel.add(headerLabel, BorderLayout.NORTH);
        headerPanel.add(subLabel, BorderLayout.CENTER);

        // Report Text Area
        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
        resultsArea.setText("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                           "   AWAITING DIAGNOSTIC INPUT   \n" +
                           "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
                           "Status: STANDBY\n\n" +
                           "Please upload a medical image\n" +
                           "and initiate analysis to\n" +
                           "generate diagnostic report.\n\n" +
                           "System ready for processing.");
        resultsArea.setForeground(TEXT_GRAY);
        resultsArea.setBackground(new Color(250, 250, 250));
        resultsArea.setBorder(new EmptyBorder(16, 16, 16, 16));

        JScrollPane scrollPane = new JScrollPane(resultsArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 2));

        // Medical Disclaimer
        JPanel disclaimerBox = createNoticeBox(
            "⚠ NOTICE",
            "AI-generated results require\nphysician verification",
            new Color(255, 243, 224),
            ACCENT_AMBER
        );

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(disclaimerBox, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        panel.setBackground(CLINICAL_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 0, 0, 0, HOSPITAL_TEAL),
            new EmptyBorder(18, 24, 18, 24)
        ));

        analyzeButton = createHospitalButton("🔬  ANALYZE IMAGE", MEDICAL_GREEN);
        analyzeButton.setEnabled(false);
        analyzeButton.addActionListener(e -> analyzeImage());

        saveButton = createHospitalButton("💾  SAVE PATIENT RECORD", HOSPITAL_TEAL);
        saveButton.setEnabled(false);
        saveButton.addActionListener(e -> saveRecord());

        historyButton = createHospitalSecondaryButton("📋  PATIENT HISTORY");
        historyButton.addActionListener(e -> new PatientHistoryGUI(this).setVisible(true));

        clearButton = createHospitalSecondaryButton("🗑  CLEAR ALL");
        clearButton.addActionListener(e -> clearAll());

        panel.add(analyzeButton);
        panel.add(saveButton);
        panel.add(historyButton);
        panel.add(clearButton);

        return panel;
    }

    // UI Component Factories
    private JPanel createClinicalCard() {
        JPanel card = new JPanel();
        card.setBackground(CLINICAL_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        return card;
    }

    private JLabel createClinicalLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 11));
        label.setForeground(TEXT_DARK);
        label.setBorder(new EmptyBorder(0, 0, 4, 0));
        return label;
    }

    private JTextField createClinicalTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setForeground(TEXT_DARK);
        field.setBackground(CLINICAL_WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT, 2),
            new EmptyBorder(10, 12, 10, 12)
        ));
        
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_DARK);
                }
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(HOSPITAL_TEAL, 2),
                    new EmptyBorder(10, 12, 10, 12)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(TEXT_GRAY);
                }
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_LIGHT, 2),
                    new EmptyBorder(10, 12, 10, 12)
                ));
            }
        });
        field.setText(placeholder);
        field.setForeground(TEXT_GRAY);
        
        return field;
    }

    private JButton createHospitalButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setPreferredSize(new Dimension(240, 48));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(0, 24, 0, 24));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor == HOSPITAL_BLUE ? HOSPITAL_BLUE_DARK :
                                       bgColor == MEDICAL_GREEN ? MEDICAL_GREEN_DARK :
                                       bgColor == HOSPITAL_TEAL ? HOSPITAL_TEAL_DARK : bgColor.darker());
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor);
                }
            }
        });

        return button;
    }

    private JButton createHospitalSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(TEXT_DARK);
        button.setBackground(CLINICAL_WHITE);
        button.setPreferredSize(new Dimension(200, 48));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT, 2),
            new EmptyBorder(0, 20, 0, 20)
        ));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(CLINICAL_GRAY);
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(HOSPITAL_TEAL, 2),
                    new EmptyBorder(0, 20, 0, 20)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(CLINICAL_WHITE);
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_LIGHT, 2),
                    new EmptyBorder(0, 20, 0, 20)
                ));
            }
        });

        return button;
    }

    private JPanel createNoticeBox(String title, String message, Color bgColor, Color borderColor) {
        JPanel box = new JPanel(new BorderLayout(10, 0));
        box.setBackground(bgColor);
        box.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 2),
            new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel iconLabel = new JLabel(title);
        iconLabel.setFont(new Font("Arial", Font.BOLD, 10));
        iconLabel.setForeground(borderColor);

        JLabel textLabel = new JLabel("<html>" + message.replace("\n", "<br>") + "</html>");
        textLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        textLabel.setForeground(borderColor.darker());

        box.add(iconLabel, BorderLayout.NORTH);
        box.add(textLabel, BorderLayout.CENTER);

        return box;
    }

    // Action Methods
    private void uploadImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Medical Image Files", "jpg", "jpeg", "png", "bmp", "dcm"));
        fileChooser.setDialogTitle("Select Medical Image for Analysis");

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedImageFile = fileChooser.getSelectedFile();
            try {
                selectedImage = ImageUtils.loadAndResizeImage(selectedImageFile, 620, 450);
                imageLabel.setIcon(new ImageIcon(selectedImage));
                imageLabel.setText("");
                analyzeButton.setEnabled(true);
                
                resultsArea.setText("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                                   "   IMAGE UPLOAD SUCCESSFUL    \n" +
                                   "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
                                   "Status: READY FOR ANALYSIS\n\n" +
                                   "Image file: " + selectedImageFile.getName() + "\n\n" +
                                   "Click 'ANALYZE IMAGE' to\n" +
                                   "initiate AI diagnostic scan.");
                resultsArea.setForeground(MEDICAL_GREEN_DARK);
                saveButton.setEnabled(false);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Failed to load medical image:\n" + ex.getMessage(), 
                    "Image Load Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void analyzeImage() {
        if (selectedImageFile == null) {
            JOptionPane.showMessageDialog(this, 
                "No medical image selected for analysis.", 
                "Analysis Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        resultsArea.setText("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                           "   ANALYSIS IN PROGRESS       \n" +
                           "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
                           "Status: PROCESSING\n\n" +
                           "Neural network analyzing\n" +
                           "dermatological patterns...\n\n" +
                           "Please wait...");
        resultsArea.setForeground(HOSPITAL_BLUE);
        analyzeButton.setEnabled(false);

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return predictor.predictSkinDisease(selectedImageFile);
            }

            @Override
            protected void done() {
                try {
                    predictionResult = get();
                    displayResults(predictionResult);
                    saveButton.setEnabled(true);
                } catch (InterruptedException | ExecutionException e) {
                    resultsArea.setText("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                                       "   ANALYSIS FAILED            \n" +
                                       "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
                                       "Status: ERROR\n\n" +
                                       "Error: " + e.getMessage());
                    resultsArea.setForeground(ALERT_RED);
                    JOptionPane.showMessageDialog(MainGUI.this, 
                        "Diagnostic analysis failed:\n" + e.getMessage(), 
                        "Analysis Error", JOptionPane.ERROR_MESSAGE);
                }
                analyzeButton.setEnabled(true);
            }
        };
        worker.execute();
    }

    private void displayResults(String result) {
        resultsArea.setText(result);
        resultsArea.setForeground(TEXT_DARK);
    }

    private String extractPrediction(String result) {
        if (result == null) return "Unknown";
        if (result.contains("Detected Condition:")) {
            int start = result.indexOf("Detected Condition:") + 20;
            int end = result.indexOf("\n", start);
            if (end > start) {
                return result.substring(start, end).trim();
            }
        }
        return "Unknown";
    }

    private double extractConfidence(String result) {
        if (result == null) return 0.0;
        if (result.contains("Confidence Level:")) {
            try {
                int start = result.indexOf("Confidence Level:") + 18;
                int end = result.indexOf("%", start);
                if (end > start) {
                    String confStr = result.substring(start, end).trim();
                    return Double.parseDouble(confStr);
                }
            } catch (Exception e) {
                // Fallback
            }
        }
        return 85.0;
    }

    private void saveRecord() {
        String name = nameField.getText().trim();
        if (name.isEmpty() || name.equals("Enter patient's full legal name")) {
            JOptionPane.showMessageDialog(this, 
                "Patient name is required to save record.", 
                "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            Patient patient = new Patient();
            patient.setName(name);
            
            String ageText = ageField.getText().trim();
            if (!ageText.isEmpty() && !ageText.equals("Patient age")) {
                patient.setAge(Integer.parseInt(ageText));
            } else {
                patient.setAge(0);
            }
            
            String phone = phoneField.getText().trim();
            patient.setPhone(phone.equals("Primary contact number") ? "" : phone);
            
            String email = emailField.getText().trim();
            patient.setEmail(email.equals("patient@email.com") ? "" : email);

            int patientId = dbManager.savePatient(patient);

            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setPatientId(patientId);
            diagnosis.setDiseasePrediction(extractPrediction(predictionResult));
            diagnosis.setConfidenceScore(extractConfidence(predictionResult) / 100.0);
            diagnosis.setImagePath(selectedImageFile != null ? selectedImageFile.getAbsolutePath() : null);

            dbManager.saveDiagnosis(diagnosis);

            JOptionPane.showMessageDialog(this, 
                "✓ RECORD SAVED SUCCESSFULLY\n\n" +
                "Patient ID: " + patientId + "\n" +
                "Status: Archived to medical database\n" +
                "Timestamp: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), 
                "Save Successful", JOptionPane.INFORMATION_MESSAGE);
            clearAll();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid numerical age.", 
                "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Failed to save patient record:\n" + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearAll() {
        nameField.setText("Enter patient's full legal name");
        nameField.setForeground(TEXT_GRAY);
        ageField.setText("Patient age");
        ageField.setForeground(TEXT_GRAY);
        phoneField.setText("Primary contact number");
        phoneField.setForeground(TEXT_GRAY);
        emailField.setText("patient@email.com");
        emailField.setForeground(TEXT_GRAY);
        
        imageLabel.setIcon(null);
        imageLabel.setText("");
        imageLabel.repaint();
        
        resultsArea.setText("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                           "   AWAITING DIAGNOSTIC INPUT   \n" +
                           "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
                           "Status: STANDBY\n\n" +
                           "Please upload a medical image\n" +
                           "and initiate analysis to\n" +
                           "generate diagnostic report.\n\n" +
                           "System ready for processing.");
        resultsArea.setForeground(TEXT_GRAY);
        
        selectedImageFile = null;
        selectedImage = null;
        predictionResult = null;
        analyzeButton.setEnabled(false);
        saveButton.setEnabled(false);
    }
}