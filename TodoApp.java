import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * Simple To-Do list using Java Swing.
 * Features: Add, Delete selected, Toggle Done, Clear All, Save/Load tasks to a text file.
 */
public class TodoApp extends JFrame {

    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> taskList = new JList<>(listModel);
    private final JTextField taskField = new JTextField();
    private final JButton addButton = new JButton("Add");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton toggleDoneButton = new JButton("Toggle Done");
    private final JButton clearButton = new JButton("Clear All");

    // Save file in user's home directory (simple persistence)
    private final File saveFile = new File(System.getProperty("user.home"), "todo_tasks.txt");

    public TodoApp() {
        super("To-Do App (Java Swing)");
        initUI();
        loadTasks();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveTasks();
                dispose();
                System.exit(0);
            }
        });
        setSize(450, 400);
        setLocationRelativeTo(null);
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        // Top panel: input field + add button
        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        taskField.setColumns(20);
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        topPanel.add(taskField, BorderLayout.CENTER);
        topPanel.add(addButton, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Center: scrollable list of tasks
        taskList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Tasks"));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom: action buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        bottomPanel.add(deleteButton);
        bottomPanel.add(toggleDoneButton);
        bottomPanel.add(clearButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Action wiring
        addButton.addActionListener(e -> addTask());
        deleteButton.addActionListener(e -> deleteSelected());
        toggleDoneButton.addActionListener(e -> toggleDone());
        clearButton.addActionListener(e -> clearAll());

        // Enter in text field should add task
        taskField.addActionListener(e -> addTask());

        // Keyboard shortcut: Delete key removes selected
        taskList.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    deleteSelected();
                }
            }
        });
    }

    private void addTask() {
        String text = taskField.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a task.", "Empty Task", JOptionPane.WARNING_MESSAGE);
            return;
        }
        listModel.addElement(text);
        taskField.setText("");
        taskField.requestFocusInWindow();
    }

    private void deleteSelected() {
        int[] selected = taskList.getSelectedIndices();
        if (selected.length == 0) {
            JOptionPane.showMessageDialog(this, "Select one or more tasks to delete.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected task(s)?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        // Remove from highest index to lowest to avoid shifting problems
        for (int i = selected.length - 1; i >= 0; i--) {
            listModel.remove(selected[i]);
        }
    }

    private void toggleDone() {
        int[] selected = taskList.getSelectedIndices();
        if (selected.length == 0) {
            JOptionPane.showMessageDialog(this, "Select a task to toggle Done/Undone.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        for (int idx : selected) {
            String s = listModel.get(idx);
            if (s.startsWith("[Done] ")) {
                s = s.substring(7);
            } else {
                s = "[Done] " + s;
            }
            listModel.set(idx, s);
        }
    }

    private void clearAll() {
        if (listModel.isEmpty()) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Clear all tasks? This cannot be undone.", "Clear All", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            listModel.clear();
        }
    }

    private void saveTasks() {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(saveFile), StandardCharsets.UTF_8))) {
            for (int i = 0; i < listModel.size(); i++) {
                writer.write(listModel.get(i));
                writer.newLine();
            }
        } catch (IOException ex) {
            // Show but continue closing
            JOptionPane.showMessageDialog(this, "Failed to save tasks: " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTasks() {
        if (!saveFile.exists()) return;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(saveFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                listModel.addElement(line);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load tasks: " + ex.getMessage(), "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Always start Swing apps on the EDT
        SwingUtilities.invokeLater(() -> {
            TodoApp app = new TodoApp();
            app.setVisible(true);
        });
    }
}
