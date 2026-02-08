package com.nhnacademy.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginDialog extends JDialog {
    private final JTextField idField = new JTextField();
    private final JPasswordField pwField = new JPasswordField();
    private boolean loginSuccessful = false;
    private String userId, password;

    private Point initialClick;

    public LoginDialog(JFrame parent) {
        super(parent, "Login", true);
        setUndecorated(true);
        setSize(780, 480);
        setLocationRelativeTo(parent);

        Color blurple = DiscordStyle.DISCORD_BLUE; //
        Color unifiedBg = new Color(49, 51, 56);
        Color inputBg = new Color(30, 31, 34);

        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(unifiedBg);
        mainContainer.setBorder(BorderFactory.createLineBorder(blurple, 15));

        MouseAdapter dragListener = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                initialClick = e.getPoint();
                getComponentAt(initialClick);
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                int thisX = getLocation().x;
                int thisY = getLocation().y;

                int xMoved = e.getX() - initialClick.x;
                int yMoved = e.getY() - initialClick.y;

                int X = thisX + xMoved;
                int Y = thisY + yMoved;
                setLocation(X, Y);
            }
        };
        mainContainer.addMouseListener(dragListener);
        mainContainer.addMouseMotionListener(dragListener);

        JPanel splitPane = new JPanel(new GridLayout(1, 2));
        splitPane.setOpaque(false);

        // ----- [왼쪽 패널: 입력 폼] -----
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setOpaque(false);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;

        JLabel title = new JLabel("Welcome back!");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 10, 0);
        leftPanel.add(title, gbc);

        JLabel subTitle = new JLabel("We're so excited to see you again!");
        subTitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subTitle.setForeground(new Color(181, 186, 193));
        subTitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 30, 0);
        leftPanel.add(subTitle, gbc);

        addDiscordLabel(leftPanel, "아이디 (ID)", gbc, 2);
        setupSlimField(idField, inputBg);
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 20, 0);
        leftPanel.add(idField, gbc);

        addDiscordLabel(leftPanel, "비밀번호 (PASSWORD)", gbc, 4);
        setupSlimField(pwField, inputBg);
        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 35, 0);
        leftPanel.add(pwField, gbc);

        JButton btnLogin = new JButton("로그인");
        DiscordStyle.setupButton(btnLogin, blurple);
        btnLogin.setBackground(blurple);
        btnLogin.setPreferredSize(new Dimension(0, 45));
        btnLogin.addActionListener(e -> onLogin());
        pwField.addActionListener(e -> onLogin());

        gbc.gridy = 6; gbc.insets = new Insets(0, 0, 0, 0);
        leftPanel.add(btnLogin, gbc);

        // ----- [오른쪽 패널: NHN 로고 영역] -----
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel logo = new JLabel("<html><div style='text-align:center;'>" +
                "<span style='font-size:48px; color:white; font-weight:bold;'>NHN</span><br>" +
                "<span style='font-size:18px; color:#B5BAB1;'>NHN-Link로 로그인</span>" +
                "</div></html>");
        rightPanel.add(logo);

        splitPane.add(leftPanel);
        splitPane.add(rightPanel);
        mainContainer.add(splitPane, BorderLayout.CENTER);

        setContentPane(mainContainer);
    }

    private void addDiscordLabel(JPanel p, String text, GridBagConstraints gbc, int y) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(new Color(142, 146, 151));
        gbc.gridy = y; gbc.insets = new Insets(0, 0, 8, 0);
        p.add(l, gbc);
    }

    private void setupSlimField(JTextField field, Color bg) {
        field.setBackground(bg);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setPreferredSize(new Dimension(0, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
                new DiscordStyle.RoundedBorder(3, bg.brighter()),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    private void onLogin() {
        if (!idField.getText().trim().isEmpty()) {
            this.userId = idField.getText().trim();
            this.password = new String(pwField.getPassword());
            this.loginSuccessful = true;
            dispose();
        }
    }

    public boolean isSuccessful() { return loginSuccessful; }
    public String getUserId() { return userId; }
    public String getPassword() { return password; }
}