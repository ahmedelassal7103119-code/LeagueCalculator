// LeagueCalculatorGUI.java
// هذه الفئة تنشئ الواجهة الرسومية وتدير منطق حسابات الدوري.

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;

public class LeagueCalculatorGUI extends JFrame {

    private Map<String, Team> teams;
    private MatchHistory matchHistory; // إضافة كائن سجل المباريات
    private JTable standingsTable;
    private DefaultTableModel tableModel;

    private JTextField team1NameField, team2NameField;
    private JTextField team1ScoreField, team2ScoreField;

    public LeagueCalculatorGUI() {
        // تهيئة الواجهة الرسومية الرئيسية
        super("تطبيق حساب نقاط الدوري");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null); // وضع النافذة في منتصف الشاشة
        setLayout(new BorderLayout()); // استخدام BorderLayout للتحكم في التخطيط

        teams = new HashMap<>();
        matchHistory = new MatchHistory(); // تهيئة كائن سجل المباريات

        // لوحة المحتوى الرئيسية
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout(15, 15));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        contentPanel.setBackground(new Color(240, 242, 245));

        // لوحة العنوان الرئيسية
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(41, 128, 185)); // لون أزرق جذاب
        JLabel titleLabel = new JLabel("تطبيق حساب نقاط الدوري");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        // لوحة التحكم العلوية (لإدخال النتائج والأزرار)
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // إضافة حقول إدخال لبيانات المباراة مع جعلها مرنة
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0; // جعل هذا العنصر غير مرن
        inputPanel.add(new JLabel("الفريق الأول:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0; // جعل هذا العنصر مرنًا
        team1NameField = new JTextField();
        inputPanel.add(team1NameField, gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0.0;
        inputPanel.add(new JLabel("النتيجة:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.5; // جعل حقل النتيجة أصغر نسبيًا
        team1ScoreField = new JTextField();
        inputPanel.add(team1ScoreField, gbc);
        
        gbc.gridx = 4;
        gbc.weightx = 0.0;
        inputPanel.add(new JLabel("-"), gbc);
        
        gbc.gridx = 5;
        gbc.weightx = 0.5;
        team2ScoreField = new JTextField();
        inputPanel.add(team2ScoreField, gbc);
        
        gbc.gridx = 6;
        gbc.weightx = 0.0;
        inputPanel.add(new JLabel("الفريق الثاني:"), gbc);
        gbc.gridx = 7;
        gbc.weightx = 1.0;
        team2NameField = new JTextField();
        inputPanel.add(team2NameField, gbc);
        
        // لوحة الأزرار
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        // زر لإضافة نتيجة المباراة
        JButton addResultButton = new JButton("أضف النتيجة");
        Color addResultDefaultColor = new Color(46, 204, 113);
        Color addResultHoverColor = new Color(39, 174, 96);
        addResultButton.setBackground(addResultDefaultColor); 
        addResultButton.setForeground(Color.WHITE);
        addResultButton.setFont(new Font("Arial", Font.BOLD, 14));
        addResultButton.setFocusPainted(false);
        addResultButton.setBorder(new RoundButtonBorder());
        addResultButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addMatchResult();
            }
        });
        addResultButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                addResultButton.setBackground(addResultHoverColor);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                addResultButton.setBackground(addResultDefaultColor);
            }
        });
        buttonPanel.add(addResultButton);

        // زر لإعادة تعيين الجدول
        JButton resetButton = new JButton("إعادة تعيين");
        Color resetDefaultColor = new Color(231, 76, 60);
        Color resetHoverColor = new Color(192, 57, 43);
        resetButton.setBackground(resetDefaultColor); 
        resetButton.setForeground(Color.WHITE);
        resetButton.setFont(new Font("Arial", Font.BOLD, 14));
        resetButton.setFocusPainted(false);
        resetButton.setBorder(new RoundButtonBorder());
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // إضافة رسالة تأكيد هنا
                int confirm = JOptionPane.showConfirmDialog(
                    null,
                    "هل أنت متأكد من أنك تريد مسح جميع نتائج المباريات؟",
                    "تأكيد إعادة التعيين",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );

                // إذا اختار المستخدم "نعم"، قم بإعادة تعيين الدوري
                if (confirm == JOptionPane.YES_OPTION) {
                    resetLeague();
                }
            }
        });
        resetButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                resetButton.setBackground(resetHoverColor);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                resetButton.setBackground(resetDefaultColor);
            }
        });
        buttonPanel.add(resetButton);

        // زر عرض سجل المباريات
        JButton viewHistoryButton = new JButton("سجل المباريات");
        Color viewHistoryDefaultColor = new Color(52, 152, 219);
        Color viewHistoryHoverColor = new Color(41, 128, 185);
        viewHistoryButton.setBackground(viewHistoryDefaultColor);
        viewHistoryButton.setForeground(Color.WHITE);
        viewHistoryButton.setFont(new Font("Arial", Font.BOLD, 14));
        viewHistoryButton.setFocusPainted(false);
        viewHistoryButton.setBorder(new RoundButtonBorder());
        viewHistoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // فتح نافذة جديدة لعرض سجل المباريات
                MatchHistoryDialog historyDialog = new MatchHistoryDialog(LeagueCalculatorGUI.this, matchHistory);
                historyDialog.setVisible(true);
            }
        });
        viewHistoryButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                viewHistoryButton.setBackground(viewHistoryHoverColor);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                viewHistoryButton.setBackground(viewHistoryDefaultColor);
            }
        });
        buttonPanel.add(viewHistoryButton);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 8;
        gbc.weightx = 0.0; // لا يتم تغيير حجم الأزرار
        gbc.insets = new Insets(20, 0, 0, 0);
        inputPanel.add(buttonPanel, gbc);

        // إعداد جدول عرض الترتيب
        String[] columnNames = {"الترتيب", "الفريق", "النقاط", "فوز", "تعادل", "خسارة", "أهداف له", "أهداف عليه", "فارق الأهداف"};
        tableModel = new DefaultTableModel(columnNames, 0);
        standingsTable = new JTable(tableModel);
        standingsTable.setEnabled(false); // جعل الجدول للقراءة فقط
        standingsTable.setRowHeight(30);
        standingsTable.setFont(new Font("Arial", Font.PLAIN, 14));

        // تحسين تصميم رأس الجدول
        JTableHeader header = standingsTable.getTableHeader();
        header.setBackground(new Color(52, 73, 94)); // لون أزرق غامق
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 14));
        header.setReorderingAllowed(false);
        
        // إضافة حواف دائرية للجدول
        standingsTable.setBorder(new RoundTableBorder());

        // إضافة الجدول إلى لوحة التمرير (Scroll Pane)
        JScrollPane scrollPane = new JScrollPane(standingsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        
        // تجميع اللوحات
        contentPanel.add(inputPanel, BorderLayout.CENTER);
        contentPanel.add(scrollPane, BorderLayout.SOUTH);
        
        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);

        updateTable(); // تحديث الجدول عند بداية التشغيل
    }

    // هذه الفئة الداخلية تُستخدم لإنشاء حواف دائرية للأزرار
    class RoundButtonBorder implements Border {
        public Insets getBorderInsets(Component c) {
            return new Insets(10, 20, 10, 20);
        }
        public boolean isBorderOpaque() {
            return false;
        }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            // رسم حواف مستديرة
            g.setColor(c.getBackground());
            g.drawRoundRect(x, y, width - 1, height - 1, 8, 8); // تم تغيير قيمة التقوس هنا
        }
    }

    // هذه الفئة الداخلية تُستخدم لإنشاء حواف دائرية للجدول
    class RoundTableBorder implements Border {
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }
        public boolean isBorderOpaque() {
            return true;
        }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(c.getBackground());
            g2.drawRoundRect(x, y, width - 1, height - 1, 15, 15);
        }
    }


    // هذه الدالة تقوم بإضافة نتيجة مباراة جديدة
    private void addMatchResult() {
        String team1Name = team1NameField.getText().trim();
        String team2Name = team2NameField.getText().trim();
        String score1Str = team1ScoreField.getText().trim();
        String score2Str = team2ScoreField.getText().trim();

        // التحقق من صحة المدخلات
        if (team1Name.isEmpty() || team2Name.isEmpty() || score1Str.isEmpty() || score2Str.isEmpty()) {
            JOptionPane.showMessageDialog(this, "يرجى ملء جميع الحقول.", "خطأ في الإدخال", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int score1 = Integer.parseInt(score1Str);
            int score2 = Integer.parseInt(score2Str);

            // استخدام الفئة الجديدة Match لتخزين بيانات المباراة
            Match match = new Match(team1Name, team2Name, score1, score2);
            matchHistory.addMatch(match); // إضافة المباراة إلى السجل

            // الحصول على كائنات الفرق، أو إنشاؤها إذا لم تكن موجودة
            Team team1 = teams.getOrDefault(match.getTeam1Name(), new Team(match.getTeam1Name()));
            Team team2 = teams.getOrDefault(match.getTeam2Name(), new Team(match.getTeam2Name()));

            // تحديث إحصائيات الفرق بناءً على النتيجة
            if (match.getTeam1Score() > match.getTeam2Score()) {
                team1.addWin(match.getTeam1Score(), match.getTeam2Score());
                team2.addLoss(match.getTeam2Score(), match.getTeam1Score());
            } else if (match.getTeam1Score() < match.getTeam2Score()) {
                team1.addLoss(match.getTeam1Score(), match.getTeam2Score());
                team2.addWin(match.getTeam2Score(), match.getTeam1Score());
            } else {
                team1.addDraw(match.getTeam1Score(), match.getTeam2Score());
                team2.addDraw(match.getTeam2Score(), match.getTeam1Score());
            }

            // إضافة الفرق إلى الخريطة (Map)
            teams.put(team1Name, team1);
            teams.put(team2Name, team2);

            // تحديث الجدول
            updateTable();

            // مسح حقول الإدخال
            team1NameField.setText("");
            team2NameField.setText("");
            team1ScoreField.setText("");
            team2ScoreField.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "يرجى إدخال أرقام صحيحة للنتائج.", "خطأ في الإدخال", JOptionPane.ERROR_MESSAGE);
        }
    }

    // هذه الدالة تقوم بتحديث الجدول بناءً على إحصائيات الفرق
    private void updateTable() {
        // فرز الفرق بناءً على النقاط، ثم فارق الأهداف
        List<Team> sortedTeams = new ArrayList<>(teams.values());
        sortedTeams.sort(new Comparator<Team>() {
            @Override
            public int compare(Team t1, Team t2) {
                if (t2.getPoints() != t1.getPoints()) {
                    return Integer.compare(t2.getPoints(), t1.getPoints());
                }
                return Integer.compare(t2.getGoalDifference(), t1.getGoalDifference());
            }
        });

        // مسح الجدول الحالي
        tableModel.setRowCount(0);

        // ملء الجدول بالبيانات المحدثة
        for (int i = 0; i < sortedTeams.size(); i++) {
            Team team = sortedTeams.get(i);
            Object[] row = {
                    i + 1, // الترتيب
                    team.getName(),
                    team.getPoints(),
                    team.getWins(),
                    team.getDraws(),
                    team.getLosses(),
                    team.getGoalsFor(),
                    team.getGoalsAgainst(),
                    team.getGoalDifference()
            };
            tableModel.addRow(row);
        }
    }

    // هذه الدالة تقوم بإعادة تعيين كل شيء
    private void resetLeague() {
        teams.clear();
        matchHistory = new MatchHistory(); // إعادة تهيئة سجل المباريات
        tableModel.setRowCount(0);
        team1NameField.setText("");
        team2NameField.setText("");
        team1ScoreField.setText("");
        team2ScoreField.setText("");
        JOptionPane.showMessageDialog(this, "تمت إعادة تعيين الدوري بنجاح.", "إعادة تعيين", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        // تشغيل الواجهة الرسومية في "Event Dispatch Thread"
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LeagueCalculatorGUI().setVisible(true);
            }
        });
    }
}