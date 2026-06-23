public class Main {

    private static final int PORT = 9999;
    private static final int THREAD_POOL_SIZE = 64;

    public static void main(String[] args) throws Exception {

        final var server = new Server(PORT, THREAD_POOL_SIZE);

        server.start();

    }
}
