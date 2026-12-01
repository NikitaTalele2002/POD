package com.onspot.finolexdistributor.webservices

import com.android.volley.AuthFailureError
import com.android.volley.NetworkResponse
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.HttpHeaderParser
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.IOException

abstract class VolleyMultipartRequest(
    method: Int,
    url: String,
    private val listener: Response.Listener<NetworkResponse>,
    errorListener: Response.ErrorListener
) : Request<NetworkResponse>(method, url, errorListener) {

    private val boundary = "apiclient-" + System.currentTimeMillis()
    private val mimeType = "multipart/form-data;boundary=$boundary"

    override fun getBodyContentType(): String = mimeType

    @Throws(AuthFailureError::class)
    override fun getBody(): ByteArray {
        val bos = ByteArrayOutputStream()
        val dos = DataOutputStream(bos)

        try {
            // Text params
            getTextParams()?.forEach { (key, value) ->
                buildTextPart(dos, key, value)
            }

            // File params
            data?.forEach { (key, fileData) ->
                buildFilePart(dos, fileData, key)
            }

            dos.writeBytes("--$boundary--\r\n")
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return bos.toByteArray()
    }

    protected open fun getTextParams(): Map<String, String>? = null
    protected open val data: Map<String, DataPart>? = null

    override fun parseNetworkResponse(response: NetworkResponse): Response<NetworkResponse> {
        return Response.success(response, HttpHeaderParser.parseCacheHeaders(response))
    }

    override fun deliverResponse(response: NetworkResponse) {
        listener.onResponse(response)
    }

    data class DataPart(
        val fileName: String,
        val content: ByteArray,
        val type: String
    )

    @Throws(IOException::class)
    private fun buildTextPart(dos: DataOutputStream, name: String, value: String) {
        dos.writeBytes("--$boundary\r\n")
        dos.writeBytes("Content-Disposition: form-data; name=\"$name\"\r\n\r\n")
        dos.writeBytes(value)
        dos.writeBytes("\r\n")
    }

    @Throws(IOException::class)
    private fun buildFilePart(dos: DataOutputStream, dataFile: DataPart, inputName: String) {
        dos.writeBytes("--$boundary\r\n")
        dos.writeBytes(
            "Content-Disposition: form-data; name=\"$inputName\"; filename=\"${dataFile.fileName}\"\r\n"
        )
        dos.writeBytes("Content-Type: ${dataFile.type}\r\n\r\n")
        dos.write(dataFile.content)
        dos.writeBytes("\r\n")
    }
}