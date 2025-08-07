package com.example.bd_externe

import android.content.Context
import android.os.AsyncTask
import android.app.AlertDialog
import java.io.*
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class dbWorker(private val context: Context) : AsyncTask<String, Void, String>() {
    private lateinit var alertDialog: AlertDialog

    override fun onPreExecute() {
        alertDialog = AlertDialog.Builder(context).create()
        alertDialog.setTitle("Login Status")
    }

    override fun doInBackground(vararg params: String): String {
        val loginUrl = "http://192.168.0.185:8080/AndroidToMySQL/login.php"
        try {
            val url = URL(loginUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true

            val postData = "username=${URLEncoder.encode(params[0], "UTF-8")}&" +
                    "mot_de_passe=${URLEncoder.encode(params[1], "UTF-8")}"

            val outputStream = connection.outputStream
            val writer = BufferedWriter(OutputStreamWriter(outputStream, "UTF-8"))
            writer.write(postData)
            writer.flush()
            writer.close()
            outputStream.close()

            val inputStream = connection.inputStream
            val reader = BufferedReader(InputStreamReader(inputStream))
            val result = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                result.append(line)
            }

            return result.toString()
        } catch (e: Exception) {
            return e.message ?: "Erreur de connexion"
        }
    }

    override fun onPostExecute(result: String) {
        alertDialog.setMessage(result)
        alertDialog.show()
    }
}