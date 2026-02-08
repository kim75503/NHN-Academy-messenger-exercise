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
    private final java.util.Map<Long, String> roomNameById = new java.util.HashMap<>();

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

    // ===== View mode =====
    private enum ViewMode { ROOM, DM }
    private ViewMode viewMode = ViewMode.ROOM;

    // 현재 보고 있는 DM 상대
    private String currentDmPeer = null;

    // DM 히스토리: 상대 id -> 메시지 리스트
    private final java.util.Map<String, java.util.List<String>> dmHistory = new java.util.LinkedHashMap<>();

    // DM 목록(왼쪽에 표시)
    private final DefaultListModel<String> dmModel = new DefaultListModel<>();
    private final JList<String> dmList = new JList<>(dmModel);

    public DiscordFrame(ClientContext ctx, CommandRegistry registry, CommandExecutor executor, EventBus eventBus) {
        this.ctx = ctx;
        this.registry = registry;
        this.executor = executor;

        setTitle("Messenger - "+ ctx.session().getUserId());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 750);
        // 프레임 전체 배경색 설정
        getContentPane().setBackground(DiscordStyle.BG_BLACK);

        // ---------- Left: Rooms ----------
        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        left.setBackground(DiscordStyle.BG_BLACK);

        JButton btnRoomRefresh = new JButton("방 새로고침");
        JButton btnRoomCreate = new JButton("방 만들기");
        DiscordStyle.setupButton(btnRoomRefresh, DiscordStyle.DISCORD_BLUE);
        DiscordStyle.setupButton(btnRoomCreate, new Color(35,165,89));

        JPanel leftTop = new JPanel(new GridLayout(2, 1, 6, 6));
        leftTop.setOpaque(false);
        leftTop.add(btnRoomRefresh);
        leftTop.add(btnRoomCreate);
        left.add(leftTop, BorderLayout.NORTH);

        JPanel leftCenter = new JPanel(new GridLayout(2, 1, 15, 15)); // 간격 확보
        leftCenter.setOpaque(false);

        Border sectionBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(66, 69, 74), 1), // 테두리 선 색상
                BorderFactory.createEmptyBorder(8, 8, 8, 8)              // 내부 여백
        );

        JPanel roomsPanel = new JPanel(new BorderLayout(4,4));
        roomsPanel.setOpaque(false);
        roomsPanel.setBorder(sectionBorder);

        JLabel roomsLabel = new JLabel(" Rooms");
        roomsLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        roomsLabel.setForeground(new Color(142, 146, 151));

        JScrollPane roomSp = new JScrollPane(roomList);
        DiscordStyle.setupScrollPane(roomSp, DiscordStyle.BG_BLACK);
        DiscordStyle.setupList(roomList, DiscordStyle.BG_SIDEBAR);
        roomsPanel.add(roomsLabel, BorderLayout.NORTH);
        roomsPanel.add(roomSp, BorderLayout.CENTER);

        JPanel dmPanel = new JPanel(new BorderLayout(4, 4));
        dmPanel.setOpaque(false);
        dmPanel.setBorder(sectionBorder);

        JLabel dmLabel = new JLabel(" DIRECT MESSAGES");
        dmLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        dmLabel.setForeground(new Color(142, 146, 151));

        JScrollPane dmSp = new JScrollPane(dmList);
        DiscordStyle.setupScrollPane(dmSp, DiscordStyle.BG_BLACK);
        DiscordStyle.setupList(dmList, DiscordStyle.BG_SIDEBAR); // DM 리스트도 디스코드 스타일로!
        dmPanel.add(dmLabel, BorderLayout.NORTH);
        dmPanel.add(dmSp, BorderLayout.CENTER);

        leftCenter.add(roomsPanel);
        leftCenter.add(dmPanel);
        left.add(leftCenter, BorderLayout.CENTER);
        // ---------- Center: Chat ----------
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(DiscordStyle.BG_BLACK);
        center.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 8));

        JPanel centerTop = new JPanel(new BorderLayout());
        centerTop.setBackground(DiscordStyle.BG_BLACK);
        centerTop.setPreferredSize(new Dimension(0, 50));
        centerTop.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DiscordStyle.LINE_GRAY));

        JButton btnEnter = new JButton("입장");
        DiscordStyle.setupButton(btnEnter, new Color(35, 165, 89));
        btnEnter.setPreferredSize(new Dimension(80, 0));
        btnEnter.setVisible(false);
        centerTop.add(btnEnter, BorderLayout.WEST);

        JButton btnLeave = new JButton("나가기");
        DiscordStyle.setupButton(btnLeave, new Color(45, 47, 52));
        btnLeave.setPreferredSize(new Dimension(80, 0)); // 입장 버튼과 크기 통일
        btnLeave.setVisible(false); // 처음엔 숨김
        centerTop.add(btnLeave, BorderLayout.EAST);

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 15f));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        centerTop.add(titleLabel, BorderLayout.CENTER);

        center.add(centerTop, BorderLayout.NORTH);

        btnEnter.addActionListener(e -> {
            String selected = roomList.getSelectedValue();
            if (selected == null) return;

            Long roomId = extractRoomId(selected);
            currentRoomId = roomId;

            runCommand("/roomenter", new String[]{String.valueOf(roomId)});
            runCommand("/history", new String[]{String.valueOf(roomId), "50"});

            btnEnter.setVisible(false);
            btnLeave.setVisible(true);
            titleLabel.setText("# " + extractRoomName(selected));
        });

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

            roomUserSet.clear();
            roomUserModel.clear();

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

        roomList.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            String selected = roomList.getSelectedValue();
            if (selected == null) return;

            // 1. 뷰 모드 전환 (DM 보다가 방 누르면 전환되어야 함)
            viewMode = ViewMode.ROOM;
            currentDmPeer = null;

            Long roomId = extractRoomId(selected);
            String roomName = extractRoomName(selected);
            if (roomId == null) return;

            // 2. 💡 [핵심 로직] 현재 입장한 방인지 체크
            if (roomId.equals(currentRoomId)) {
                // 이미 들어와 있는 방이면? 버튼 숨기고 바로 채팅 보여줌
                btnEnter.setVisible(false);
                btnLeave.setVisible(true); // 이미 있는 나가기 버튼 활용
                titleLabel.setText("# " + roomName);
                runCommand("/history", new String[]{String.valueOf(roomId), "50"});
            } else {
                // 아직 안 들어간 방이면? [입장] 버튼 보여주고 채팅은 막음
                btnEnter.setVisible(true);
                btnLeave.setVisible(false); // 입장 전엔 나가기 버튼 숨김
                titleLabel.setText("미리보기: " + roomName);

                // 안내 문구 출력 (중앙 화면)
                messageModel.clear();
                messageModel.addElement("<html><body style='text-align:center; padding-top:100px;'>" +
                        "<font color='#949BA4' size='5'>이 방에 입장하지 않았습니다.</font><br>" +
                        "<font color='#949BA4'>상단의 <b>[입장]</b> 버튼을 눌러 채팅에 참여하세요.</font></body></html>");
            }
        });

        btnSend.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage()); // 엔터 전송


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

        dmList.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            String selected = dmList.getSelectedValue();
            if (selected == null) return;

            String peerId = parseUserId(selected); // "moon" 또는 "moon (new)" 같은 표시여도 id만 뽑기
            openDm(peerId);
        });

        if (!ctx.session().isLoggedIn()) {
            showLoginDialog();
        }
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
        String text = inputField.getText().trim();
        if (text.isBlank()) return;
        inputField.setText("");

        // 1) 슬래시 커맨드 처리 (예: /w, /roomlist 등)
        if (text.startsWith("/")) {
            runSlashCommand(text);
            return;
        }

        // 2) DM 모드일 때
        if (viewMode == ViewMode.DM) {
            if (currentDmPeer == null) {
                JOptionPane.showMessageDialog(this, "DM 상대를 먼저 선택하세요.");
                return;
            }
            runCommand("/w", new String[]{ currentDmPeer, text });
            return;
        }
        // 3) Room 모드
        if (currentRoomId == null) {
            JOptionPane.showMessageDialog(this, "방을 먼저 선택하세요.");
            return;
        }
        runCommand("/send", buildSendArgs(currentRoomId, text));
    }

    private void runSlashCommand(String line) {
        // 예: "/w moon hi there" 또는 "/roomlist"
        String[] parts = line.trim().split("\\s+", 3);
        String cmd = parts[0];

        // /w는 message에 공백이 들어가므로 3개로 자르는 게 중요함
        if ("/w".equalsIgnoreCase(cmd)) {
            if (parts.length < 3) {
                JOptionPane.showMessageDialog(this, "사용법: /w <receiverId> <message...>");
                return;
            }
            String peer = parts[1];
            String msg = parts[2];

            openDm(peer); // DM 창으로 전환(디스코드 느낌)
            runCommand("/w", new String[]{ peer, msg });

            appendDm(peer, "[me -> " + peer + "] " + msg); // ✅ DM 히스토리에 저장
            return;
        }

        // /send를 직접 칠 수도 있게 하고 싶으면:
        // /send <message...> 를 현재방에 보내기
        if ("/send".equalsIgnoreCase(cmd)) {
            if (currentRoomId == null) {
                JOptionPane.showMessageDialog(this, "방을 먼저 선택하세요.");
                return;
            }
            if (parts.length < 2) return;
            String msg = line.substring(cmd.length()).trim();
            String[] args = buildSendArgs(currentRoomId, msg);
            runCommand("/send", args);
            appendMessage("[me] " + msg);
            return;
        }

        // 그 외 커맨드: args는 공백 split로 처리 (간단 버전)
        String[] args = (parts.length >= 2) ? line.substring(cmd.length()).trim().split("\\s+") : new String[]{};
        if (args.length == 1 && args[0].isBlank()) args = new String[]{};

        runCommand(cmd, args);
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
            setTitle("Messenger - " + ctx.session().getUserId());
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
        // 발신자와 수신자의 아이디가 같다면 귓말 X
        if (receiverId.equals(ctx.session().getUserId())) {
            JOptionPane.showMessageDialog(this, "자신에게 귓속말을 보낼수 없습니다.");
            return;
        }

        String msg = JOptionPane.showInputDialog(this, receiverId + "에게 보낼 메시지");
        if (msg == null || msg.isBlank()) return;

        // DM 뷰로 이동
        openDm(receiverId);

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
                if (roomUserModel.get(i).startsWith(id)) {
                    roomUserModel.remove(i);
                    break;
                }
            }
        }
    }

    private void openDm(String peerId) {
        if (peerId == null || peerId.isBlank()) return;

        viewMode = ViewMode.DM;
        currentDmPeer = peerId;
        titleLabel.setText("DM: " + peerId);

        // DM 히스토리 보여주기
        java.util.List<String> list = dmHistory.getOrDefault(peerId, java.util.List.of());
        setMessages(list);
    }

    public void onDmSent(String receiverId, String message, long messageId) {
        String peer = receiverId;
        String line = "[me -> " + peer + "] " + message + " (id=" + messageId + ")";
        appendDm(peer, line);
    }

    public void onDmReceived(String senderId, String message, long messageId) {
        String peer = senderId;
        String line = "[" + peer + " -> me] " + message + " (id=" + messageId + ")";
        appendDm(peer, line);
    }

    private void appendDm(String peerId, String line) {
        dmHistory.computeIfAbsent(peerId, k -> new java.util.ArrayList<>()).add(line);
        ensureDmListed(peerId);

        // 지금 보고 있는 DM이면 즉시 중앙에 반영
        if (viewMode == ViewMode.DM && peerId.equals(currentDmPeer)) {
            appendMessage(line);
        }
    }

    private void ensureDmListed(String peerId) {
        // dmModel에 없으면 추가
        for (int i = 0; i < dmModel.size(); i++) {
            if (parseUserId(dmModel.get(i)).equals(peerId)) return;
        }
        dmModel.addElement(peerId);
    }



    public void setAllUsers(java.util.List<String> users) {
        allUserModel.clear();
        for (String u : users) allUserModel.addElement(u);
    }

    public void setRoomsFromDisplayStrings(java.util.List<String> rooms) {
        System.out.println("rooms from server = " + rooms);
        roomModel.clear();
        roomNameById.clear();

        for (String r : rooms) {
            System.out.println("room display = [" + r + "] name=[" + extractRoomName(r) + "]");
            roomModel.addElement(r);
            Long id = extractRoomId(r);
            String name = extractRoomName(r);
            if (id != null && name != null) roomNameById.put(id, name);
        }

        roomList.clearSelection();
    }


    private static Long extractRoomId(String s) {
        if (s == null) return null;
        var m = java.util.regex.Pattern.compile("(\\d+)").matcher(s);
        if (!m.find()) return null;
        return Long.parseLong(m.group(1));
    }

    // "1 test1 (2)" -> "test1"
    private static String extractRoomName(String s) {
        if (s == null) return null;

        // 앞의 id 제거
        s = s.trim().replaceFirst("^\\d+\\s*", "");

        // 뒤의 "(2)" 같은 userCount 제거
        s = s.replaceFirst("\\s*\\(\\d+\\)\\s*$", "");

        s = s.trim();
        return s.isBlank() ? null : s;
    }
}