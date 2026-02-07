package com.nhnacademy.gui;

import com.nhnacademy.command.CommandResult;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class NeedInputDialog {

    public static String[] ask(Component parent, CommandResult.NeedInput ni) {
        String[] keys = ni.requiredKeys();
        if (keys == null || keys.length == 0) {
            JOptionPane.showMessageDialog(parent, ni.prompt());
            return new String[0];
        }

        List<JTextField> fields = new ArrayList<>();
        JPanel panel = new JPanel(new GridLayout(keys.length * 2, 1, 6, 6));

        panel.add(new JLabel(ni.prompt()));
        panel.add(new JLabel(" ")); // spacing

        for (String k : keys) {
            panel.add(new JLabel(k));
            JTextField tf = new JTextField();
            fields.add(tf);
            panel.add(tf);
        }

        int ok = JOptionPane.showConfirmDialog(parent, panel, "추가 입력", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return null;

        List<String> args = new ArrayList<>();
        for (JTextField f : fields) {
            String v = f.getText().trim();
            if (!v.isBlank()) args.add(v);
        }
        return args.toArray(new String[0]);
    }
}
