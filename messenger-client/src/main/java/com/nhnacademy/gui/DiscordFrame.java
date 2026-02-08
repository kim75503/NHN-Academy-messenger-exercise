package com.nhnacademy.gui;

import com.nhnacademy.command.*;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.EventBus;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DiscordFrame extends JFrame {

    private final ClientContext ctx;
    private final CommandRegistry registry;
    private final CommandExecutor executor;

    // UI 모델
    private final java.util.LinkedHashSet<String> roomUserSet = new java.util.LinkedHashSet<>();

    private final DefaultListModel<String> roomModel = new DefaultListModel<>();
    private final JList<String> roomList = new JList<>(roomModel);

    private final DefaultListModel<String> messageModel = new DefaultListModel<>();
    private final JList<String> messageList = new JList<>(messageModel);

    private final DefaultListModel<String> userModel = new DefaultListModel<>();
    private final JList<String> userList = new JList<>(userModel);

    private final JTextField inputField = new JTextField();
    private final JLabel titleLabel = new JLabel("채팅");

    private final DefaultListModel<String> roomUserModel = new DefaultListModel<>();
    private final JList<String> roomUserList = new JList<>(roomUserModel);

    private final DefaultListModel<String> allUserModel = new DefaultListModel<>();
    private final JList<String> allUserList = new JList<>(allUserModel);

    // 현재 선택된 roomId (roomModel 문자열에서 파싱)
    private Long currentRoomId = null;
    private boolean initialLoaded = false;
    private boolean loginDialogOpen = false;

    public DiscordFrame(ClientContext ctx, CommandRegistry registry, CommandExecutor executor, EventBus eventBus) {
        this.ctx = ctx;
        this.registry = registry;
        this.executor = executor;





        setTitle("Messenger - Discord style (Swing)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 750);
        // 프레임 전체 배경색 설정
        getContentPane().setBackground(DiscordStyle.BG_BLACK);

        // ---------- Left: Rooms ----------
        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton btnRoomRefresh = new JButton("방 새로고침");
        JButton btnRoomCreate = new JButton("방 만들기");

        JPanel leftTop = new JPanel(new GridLayout(2, 1, 6, 6));
        leftTop.add(btnRoomRefresh);
        leftTop.add(btnRoomCreate);

        left.add(leftTop, BorderLayout.NORTH);
        // 스크롤 패널 없애기
        JScrollPane roomSp = new JScrollPane(roomList);
        DiscordStyle.setupScrollPane(roomSp, DiscordStyle.BG_BLACK);
        left.add(roomSp, BorderLayout.CENTER);

        left.setBackground(DiscordStyle.BG_BLACK);
        leftTop.setOpaque(false);
        DiscordStyle.setupButton(btnRoomRefresh, DiscordStyle.DISCORD_BLUE);
        DiscordStyle.setupButton(btnRoomCreate, new Color(35, 165, 89));
        DiscordStyle.setupList(roomList, DiscordStyle.BG_SIDEBAR);
        // ---------- Center: Chat ----------
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(DiscordStyle.BG_BLACK);
        center.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 8));

        JPanel centerTop = new JPanel(new BorderLayout());
        centerTop.setBackground(DiscordStyle.BG_BLACK);
        centerTop.setPreferredSize(new Dimension(0, 50));
        centerTop.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DiscordStyle.LINE_GRAY));
        JPanel leftSpacer = new JPanel();
        leftSpacer.setPreferredSize(new Dimension(80, 0));
        leftSpacer.setOpaque(false);
        centerTop.add(leftSpacer, BorderLayout.WEST);

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 15f));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        centerTop.add(titleLabel, BorderLayout.CENTER);

        JButton btnLeave = new JButton("나가기");
        // 평소엔 어두운 회색, 호버 시 파란색으로 변합니다.
        DiscordStyle.setupButton(btnLeave, new Color(45, 47, 52));
        centerTop.add(btnLeave, BorderLayout.EAST);

        center.add(centerTop, BorderLayout.NORTH);

        // 날짜선
        JPanel chatContentWrapper = new JPanel(new BorderLayout());
        chatContentWrapper.setOpaque(false);

        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("< yyyy년 M월 d일 >");
        DiscordStyle.DiscordSeperator dateLine = new DiscordStyle.DiscordSeperator(now.format(formatter));
        chatContentWrapper.add(dateLine, BorderLayout.NORTH);

        messageList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DiscordStyle.setupList(messageList, DiscordStyle.BG_BLACK);

        JScrollPane messageSp = new JScrollPane(messageList);
        DiscordStyle.setupScrollPane(messageSp, DiscordStyle.BG_BLACK);
        chatContentWrapper.add(messageSp, BorderLayout.CENTER);

        center.add(chatContentWrapper, BorderLayout.CENTER);

        JPanel inputBar = new JPanel(new BorderLayout(12, 0));
        inputBar.setOpaque(false);
        inputBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        inputField.setBackground(new Color(30, 31, 34));
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(Color.WHITE);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                new DiscordStyle.RoundedBorder(20, DiscordStyle.LINE_GRAY),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JButton btnSend = new JButton("전송");
        DiscordStyle.setupButton(btnSend, DiscordStyle.DISCORD_BLUE);
        btnSend.setBorder(BorderFactory.createCompoundBorder(
                new DiscordStyle.RoundedBorder(10, DiscordStyle.DISCORD_BLUE),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));

        inputBar.add(inputField, BorderLayout.CENTER);
        inputBar.add(btnSend, BorderLayout.EAST);
        center.add(inputBar, BorderLayout.SOUTH);

        btnLeave.addActionListener(e -> {
            if (currentRoomId == null) return;
            runCommand("/roomexit", new String[]{ String.valueOf(currentRoomId) });
            currentRoomId = null;
            titleLabel.setText("채팅");
            setUsers(List.of());
            setMessages(List.of());
        });
        roomList.setCellRenderer(new DiscordStyle.RoomIconRenderer());
        roomUserList.setCellRenderer(new DiscordStyle.UserStatusRender());
        allUserList.setCellRenderer(new DiscordStyle.UserStatusRender());
        // ---------- Right: Users ----------
        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel usersLabel = new JLabel("참여자");
        usersLabel.setFont(usersLabel.getFont().deriveFont(14f));
        right.add(usersLabel, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBorder(null);

        JScrollPane roomUserSp = new JScrollPane(roomUserList);
        DiscordStyle.setupScrollPane(roomUserSp, DiscordStyle.BG_BLACK);

        JScrollPane allUserSp = new JScrollPane(allUserList);
        DiscordStyle.setupScrollPane(allUserSp, DiscordStyle.BG_BLACK);

        tabs.addTab("Room", roomUserSp);
        tabs.addTab("All", allUserSp);
        DiscordStyle.setupTabbedPane(tabs);

        right.add(tabs, BorderLayout.CENTER);
        roomUserList.setCellRenderer(new DiscordStyle.UserStatusRender());
        allUserList.setCellRenderer(new DiscordStyle.UserStatusRender());
        JButton btnAllUserRefresh = new JButton("전체유저 새로고침");
        DiscordStyle.setupButton(btnAllUserRefresh, new Color(45,47,52));
        right.add(btnAllUserRefresh, BorderLayout.SOUTH);

        btnAllUserRefresh.addActionListener(e -> runCommand("/userlist", new String[]{}));

        right.setBackground(DiscordStyle.BG_BLACK);
        usersLabel.setForeground(DiscordStyle.BG_TEXT_PRIMARY);
        DiscordStyle.setupList(roomUserList, DiscordStyle.BG_CHANNELS);
        DiscordStyle.setupList(allUserList, DiscordStyle.BG_CHANNELS);
        DiscordStyle.setupButton(btnAllUserRefresh, new Color(78, 80, 88));
        // ---------- Split ----------
        JSplitPane centerRight = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, center, right);
        centerRight.setResizeWeight(0.75);

        JSplitPane all = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, centerRight);
        all.setResizeWeight(0.22);

        setContentPane(all);

        // 스플릿바 디자인 깔끔하게 정리
        centerRight.setDividerSize(1);
        centerRight.setBorder(null);
        all.setDividerSize(1);
        all.setBorder(null);
        // ---------- EventBus Listener (화면 갱신) ----------
        eventBus.add(new SwingEventListener(this));

        // ---------- UI Actions ----------
        btnRoomRefresh.addActionListener(e -> runCommand("/roomlist", new String[]{}));

        btnRoomCreate.addActionListener(e -> {
            RoomCreateDialog dialog = new RoomCreateDialog(this);
            dialog.setVisible(true);
            String roomName = dialog.getRoomName();
            if (roomName != null && !roomName.isBlank()) {
                runCommand("/roomcreate", new String[]{roomName.trim()});
                runCommand("/roomlist", new String[]{});
            }
        });
        btnLeave.addActionListener(e -> {
            if (currentRoomId == null) return;
            runCommand("/roomexit", new String[]{ String.valueOf(currentRoomId) });

            currentRoomId = null;
            titleLabel.setText("채팅");
            setMessages(List.of());
            setRoomUsers(List.of()); // ✅ room 유저 초기화
        });

        btnLeave.addActionListener(e -> {
            if (currentRoomId == null) return;
            runCommand("/roomexit", new String[]{ String.valueOf(currentRoomId) });

            currentRoomId = null;
            titleLabel.setText("채팅");
            setMessages(List.of());
            setRoomUsers(List.of()); // ✅ room 유저 초기화
        });

        roomList.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            String selected = roomList.getSelectedValue();
            if (selected == null) return;
            String[] parts = selected.split("\\s+");
            String roomName = (parts.length >= 2) ? parts[1] : selected;
            Long roomId = parseRoomId(selected);
            if (roomId == null) return;
            currentRoomId = roomId;
            titleLabel.setText("# " + roomName);
            runCommand("/roomenter", new String[]{String.valueOf(roomId)});
            runCommand("/history", new String[]{String.valueOf(roomId), "50"});
        });

        btnSend.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage()); // 엔터 전송

        if (!ctx.session().isLoggedIn()) {
            showLoginDialog();
            return;
        }


        roomUserList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    String selected = roomUserList.getSelectedValue();
                    if (selected == null) return;
                    String receiverId = parseUserId(selected);
                    openWhisperDialog(receiverId);
                }
            }
        });

        allUserList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    String selected = allUserList.getSelectedValue();
                    if (selected == null) return;
                    String receiverId = parseUserId(selected);
                    openWhisperDialog(receiverId);
                }
            }
        });
    }
    private void showLoginDialog() {
        if (loginDialogOpen) return;
        loginDialogOpen = true;

        LoginDialog dialog = new LoginDialog(this);
        dialog.setVisible(true); // 여기서 대기

        if (dialog.isSuccessful()) {
            runCommand("/login", new String[]{dialog.getUserId(), dialog.getPassword()});
        }

        loginDialogOpen = false;
    }
    private void sendMessage() {
        if (currentRoomId == null) {
            JOptionPane.showMessageDialog(this, "방을 먼저 선택하세요.");
            return;
        }
        String text = inputField.getText().trim();
        if (text.isBlank()) return;

        inputField.setText("");

        String time = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("a h:mm"));

        // [수정] HTML 태그로 아이디는 노란색 굵게, 시간은 회색 작게 표시
        String formattedMsg = "<html><div style='margin-bottom:5px;'>" +
                "<b><font color='#FEE75C'>me</font></b> " +
                "<font color='#949BA4' size='2'>" + time + "</font><br>" +
                "<font color='white'>" + text + "</font></div></html>";

        String[] args = buildSendArgs(currentRoomId, text);
        runCommand("/send", args);

        appendMessage(formattedMsg);
    }

    private void runCommand(String commandName, String[] args) {
        Command cmd = registry.find(commandName);
        if (cmd == null) {
            JOptionPane.showMessageDialog(this, "정의되지 않은 커맨드: " + commandName);
            return;
        }

        if (cmd.requiresLogin() && !ctx.session().isLoggedIn()) {
            JOptionPane.showMessageDialog(this, "먼저 로그인 해주세요.");
            showLoginDialog();
            return;
        }

        executor.submit(ctx, cmd, args, result -> handleResult(cmd, args, result));
    }

    private void handleResult(Command cmd, String[] prevArgs, CommandResult result) {
        if ("/login".equalsIgnoreCase(cmd.name()) && result instanceof CommandResult.Ok) {
            if (!initialLoaded) {
                initialLoaded = true;
                runCommand("/userlist", new String[]{});
                runCommand("/roomlist", new String[]{});
            }
        }
        if (result instanceof CommandResult.Ok ok) {
            // 필요하면 ok.message 출력/상태바 표시
            // appendMessage("[system] " + ok.message());
            return;
        }

        if (result instanceof CommandResult.Error err) {
            JOptionPane.showMessageDialog(this, err.code() + "\n" + err.message(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (result instanceof CommandResult.NeedInput ni) {
            // ✅ GUI에서는 다이얼로그로 추가 입력 받아서 args를 채우고 다시 실행
            String[] extraArgs = NeedInputDialog.ask(this, ni);
            if (extraArgs == null) return; // 취소

            String[] merged = merge(prevArgs, extraArgs);
            executor.submit(ctx, cmd, merged, r2 -> handleResult(cmd, merged, r2));
        }
    }

    private static String[] merge(String[] a, String[] b) {
        List<String> list = new ArrayList<>();
        if (a != null) for (String s : a) list.add(s);
        if (b != null) for (String s : b) list.add(s);
        return list.toArray(new String[0]);
    }

    private static String[] buildSendArgs(Long roomId, String text) {
        // message를 공백 split해서 args로 만드는 기본 버전
        String[] parts = text.split("\\s+");
        String[] args = new String[1 + parts.length];
        args[0] = String.valueOf(roomId);
        System.arraycopy(parts, 0, args, 1, parts.length);
        return args;
    }

    // roomModel 표시 형태를 너가 정해야 함.
    // 예: "123456789 - General (15)" 라고 넣어두고, 앞 숫자만 파싱
    private static Long parseRoomId(String display) {
        try {
            String head = display.split("\\s+")[0]; // 맨 앞이 roomId라고 가정
            return Long.parseLong(head);
        } catch (Exception e) {
            return null;
        }
    }

    // ====== SwingEventListener가 호출할 화면 갱신 메서드들 ======
    public void setRoomsFromDisplayStrings(java.util.List<String> rooms) {
        roomModel.clear();
        for (String r : rooms) roomModel.addElement(r);
    }

    public void setUsers(java.util.List<String> users) {
        userModel.clear();
        for (String u : users) userModel.addElement(u);
    }

    public void setMessages(java.util.List<String> messages) {
        messageModel.clear();
        for (String m : messages) messageModel.addElement(m);
        // 스크롤 아래로
        if (!messageModel.isEmpty()) messageList.ensureIndexIsVisible(messageModel.size() - 1);
    }

    public void appendMessage(String msg) {
        String wrappedMsg = "<html><body style='width: 550px; padding: 5px 15px; word-wrap: break-word;'>"
                + msg + "</body></html>";
        messageModel.addElement(wrappedMsg);
        messageList.ensureIndexIsVisible(messageModel.size() - 1);
    }

    public Long getCurrentRoomId() {
        return currentRoomId;
    }

    private void openWhisperDialog(String receiverId) {
        if (receiverId == null || receiverId.isBlank()) return;

        String msg = javax.swing.JOptionPane.showInputDialog(this, receiverId + "에게 보낼 메시지");
        if (msg == null || msg.isBlank()) return;

        // /w <receiverId> <message...>
        runCommand("/w", new String[]{ receiverId, msg.trim() });
    }

    private String parseUserId(String display) {
        // display 포맷을 우리가 정해야 함.
        // 예: "bob (온라인)" 또는 "bob"
        // 가장 안전: 첫 토큰을 id로 쓰기
        return display.split("\\s+")[0].trim();
    }

    public void setRoomUsers(java.util.List<String> users) {
        roomUserSet.clear();
        roomUserModel.clear();
        for (String u : users) {
            if (u == null) continue;
            String id = u.trim()+ " (온라인)";
            if (id.isBlank()) continue;
            if (roomUserSet.add(id)) {
                roomUserModel.addElement(id);
            }
        }
    }
    public void addRoomUser(String userId) {
        if (userId == null) return;
        String id = userId.trim();
        if (id.isBlank()) return;

        if (roomUserSet.add(id)) {
            roomUserModel.addElement(id);
        }
    }

    public void removeRoomUser(String userId) {
        if (userId == null) return;
        String id = userId.trim();
        if (id.isBlank()) return;

        if (roomUserSet.remove(id)) {
            // 모델에서 찾아 제거
            for (int i = 0; i < roomUserModel.size(); i++) {
                if (roomUserModel.get(i).equals(id)) {
                    roomUserModel.remove(i);
                    break;
                }
            }
        }
    }

    public void setAllUsers(java.util.List<String> users) {
        allUserModel.clear();
        for (String u : users) allUserModel.addElement(u);
    }


}
