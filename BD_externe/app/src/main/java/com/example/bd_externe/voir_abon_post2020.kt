package com.example.bd_externe

import android.os.Bundle
import android.widget.ListView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import android.content.Context
import android.os.AsyncTask
import java.net.URL
import java.net.HttpURLConnection
import java.io.BufferedReader
import java.io.InputStreamReader
import org.json.JSONObject

class voir_abon_post2020 : AppCompatActivity() {
    private lateinit var listView: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_voir_abon_post2020)

        listView = findViewById(R.id.listViewPost2020)
        GetAbonnementsPost2020().execute()
    }

    private inner class GetAbonnementsPost2020 : AsyncTask<Void, Void, String>() {
        override fun doInBackground(vararg p0: Void): String {
            try {
                val url = URL("http://192.168.0.185:8080/AndroidToMySQL/voir_abon_post2020.php")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"

                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val result = StringBuilder()
                var line: String?

                while (reader.readLine().also { line = it } != null) {
                    result.append(line)
                }
                return result.toString()
            } catch (e: Exception) {
                return "Erreur: ${e.message}"
            }
        }

        override fun onPostExecute(result: String) {
            try {
                val jsonObject = JSONObject(result)
                val etudiants = jsonObject.getJSONArray("etudiants")
                val etudiantsList = ArrayList<String>()

                for (i in 0 until etudiants.length()) {
                    val etudiant = etudiants.getJSONObject(i)
                    val nomComplet = etudiant.getString("nom_complet")
                    val anneeAbon = etudiant.getString("annee_abonnement")
                    etudiantsList.add("$nomComplet ($anneeAbon)")
                }

                val adapter = ArrayAdapter(
                    this@voir_abon_post2020,
                    android.R.layout.simple_list_item_1,
                    etudiantsList
                )
                listView.adapter = adapter
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}