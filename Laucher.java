public class Launcher {
    public static void main(String[] args) throws Exception {
        new Thread(() -> server.ServerMain.main(new String[]{})).start();
        Thread.sleep(2000); // espera servidor
        client.ViewerMain.main(new String[]{});
    }
}
