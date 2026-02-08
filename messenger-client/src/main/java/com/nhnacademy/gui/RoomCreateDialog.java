package com.nhnacademy.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class RoomCreateDialog extends JDialog {
    private final JTextField nameField = new JTextField();
    private String roomName = null;
    private Point initialClick;

    public RoomCreateDialog(JFrame parent) {
        super(parent, "Create Server", true);
        setUndecorated(true);
        setSize(396, 296);
        setLocationRelativeTo(parent);

        Color blurple = DiscordStyle.DISCORD_BLUE; //
        Color bg = new Color(49, 51, 56);
        Color inputBg = new Color(30, 31, 34);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(bg);
        mainPanel.setBorder(BorderFactory.createLineBorder(blurple, 2));

        MouseAdapter dragListener = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { initialClick = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                setLocation(getLocation().x + e.getX() - initialClick.x,
                        getLocation().y + e.getY() - initialClick.y);
            }
        };
        mainPanel.addMouseListener(dragListener);
        mainPanel.addMouseMotionListener(dragListener);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;

        JLabel title = new JLabel("방 생성하기");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 10, 0);
        content.add(title, gbc);

        JLabel sub = new JLabel("새로운 방의 이름을 입력해주세요.");
        sub.setForeground(new Color(181, 186, 193));
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 20, 0);
        content.add(sub, gbc);

        nameField.setBackground(inputBg);
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(Color.WHITE);
        nameField.setPreferredSize(new Dimension(0, 38));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                new DiscordStyle.RoundedBorder(5, inputBg.brighter()),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 25, 0);
        content.add(nameField, gbc);

        // 하단 버튼부 (취소 / 생성)
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setOpaque(false);

        JButton btnCancel = new JButton("취소");
        DiscordStyle.setupButton(btnCancel, new Color(74, 77, 83));
        btnCancel.addActionListener(e -> dispose());

        JButton btnCreate = new JButton("생성");
        DiscordStyle.setupButton(btnCreate, blurple);
        btnCreate.addActionListener(e -> {
            if (!nameField.getText().trim().isEmpty()) {
                roomName = nameField.getText().trim();
                dispose();
            }
        });

        btnPanel.add(btnCancel); btnPanel.add(btnCreate);
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 0, 0);
        content.add(btnPanel, gbc);

        mainPanel.add(content, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    public String getRoomName() { return roomName; }
}