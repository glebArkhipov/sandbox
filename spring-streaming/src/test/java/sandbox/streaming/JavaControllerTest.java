package sandbox.streaming;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.junit.jupiter.api.Test;

import java.io.IOException;

public class JavaControllerTest {

    @Test
    public void test() throws IOException {
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
            .url("http://localhost:8080/stream/add-trailer?fail=true")
            .build();

        try (Response resp = client.newCall(request).execute()) {
            System.out.println("code: " + resp.code());
            System.out.println("body: " + (resp.body() != null ? resp.body().string() : ""));

            System.out.println("trailers:");
            resp.trailers().forEach((keyAndVal) ->
                System.out.println("key=" + keyAndVal.getFirst() + ", value=" + keyAndVal.getSecond()));
        }
    }
}
