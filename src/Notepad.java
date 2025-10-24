import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.undo.UndoManager;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.*;
import java.nio.charset.Charset;

public class Notepad extends JFrame {

    private JTextArea textArea;
    private JLabel statusLabel;
    private JFileChooser fileChooser;
    private File currentFile = null;
    private UndoManager undoManager;
    private Timer autoSaveTimer;
    private boolean darkMode = false;

    public Notepad() {
        setTitle("Продвинутый Блокнот");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        initComponents();
        createMenuBar();
        setupUndoRedo();
        setupAutoSave();
        addStatusListener();

        setVisible(true);
    }

    private void initComponents() {
        textArea = new JTextArea();
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        statusLabel = new JLabel("Готово | Символов: 0 | Слов: 0");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        add(statusLabel, BorderLayout.SOUTH);

        fileChooser = new JFileChooser();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Файл
        JMenu fileMenu = new JMenu("Файл");
        JMenuItem newFile = new JMenuItem("Новый");
        JMenuItem openFile = new JMenuItem("Открыть...");
        JMenuItem saveFile = new JMenuItem("Сохранить");
        JMenuItem saveAsFile = new JMenuItem("Сохранить как...");
        JMenuItem exit = new JMenuItem("Выход");

        newFile.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, KeyEvent.CTRL_DOWN_MASK));
        openFile.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK));
        saveFile.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        exit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK));

        newFile.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                newFile();
            }
        });
        openFile.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                openFile();
            }
        });
        saveFile.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveFile();
            }
        });
        saveAsFile.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveAsFile();
            }
        });
        exit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        fileMenu.add(newFile);
        fileMenu.add(openFile);
        fileMenu.add(saveFile);
        fileMenu.add(saveAsFile);
        fileMenu.addSeparator();
        fileMenu.add(exit);

        // Правка
        JMenu editMenu = new JMenu("Правка");
        JMenuItem findReplace = new JMenuItem("Найти и заменить");
        JMenuItem undo = new JMenuItem("Отменить");
        JMenuItem redo = new JMenuItem("Вернуть");

        undo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, KeyEvent.CTRL_DOWN_MASK));
        redo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, KeyEvent.CTRL_DOWN_MASK));

        findReplace.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showFindReplaceDialog();
            }
        });
        undo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                undo();
            }
        });
        redo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                redo();
            }
        });

        editMenu.add(findReplace);
        editMenu.add(undo);
        editMenu.add(redo);

        // Вид
        JMenu viewMenu = new JMenu("Вид");
        JMenuItem toggleTheme = new JMenuItem("Сменить тему");
        toggleTheme.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                toggleTheme();
            }
        });
        viewMenu.add(toggleTheme);

        // Справка
        JMenu helpMenu = new JMenu("Справка");
        JMenuItem about = new JMenuItem("О программе");
        about.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null,
                        "Продвинутый Блокнот v1.0\nАвтор: AI Assistant", "О программе", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        helpMenu.add(about);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void setupUndoRedo() {
        undoManager = new UndoManager();
        textArea.getDocument().addUndoableEditListener(new javax.swing.event.UndoableEditListener() {
            public void undoableEditHappened(javax.swing.event.UndoableEditEvent e) {
                undoManager.addEdit(e.getEdit());
            }
        });
    }

    private void setupAutoSave() {
        autoSaveTimer = new Timer(30000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (currentFile != null) {
                    saveToFile(currentFile);
                    statusLabel.setText("Автосохранение выполнено | " + getStatusText());
                }
            }
        });
        autoSaveTimer.start();
    }

    private void addStatusListener() {
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateStatus(); }
            public void removeUpdate(DocumentEvent e) { updateStatus(); }
            public void changedUpdate(DocumentEvent e) { updateStatus(); }
        });
    }

    private void updateStatus() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                String text = textArea.getText();
                int chars = text.length();
                int words = 0;
                if (!text.trim().isEmpty()) {
                    String[] parts = text.trim().split("\\s+");
                    words = parts.length;
                }
                statusLabel.setText("Готово | Символов: " + chars + " | Слов: " + words);
            }
        });
    }

    private void newFile() {
        if (askToSave()) {
            textArea.setText("");
            currentFile = null;
            setTitle("Продвинутый Блокнот");
        }
    }

    private void openFile() {
        if (askToSave()) {
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                StringBuilder contentBuilder = new StringBuilder();

                BufferedReader reader = null;
                try {
                    reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        contentBuilder.append(line).append("\n");
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Ошибка при открытии файла: " + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                } finally {
                    if (reader != null) {
                        try {
                            reader.close();
                        } catch (IOException ignored) { }
                    }
                }

                textArea.setText(contentBuilder.toString());
                currentFile = file;
                setTitle("Продвинутый Блокнот - " + file.getName());
            }
        }
    }

    private void saveFile() {
        if (currentFile == null) {
            saveAsFile();
        } else {
            saveToFile(currentFile);
        }
    }

    private void saveAsFile() {
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            saveToFile(file);
            currentFile = file;
            setTitle("Продвинутый Блокнот - " + file.getName());
        }
    }

    private void saveToFile(File file) {
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"));
            writer.print(textArea.getText());
            statusLabel.setText("Файл сохранён | " + getStatusText());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Ошибка при сохранении: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    private boolean askToSave() {
        if (textArea.getText().trim().isEmpty()) return true;

        int response = JOptionPane.showConfirmDialog(this,
                "Сохранить изменения перед продолжением?",
                "Подтверждение",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (response == JOptionPane.YES_OPTION) {
            saveFile();
            return true;
        } else if (response == JOptionPane.NO_OPTION) {
            return true;
        } else {
            return false; // отмена
        }
    }

    private void showFindReplaceDialog() {
        final JDialog dialog = new JDialog(this, "Найти и заменить", true);
        dialog.setLayout(new GridLayout(4, 2, 5, 5));
        dialog.setSize(350, 180);
        dialog.setLocationRelativeTo(this);

        final JTextField findField = new JTextField();
        final JTextField replaceField = new JTextField();
        JButton findButton = new JButton("Найти");
        JButton replaceButton = new JButton("Заменить");
        JButton replaceAllButton = new JButton("Заменить всё");
        JButton cancelButton = new JButton("Отмена");

        dialog.add(new JLabel("Найти:"));
        dialog.add(findField);
        dialog.add(new JLabel("Заменить на:"));
        dialog.add(replaceField);
        dialog.add(findButton);
        dialog.add(replaceButton);
        dialog.add(replaceAllButton);
        dialog.add(cancelButton);

        findButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                findText(findField.getText());
            }
        });
        replaceButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                replaceText(findField.getText(), replaceField.getText());
            }
        });
        replaceAllButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                replaceAllText(findField.getText(), replaceField.getText());
            }
        });
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        dialog.setVisible(true);
    }

    private void findText(String text) {
        if (text.isEmpty()) return;
        String content = textArea.getText();
        int pos = textArea.getCaretPosition();
        int found = content.indexOf(text, pos);
        if (found == -1 && pos > 0) {
            found = content.indexOf(text, 0); // искать с начала
        }
        if (found != -1) {
            textArea.setCaretPosition(found);
            textArea.select(found, found + text.length());
        } else {
            JOptionPane.showMessageDialog(this, "Текст не найден.", "Поиск", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void replaceText(String find, String replace) {
        if (textArea.getSelectedText() != null && textArea.getSelectedText().equals(find)) {
            textArea.replaceSelection(replace);
        } else {
            findText(find);
        }
    }

    private void replaceAllText(String find, String replace) {
        if (find.isEmpty()) return;
        String content = textArea.getText();
        content = content.replace(find, replace);
        textArea.setText(content);
    }

    private void undo() {
        if (undoManager.canUndo()) {
            undoManager.undo();
        }
    }

    private void redo() {
        if (undoManager.canRedo()) {
            undoManager.redo();
        }
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        if (darkMode) {
            textArea.setBackground(Color.DARK_GRAY);
            textArea.setForeground(Color.LIGHT_GRAY);
            textArea.setCaretColor(Color.WHITE);
            getContentPane().setBackground(Color.DARK_GRAY);
            statusLabel.setBackground(Color.GRAY);
            statusLabel.setForeground(Color.WHITE);
        } else {
            textArea.setBackground(Color.WHITE);
            textArea.setForeground(Color.BLACK);
            textArea.setCaretColor(Color.BLACK);
            getContentPane().setBackground(Color.WHITE);
            statusLabel.setBackground(UIManager.getColor("Label.background"));
            statusLabel.setForeground(UIManager.getColor("Label.foreground"));
        }
    }

    private String getStatusText() {
        String text = textArea.getText();
        int chars = text.length();
        int words = 0;
        if (!text.trim().isEmpty()) {
            String[] parts = text.trim().split("\\s+");
            words = parts.length;
        }
        return "Символов: " + chars + " | Слов: " + words;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
        } catch (Exception ignored) {
            // игнорируем ошибку
        }

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Notepad();
            }
        });
    }
}
