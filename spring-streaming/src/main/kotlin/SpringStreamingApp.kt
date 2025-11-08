package sandbox.streaming

import jakarta.servlet.http.HttpServletResponse
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody

@SpringBootApplication
class SpringStreamingApp

fun main(args: Array<String>) {
    runApplication<SpringStreamingApp>(*args)
}

@RestController
class StreamingController {

    // curl -v --raw  "http://localhost:8080/stream/add-trailer?fail=true"
    @GetMapping("/stream/add-trailer")
    fun streamAndAddTrailer(@RequestParam fail: Boolean, response: HttpServletResponse): StreamingResponseBody {
        response.contentType = "application/txt"
        response.setHeader(HttpHeaders.TRAILER, "Fail-Reason")
        var failReason: String? = null
        response.setTrailerFields {
            if (failReason != null) mapOf("Fail-Reason" to failReason) else emptyMap()
        }
        return StreamingResponseBody { output ->
            repeat(3) {
                output.write("Line $it.\n".toByteArray())
                output.flush()

                if (it == 1 && fail) {
                    failReason = "Fail at $it"
                    throw DoNothingException("Should not be present in resp")
                }
            }
        }
    }

    @GetMapping("/stream/abort-connection")
    fun streamAndAbortConnection(@RequestParam fail: Boolean, response: HttpServletResponse): StreamingResponseBody {
        response.contentType = "application/txt"
        return StreamingResponseBody { output ->
            repeat(3) {
                output.write("Line $it.\n".toByteArray())
                output.flush()

                if (it == 1 && fail) {
                    throw AbortConnectionException("Abort connection")
                }
            }
        }
    }

    @GetMapping("/stream/append-exception")
    fun streamAndAppendException(@RequestParam fail: Boolean, response: HttpServletResponse): StreamingResponseBody {
        response.contentType = "application/txt"
        return StreamingResponseBody { output ->
            repeat(3) {
                output.write("Line $it.\n".toByteArray())
                output.flush()

                if (it == 1 && fail) {
                    throw AppendMessageException("Exception is appended to response body")
                }
            }
        }
    }
}

class AbortConnectionException(message: String) : RuntimeException(message)
class AppendMessageException(message: String) : RuntimeException(message)
class DoNothingException(message: String) : RuntimeException(message)

@ControllerAdvice
class CustomControllerAdvice {

    @ExceptionHandler(AbortConnectionException::class)
    fun handleAbortConnection(exception: AbortConnectionException) {
        println(exception.message)
        throw exception
    }

    @ExceptionHandler(AppendMessageException::class)
    fun handleAppendMessage(exception: AppendMessageException): ResponseEntity<String> {
        println(exception.message)
        return ResponseEntity(exception.message, HttpStatus.INTERNAL_SERVER_ERROR)
    }

    @ExceptionHandler(DoNothingException::class)
    fun handleDoNothing(exception: DoNothingException) {
        println(exception.message)
    }
}
