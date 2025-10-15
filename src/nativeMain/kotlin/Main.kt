import com.github.ajalt.clikt.command.SuspendingCliktCommand
import com.github.ajalt.clikt.command.main
import com.github.ajalt.mordant.animation.coroutines.animateInCoroutine
import com.github.ajalt.mordant.terminal.Terminal
import com.github.ajalt.mordant.widgets.progress.progressBar
import com.github.ajalt.mordant.widgets.progress.progressBarLayout
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.curl.Curl
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

fun main(args: Array<String>) {
    runBlocking {
        MyCommand().main(args)
    }
}

class MyCommand : SuspendingCliktCommand("native-cli") {
    private val prettyJson = Json {
        prettyPrint = true
    }

    private val http = HttpClient(Curl) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            })
        }
        defaultRequest {
            url("https://api.restful-api.dev")
            header("Accept", "application/json")
        }
    }

    override suspend fun run() {
        val response: JsonElement = withProgressIndicator(Terminal()) {
            http.get("objects").body()
        }

        echo(prettyJson.encodeToString(response))
    }
}

suspend fun <T> withProgressIndicator(
    terminal: Terminal,
    block: suspend () -> T,
): T {
    val progress = progressBarLayout {
        progressBar(terminal.size.width / 2)
    }
        .animateInCoroutine(terminal)

    return coroutineScope {
        launch { progress.execute() }

        try {
            block()
        } finally {
            progress.clear()
        }
    }
}
