package sandbox.streaming;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.util.HashMap;
import java.util.Map;

@RestController
public class JavaStreamController {
    @GetMapping(value = "/java-stream/add-trailer", produces = "application/txt")
    public StreamingResponseBody streamAndAddTrailer(@RequestParam boolean fail, HttpServletResponse response) {
        response.setHeader(HttpHeaders.TRAILER, "Fail-Reason");

        final Map<String, String> trailers = new HashMap<>();

        response.setTrailerFields(() -> trailers);

        return outputStream -> {
            for (int i = 0; i < 3; i++) {
                outputStream.write(("Line " + i + ".\n").getBytes());
                outputStream.flush();

                if (i == 1 && fail) {
                    trailers.put("Fail-Reason", "Fail at " + i);
                    throw new DoNothingException("Should not be present in resp");
                }
            }
        };
    }
}
