package com.nhnacademy.gui;

import com.nhnacademy.command.*;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.EventBus;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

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

        // ---------- Left: Rooms ----------
        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton btnRoomRefresh = new JButton("방 새로고침");
        JButton btnRoomCreate = new JButton("방 만들기");

        JPanel leftTop = new JPanel(new GridLayout(2, 1, 6, 6));
        leftTop.add(btnRoomRefresh);
        leftTop.add(btnRoomCreate);

        left.add(leftTop, BorderLayout.NORTH);
        left.add(new JScrollPane(roomList), BorderLayout.CENTER);

        // ---------- Center: Chat ----------
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel centerTop = new JPanel(new BorderLayout());
        titleLabel.setFont(titleLabel.getFont().deriveFont(16f));
        centerTop.add(titleLabel, BorderLayout.WEST);
        center.add(centerTop, BorderLayout.NORTH);

        messageList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        center.add(new JScrollPane(messageList), BorderLayout.CENTER);

        JButton btnSend = new JButton("전송");
        JPanel inputBar = new JPanel(new BorderLayout(8, 8));
        inputBar.add(inputField, BorderLayout.CENTER);
        inputBar.add(btnSend, BorderLayout.EAST);
        center.add(inputBar, BorderLayout.SOUTH);

        JButton btnLeave = new JButton("나가기");
        centerTop.add(btnLeave, BorderLayout.EAST);

        btnLeave.addActionListener(e -> {
            if (currentRoomId == null) return;
            runCommand("/roomexit", new String[]{ String.valueOf(currentRoomId) });
            currentRoomId = null;
            titleLabel.setText("채팅");
            setUsers(List.of());
            setMessages(List.of());
        });

        // ---------- Right: Users ----------
        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel usersLabel = new JLabel("참여자");
        usersLabel.setFont(usersLabel.getFont().deriveFont(14f));
        right.add(usersLabel, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Room", new JScrollPane(roomUserList));
        tabs.addTab("All", new JScrollPane(allUserList));

        right.add(tabs, BorderLayout.CENTER);
        JButton btnAllUserRefresh = new JButton("전체유저 새로고침");
        right.add(btnAllUserRefresh, BorderLayout.SOUTH);

        btnAllUserRefresh.addActionListener(e -> runCommand("/userlist", new String[]{}));

        // ---------- Split ----------
        JSplitPane centerRight = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, center, right);
        centerRight.setResizeWeight(0.75);

        JSplitPane all = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, centerRight);
        all.setResizeWeight(0.22);

        setContentPane(all);

        // ---------- EventBus Listener (화면 갱신) ----------
        eventBus.add(new SwingEventListener(this));

        // ---------- UI Actions ----------
        btnRoomRefresh.addActionListener(e -> runCommand("/roomlist", new String[]{}));

        btnRoomCreate.addActionListener(e -> {
            String roomName = JOptionPane.showInputDialog(this, "방 이름 입력");
            if (roomName == null || roomName.isBlank()) return;
            runCommand("/roomcreate", new String[]{roomName.trim()});
            // 생성 후 목록 새로고침은 이벤트/응답 받으면 자동으로 해도 되고, 여기서 바로 호출해도 됨
            runCommand("/roomlist", new String[]{});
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

            // room 표시 문자열 형태를 "roomId - roomName (userCount)" 같은 형태로 맞추고, 여기서 roomId만 파싱
            Long roomId = parseRoomId(selected);
            if (roomId == null) return;

            currentRoomId = roomId;
            titleLabel.setText("채팅방 #" + roomId);

            // 입장 + 히스토리 로드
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
        try {
            JTextField idField = new JTextField();
            JPasswordField pwField = new JPasswordField();
            Object[] inputs = {"아이디", idField, "비밀번호", pwField};

            int ok = JOptionPane.showConfirmDialog(this, inputs, "로그인", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;

            String id = idField.getText().trim();
            String pw = new String(pwField.getPassword()).trim();
            if (id.isBlank() || pw.isBlank()) return;

            runCommand("/login", new String[]{id, pw});
        } finally {
            loginDialogOpen = false;
        }
    }


    private void sendMessage() {
        if (currentRoomId == null) {
            JOptionPane.showMessageDialog(this, "방을 먼저 선택하세요.");
            return;
        }
        String text = inputField.getText().trim();
        if (text.isBlank()) return;

        inputField.setText("");

        // /send <roomId> <message...> 형태라 args 배열을 [roomId, ...words]
        String[] args = buildSendArgs(currentRoomId, text);
        runCommand("/send", args);

        // 내 메시지는 optimistic append(선택)
        appendMessage("[me] " + text);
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
        messageModel.addElement(msg);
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
            String id = u.trim();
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
