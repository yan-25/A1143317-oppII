import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import javax.swing.*;

public class Ch18_11 extends JFrame {
    private final Socket socket = new Socket();
    private final JLabel status = new JLabel("連線中…", SwingConstants.CENTER);
    private final JButton roll = new JButton("擲骰子");
    private final DicePanel[] dice = new DicePanel[4];
    private PrintWriter out;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Ch18_11(GameConfig.getInstance().port));
    }

    Ch18_11(int port) {
        super("網路骰子對戰");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel board = new JPanel(new GridLayout(2, 3));
        for (int i = 0; i < dice.length; i++) {
            if (i % 2 == 0) {
                board.add(new JLabel(i == 0 ? "玩家" : "莊家", SwingConstants.CENTER));
            }
            dice[i] = new DicePanel();
            board.add(dice[i]);
        }
        add(status, BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);
        add(roll, BorderLayout.SOUTH);
        roll.setEnabled(false);
        roll.addActionListener(e -> {
            roll.setEnabled(false);
            out.println("ROLL");
        });
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (out != null) out.println("BYE");
                try { socket.close(); } catch (IOException ignored) {}
            }
        });
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        // 等待伺服器回覆時，讓 Swing 仍能處理視窗事件。
        new Thread(() -> connect(port)).start();
    }

    private void connect(int port) {
        try (Socket client = socket) {
            client.connect(new InetSocketAddress("127.0.0.1", port), 5000);
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    client.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                    client.getOutputStream(), StandardCharsets.UTF_8), true);
            SwingUtilities.invokeLater(() -> {
                out = writer;
                status.setText("已連線，請擲骰子");
                roll.setEnabled(true);
            });
            String line;
            while ((line = in.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length != 5) throw new IOException("回覆格式錯誤");
                int[] values = new int[4];
                for (int i = 0; i < 4; i++) values[i] = Integer.parseInt(data[i]);
                SwingUtilities.invokeLater(() -> showResult(values, data[4]));
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println(e.getMessage());
        } finally {
            SwingUtilities.invokeLater(() -> {
                roll.setEnabled(false);
                status.setText("未連線，請先啟動伺服器再重開客戶端");
            });
        }
    }

    private void showResult(int[] values, String result) {
        for (int i = 0; i < dice.length; i++) {
            dice[i].value = values[i];
            dice[i].repaint();
        }
        String message = result.equals("WIN") ? "玩家勝" : result.equals("LOSE") ? "莊家勝" : "平手";
        status.setText("玩家 " + (values[0] + values[1]) + " 比 " +
                (values[2] + values[3]) + " 莊家　" + message);
        roll.setEnabled(true);
    }

    static class DicePanel extends JPanel {
        int value;

        DicePanel() {
            setPreferredSize(new Dimension(110, 100));
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int x = (getWidth() - 80) / 2, y = (getHeight() - 80) / 2;
            g.setColor(Color.WHITE);
            g.fillRoundRect(x, y, 80, 80, 16, 16);
            g.setColor(value == 1 || value == 4 ? Color.RED : Color.BLACK);
            // 九宮格位置由左上到右下編號 0 到 8。
            String[] dots = {"", "4", "08", "048", "0268", "02468", "023568"};
            for (char c : dots[value].toCharArray()) {
                int pos = c - '0';
                g.fillOval(x + 12 + pos % 3 * 22, y + 12 + pos / 3 * 22, 12, 12);
            }
        }
    }
}
