import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;

public class Ch18_10 {
    public static void main(String[] args) throws IOException {
        int port = GameConfig.getInstance().port;
        int faces = GameConfig.getInstance().faces;
        try (ServerSocket server = new ServerSocket(port, 50, InetAddress.getByName("127.0.0.1"))) {
            System.out.println("骰子伺服器已啟動，連接埠 " + server.getLocalPort());
            while (true) {
                Socket player = server.accept();
                new Thread(() -> serve(player, faces)).start();
            }
        }
    }

    static void serve(Socket player, int faces) {
        try (Socket socket = player;
             BufferedReader in = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(
                     socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            String command;
            while ((command = in.readLine()) != null) {
                if ("BYE".equals(command)) break;
                if (!"ROLL".equals(command)) {
                    out.println("ERROR");
                    continue;
                }
                int p1 = rnd.nextInt(faces) + 1;
                int p2 = rnd.nextInt(faces) + 1;
                int d1 = rnd.nextInt(faces) + 1;
                int d2 = rnd.nextInt(faces) + 1;
                int p = p1 + p2, d = d1 + d2;
                String result = p > d ? "WIN" : p < d ? "LOSE" : "TIE";
                out.println(p1 + "," + p2 + "," + d1 + "," + d2 + "," + result);
            }
        } catch (IOException e) {
            System.err.println("玩家連線中斷：" + e.getMessage());
        }
    }
}
