import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*; // Needed for file loading
import java.nio.file.Files;
import java.util.List;

public class ParserGUI extends JFrame {
    private JTextArea inputArea = new JTextArea();
    private JTextArea logArea = new JTextArea();
    private JTable tokenTable;
    private DefaultTableModel tableModel;
    private JTree astTree;

    public ParserGUI() {
        setTitle("SHS Parser Engine - Professional Week 15 Edition");
        setSize(1200, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // --- 1. ADDING THE MENU BAR ---
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem loadItem = new JMenuItem("Load Code File");

        loadItem.addActionListener(e -> loadFile());
        fileMenu.add(loadItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        // --- THEME COLORS ---
        Color bg = new Color(30, 30, 30);
        Color fg = new Color(240, 240, 240);
        Color accent = new Color(255, 121, 198); // Pink

        // --- LAYOUT SETUP (Rest of your previous code) ---
        inputArea.setBackground(new Color(40, 44, 52));
        inputArea.setForeground(new Color(139, 233, 253));
        inputArea.setFont(new Font("Consolas", Font.PLAIN, 16));
        inputArea.setCaretColor(Color.WHITE);

        tableModel = new DefaultTableModel(new String[] { "Line", "Type", "Value" }, 0);
        tokenTable = new JTable(tableModel);

        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode("AST: Root");
        astTree = new JTree(rootNode);

        JSplitPane horizontalSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(inputArea), new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                        new JScrollPane(tokenTable), new JScrollPane(astTree)));
        horizontalSplit.setDividerLocation(600);

        logArea.setBackground(bg);
        logArea.setForeground(accent);
        logArea.setPreferredSize(new Dimension(1200, 100));

        JButton btnRun = new JButton("PARSE & GENERATE AST");
        btnRun.setBackground(new Color(80, 250, 123));

        btnRun.addActionListener(e -> runPipeline());

        add(btnRun, BorderLayout.NORTH);
        add(horizontalSplit, BorderLayout.CENTER);
        add(new JScrollPane(logArea), BorderLayout.SOUTH);
    }

    // --- 2. THE LOAD FILE LOGIC ---
    private void loadFile() {
        JFileChooser fileChooser = new JFileChooser();
        int option = fileChooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                String content = new String(Files.readAllBytes(file.toPath()));
                inputArea.setText(content);
                logArea.setText("File loaded: " + file.getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error loading file: " + ex.getMessage());
            }
        }
    }

    private void runPipeline() {
        tableModel.setRowCount(0);
        String code = inputArea.getText();

        Lexer lexer = new Lexer(code);
        List<Token> tokens = lexer.tokenize();
        for (Token t : tokens) {
            tableModel.addRow(new Object[] { t.line, t.type, t.value });
        }

        Parser parser = new Parser(tokens);
        String result = parser.parse();
        logArea.setText(result);
        updateAST(result.contains("Successful"));
    }

    private void updateAST(boolean success) {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Program");
        if (success) {
            DefaultMutableTreeNode classNode = new DefaultMutableTreeNode("Class: " + extractClassName());
            classNode.add(new DefaultMutableTreeNode("Data Declarations"));
            classNode.add(new DefaultMutableTreeNode("Constructor"));
            classNode.add(new DefaultMutableTreeNode("Methods"));
            root.add(classNode);
        } else {
            root.add(new DefaultMutableTreeNode("Error: Check Syntax"));
        }
        astTree.setModel(new javax.swing.tree.DefaultTreeModel(root));
    }

    private String extractClassName() {
        // Simple logic to find class name for the AST view
        String text = inputArea.getText();
        if (text.contains("publicclass")) {
            String[] parts = text.split("\\s+");
            for (int i = 0; i < parts.length; i++) {
                if (parts[i].equals("publicclass") && i + 1 < parts.length) {
                    return parts[i + 1];
                }
            }
        }
        return "UnknownClass";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ParserGUI().setVisible(true));
    }
}