// 第 75、77 頁：第一次呼叫 getInstance() 時才建立唯一的設定物件。
final class GameConfig {
    final int port;
    final int faces;

    private GameConfig() {
        port = 3000;
        faces = 6;
    }

    private static class Holder {
        static final GameConfig INSTANCE = new GameConfig();
    }

    static GameConfig getInstance() {
        return Holder.INSTANCE;
    }
}
