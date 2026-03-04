import com.github.kittinunf.fuel.Fuel
import com.github.kittinunf.fuel.core.FuelError
import com.github.kittinunf.result.Result
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.io.File

fun testHttpGetRequest(url: String): String {
    val (_, response, result) = Fuel.get(url).responseString()
    println("${response.statusCode}\t ${response.headers["Content-Type"]}")

    return when(result) {
        is Result.Failure -> ""
        is Result.Success -> result.value
    }
}

fun testJsoup(source: String, url: String, baseURI: String? = null) {
    val htmlDocument: Document? = when(source) {
        "url" -> Jsoup.connect(url).get()
        "file" -> Jsoup.parse(File(url), "UTF-8", baseURI)
        "string" -> Jsoup.parse(url)
        else -> throw Exception("Unknown source")
    }

    val cssHeadlineSelector = "#first"
    val cssParagraphSelector = "p.custom"
    val cssLinkSelector = "p.custom > a"

    println("Title: ${htmlDocument?.title()}")
    println("Headline: ${htmlDocument?.select(cssHeadlineSelector)?.text()}")

    val paragraphs = htmlDocument?.select(cssParagraphSelector)
    paragraphs?.forEach { println("Paragraph: ${it.text()}") }

    val links = htmlDocument?.select(cssLinkSelector)
    println("-".repeat(50))
    links?.forEach { println("${it.text()}\n\t${it.absUrl("href")}") }
}

fun main() {
    val projectPath = System.getProperty("user.dir")
    val htmlPath = "$projectPath/src/main/resources/example.html"
    val url = "https://khttp.readthedocs.io/en/latest/"

    val htmlContent = testHttpGetRequest(url)
    println("*".repeat(50))

    testJsoup("url", url)
    println("*".repeat(50))

    testJsoup("file", htmlPath, "mike.tuiasi.ro")
    println("*".repeat(50))

    testJsoup("string", htmlContent)
}