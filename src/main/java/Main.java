import java.io.BufferedOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public class Main {

    private static final int PORT = 9999;
    private static final int THREAD_POOL_SIZE = 64;

    public static void main(String[] args) throws Exception {

        final var server = new Server(PORT, THREAD_POOL_SIZE);

        final List<String> validPaths = List.of(
                "/index.html", "/spring.svg", "/spring.png", "/resources.html",
                "/styles.css", "/app.js", "/links.html", "/forms.html",
                "/classic.html", "/events.html", "/events.js"
        );

        for (String path : validPaths) {
            server.addHandler("GET", path, (request, out) -> {
                try {
                    final Path filePath = Path.of(".", "public", request.getPath());
                    final String mimeType = Files.probeContentType(filePath);

                    if (request.getPath().equals("/classic.html")) {
                        handleClassicFile(out, filePath, mimeType);
                        return;
                    }

                    final long length = Files.size(filePath);
                    sendOkResponse(out, mimeType, length);
                    Files.copy(filePath, out);
                    out.flush();

                } catch (IOException e) {
                    System.err.println("Ошибка при передаче статики: " + e.getMessage());
                }
            });
        }
        server.start();
    }

    private static void sendOkResponse(BufferedOutputStream out, String mimeType, long length) throws IOException {
        out.write((
                "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: " + mimeType + "\r\n" +
                        "Content-Length: " + length + "\r\n" +
                        "Connection: close\r\n" +
                        "\r\n"
        ).getBytes());
    }

    private static void handleClassicFile(BufferedOutputStream out, Path filePath, String mimeType) throws IOException {
        final String template = Files.readString(filePath);
        final byte[] content = template.replace(
                "{time}",
                LocalDateTime.now().toString()
        ).getBytes();

        sendOkResponse(out, mimeType, content.length);
        out.write(content);
        out.flush();
    }
}
