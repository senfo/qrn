package com.qrn.dashboard.data.remote

import android.util.Xml
import com.qrn.dashboard.data.remote.dto.HamQslDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import javax.inject.Inject

class HamQslRemoteSource @Inject constructor(
    private val client: OkHttpClient,
) {
    suspend fun fetchSolarData(): HamQslDto = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("https://www.hamqsl.com/solarxml.php")
            .build()

        val body = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("HamQSL HTTP ${response.code}")
            response.body?.string() ?: error("HamQSL empty body")
        }

        parseXml(body)
    }

    private fun parseXml(xml: String): HamQslDto {
        val parser: XmlPullParser = Xml.newPullParser()
        parser.setInput(xml.reader())

        var sfi: Int? = null
        var kIndex: Int? = null
        var aIndex: Int? = null
        var ssn: Int? = null
        var xrayClass: String? = null
        var currentTag = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> currentTag = parser.name ?: ""
                XmlPullParser.TEXT -> {
                    val text = parser.text?.trim() ?: ""
                    when (currentTag) {
                        "solarflux"  -> sfi = text.toIntOrNull()
                        "kindex"     -> kIndex = text.toIntOrNull()
                        "aindex"     -> aIndex = text.toIntOrNull()
                        "sunspots"   -> ssn = text.toIntOrNull()
                        "xray"       -> xrayClass = text.takeIf { it.isNotBlank() }
                    }
                }
                XmlPullParser.END_TAG -> currentTag = ""
            }
            eventType = parser.next()
        }

        return HamQslDto(sfi = sfi, kIndex = kIndex, aIndex = aIndex, ssn = ssn, xrayClass = xrayClass)
    }
}
