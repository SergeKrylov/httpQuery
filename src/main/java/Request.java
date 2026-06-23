import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Request {
    private final String method;
    private final String path;
    private final List<NameValuePair> queryParams;
    private final List<String> headers;

    public Request(String method, String fullPath, List<String> headers) {
        this.method = method;
        this.headers = headers;

        if (fullPath.contains("?")) {
            String[] parts = fullPath.split("\\?", 2);
            this.path = parts[0];
            this.queryParams = URLEncodedUtils.parse(parts[1], StandardCharsets.UTF_8);
        } else {
            this.path = fullPath;
            this.queryParams = new ArrayList<>();
        }
    }

    public List<NameValuePair> getQueryParams() {
        return queryParams;
    }

    public List<String> getQueryParam(String name) {
        return queryParams.stream()
                .filter(param -> param.getName().equalsIgnoreCase(name))
                .map(NameValuePair::getValue)
                .collect(Collectors.toList());
    }
    public String getMethod() { return method; }
    public String getPath() { return path; }
    public List<String> getHeaders() { return headers; }
}