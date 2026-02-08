package com.nhnacademy.gui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DiscordStyle {
    // [색상]
    public static final Color BG_BLACK = new Color(0,0,0);
    public static final Color BG_SIDEBAR = BG_BLACK;
    public static final Color BG_CHANNELS = BG_BLACK;
    public static final Color BG_CHAT= BG_BLACK;
    public static final Color BG_TEXT_PRIMARY = new Color(219, 222, 225);
    public static final Color DISCORD_BLUE = new Color(88, 101, 242);
    public static final Color DISCORD_GREEN = new Color(35, 165, 89);
    public static final Color DISCORD_RED = new Color(242, 63, 66);
    public static final Color LINE_GRAY = new Color(45,47,52);
    public static final Color BG_DIALOG = new Color(43, 45, 49);

    // 둥근 테두리
    public static class RoundedBorder extends AbstractBorder{
        private final int radius;
        private final Color color;
        public RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.drawRoundRect(x, y, width -1, height -1, radius, radius);
            g2d.dispose();
        }
    }
    public static void setupRoundedTextField(JTextField field) {
        field.setBackground(new Color(30,31,34));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setColumns(20);
        field.setBorder(BorderFactory.createCompoundBorder(
           new RoundedBorder(15, LINE_GRAY),
           BorderFactory.createEmptyBorder(10,15,10,15)
        ));
    }
    // 온라인 오프라인 표시
    public static class UserStatusRender extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            String text = (value != null) ? value.toString() : "";

            label.setIcon(new Icon() {
                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    boolean isOnline = text.contains("온라인") || text.equals("moon") || text.equals("kim") || text.equals("marco");

                    g2.setColor(isOnline ? DISCORD_GREEN : new Color(128, 132, 142));
                    g2.fillOval(18, 11, 10, 10);
                    g2.dispose();
                }
                @Override public int getIconWidth() { return 40; } @Override public int getIconHeight() { return 30; }
            });
            return label;
        }
    }
    public static class RoomIconRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            String text = value.toString();
            String initial = text.length() > 0 ? text.substring(0,1).toUpperCase(): "?";
            label.setIcon(new Icon() {
                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // 선택 시 파란색, 기본은 어두운 배경
                    g2.setColor(isSelected ? DISCORD_BLUE : new Color(49, 51, 56));
                    g2.fillOval(5, 5, 30, 30); // 동그란 배경

                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                    // 글자를 원 중앙에 배치하기 위한 좌표 계산
                    FontMetrics fm = g2.getFontMetrics();
                    int tx = 5 + (30 - fm.stringWidth(initial)) / 2;
                    int ty = 5 + (30 - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(initial, tx, ty);
                    g2.dispose();
                }
                @Override public int getIconWidth() { return 45; }
                @Override public int getIconHeight() { return 40; }
            });
            label.setText(text); // 아이콘 옆에 방 이름 출력
            return label;
        }
    }
    public static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = new Color(255, 255, 255, 50);
            this.trackColor = new Color(0,0,0,0);
        }
        @Override
        protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }
        @Override
        protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }
        private JButton createZeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            return btn;
        }
        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            int width = 4;
            int x = r.x + (r.width - width) / 2;
            g2.fillRoundRect(x, r.y + 5, width, r.height - 10, 10, 10);
            g2.dispose();
        }
    }
    public static void setupTabbedPane(JTabbedPane tabs) {
        tabs.setOpaque(true);
        tabs.setBackground(BG_BLACK); // 탭 바 배경색
        tabs.setForeground(Color.WHITE);
        tabs.setBorder(null);

        UIManager.put("TabbedPane.selected", new Color(66, 69, 74));
        UIManager.put("TabbedPane.contentAreaColor", BG_BLACK);
        UIManager.put("TabbedPane.borderHighlightColor", BG_BLACK);
        UIManager.put("TabbedPane.darkShadow", BG_BLACK);
        SwingUtilities.updateComponentTreeUI(tabs);

        for (int i = 0; i < tabs.getTabCount(); i++) {
            JLabel lbl = new JLabel(tabs.getTitleAt(i), SwingConstants.CENTER);
            lbl.setPreferredSize(new Dimension(60, 25));
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            tabs.setTabComponentAt(i, lbl);
        }
    }
    public static void setupScrollPane(JScrollPane sp, Color bg) {
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getViewport().setBackground(bg);
        sp.setBackground(bg);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        sp.getVerticalScrollBar().setOpaque(false);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    }
    // 이름 색상 넣으면 디코 버튼 반환
    public static void setupButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(new Color(220,221,222));
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
           BorderFactory.createLineBorder(new Color(255,255,255,30),1),
           new EmptyBorder(8,15,8,15)
        ));
        // 마우스 올리면 색상 변경 (호버 효과)
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(DISCORD_BLUE);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
    }
    // 리스트 스타일 (배경색에 따라 글자색/ 선택색 세팅)
    public static void setupList(JList<?> list, Color bg) {
        list.setBackground(bg);
        list.setForeground(BG_TEXT_PRIMARY);
        list.setSelectionBackground(new Color(78, 80, 88,150));
        list.setSelectionForeground(Color.WHITE);
        list.setFixedCellHeight(40);
        list.setBorder(new EmptyBorder(10,10,10,10));
    }
    public static void setupTextField(JTextField field) {
        field.setBackground(new Color(30, 31, 34));
        field.setForeground(BG_TEXT_PRIMARY);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
           BorderFactory.createLineBorder(new Color(20, 20,22),1),
           new EmptyBorder(8,12,8,12)
        ));
    }
    public static class DiscordSeperator extends JPanel {
        private final String text;
        public DiscordSeperator(String text) {
            this.text = text;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(20,10,20,10));
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 =(Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int midY = h/2;

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            int textHeight = fm.getAscent();
            g2.setColor(LINE_GRAY);
            // 왼쪽 선
            g2.drawLine(0, midY, (w / 2) - (textWidth / 2) - 10, midY);
            // 오른쪽 선
            g2.drawLine((w / 2) + (textWidth / 2) + 10, midY, w, midY);

            // 텍스트 그리기
            g2.setColor(new Color(150, 155, 160)); // 약간 밝은 회색 텍스트
            g2.drawString(text, (w / 2) - (textWidth / 2), midY + (textHeight / 3));

            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(super.getPreferredSize().width, 40);
        }
    }
}
