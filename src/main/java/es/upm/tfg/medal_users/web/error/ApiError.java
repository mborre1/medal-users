package es.upm.tfg.medal_users.web.error;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class ApiError {
    public Instant timestamp = Instant.now();
    public int status;
    public String error;
    public String message;
    public String path;
    public List<Map<String, String>> fieldErrors;

    public static ApiError of(int status, String error, String message, String path) {
        var e = new ApiError();
        e.status = status; e.error = error; e.message = message; e.path = path;
        return e;
    }
}
