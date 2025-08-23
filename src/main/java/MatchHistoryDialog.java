import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.table.JTableHeader;

public class MatchHistoryDialog extends JDialog {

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
            g.drawRoundRect(x, y, width - 1, height - 1, 8, 8);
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


    public MatchHistoryDialog(JFrame parent, MatchHistory matchHistory) {
        // تهيئة النافذة المنبثقة
        super(parent, "سجل المباريات", true);
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(240, 242, 245));

        // لوحة العنوان
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(41, 128, 185));
        JLabel titleLabel = new JLabel("سجل المباريات");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // إعداد نموذج الجدول
        String[] columnNames = {"الفريق الأول", "النتيجة", "الفريق الثاني"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        // ملء الجدول ببيانات المباريات
        List<Match> matches = matchHistory.getMatches();
        if (matches.isEmpty()) {
            add(new JLabel("لا توجد مباريات مسجلة بعد.", SwingConstants.CENTER), BorderLayout.CENTER);
        } else {
            for (Match match : matches) {
                Object[] row = {
                        match.getTeam1Name(),
                        match.getTeam1Score() + " - " + match.getTeam2Score(),
                        match.getTeam2Name()
                };
                tableModel.addRow(row);
            }

            JTable historyTable = new JTable(tableModel);
            historyTable.setEnabled(false);
            historyTable.setRowHeight(30);
            historyTable.setFont(new Font("Arial", Font.PLAIN, 14));
            
            // تحسين تصميم رأس الجدول
            JTableHeader header = historyTable.getTableHeader();
            header.setBackground(new Color(52, 73, 94));
            header.setForeground(Color.WHITE);
            header.setFont(new Font("Arial", Font.BOLD, 14));
            header.setReorderingAllowed(false);

            JScrollPane scrollPane = new JScrollPane(historyTable);
            scrollPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));
            
            add(scrollPane, BorderLayout.CENTER);
        }

        // لوحة الأزرار
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(240, 242, 245));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        JButton closeButton = new JButton("إغلاق");
        closeButton.setBackground(new Color(52, 152, 219));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFont(new Font("Arial", Font.BOLD, 14));
        closeButton.setBorder(new RoundButtonBorder());
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}