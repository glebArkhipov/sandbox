package sandbox.streaming

import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.jupiter.api.Test
import org.springframework.web.client.RestTemplate


class SpringStreamingAppTest {

    @Test
    fun `connection abortion leads to IO exception`() {
        val restTemplate = RestTemplate()
        val baseUrl = "http://localhost:8080/stream/abort-connection?fail=true"
        try {
            restTemplate.getForEntity(baseUrl, String::class.java)
        } catch (e: Exception) {
            println(e.cause) // java.io.IOException: Premature EOF
        }
    }

    @Test
    fun `append exception`() {
        val restTemplate = RestTemplate()
        val baseUrl = "http://localhost:8080/stream/append-exception?fail=true"
        val body = restTemplate.getForEntity(baseUrl, String::class.java)
        println(body.statusCode)
        println(body.body!!)
    }

    @Test
    fun `add trailer`() {
        val client = OkHttpClient.Builder().build()

        val request = Request.Builder()
            .url("http://localhost:8080/stream/add-trailer?fail=true")
            .build()

        client.newCall(request).execute().use { resp ->
            println("code: ${resp.code}")
            println("body: ${resp.body!!.string()}")
            println("trailers: ${resp.trailers().map { "key=${it.first}, value=${it.second}" }}")
        }
    }
}
