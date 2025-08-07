package com.example.bd_externe

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.BufferedWriter
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {
    private lateinit var txtUsr: EditText
    private lateinit var txtPwd: EditText
    private lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtUsr = findViewById(R.id.txtUsr)
        txtPwd = findViewById(R.id.txtPwd)
        btnLogin = findViewById(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val username = txtUsr.text.toString().trim()
            val password = txtPwd.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginUser(username, password)
        }
    }

    private fun loginUser(username: String, password: String) {
        Thread {
            try {
                val url = URL("http://192.168.0.185:8080/AndroidToMySQL/login.php")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.doOutput = true

                val postData = "username=${URLEncoder.encode(username, "UTF-8")}&" +
                        "mot_de_passe=${URLEncoder.encode(password, "UTF-8")}"

                val outputStream = connection.outputStream
                BufferedWriter(OutputStreamWriter(outputStream)).apply {
                    write(postData)
                    flush()
                    close()
                }
                outputStream.close()

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val response = StringBuilder()
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        response.append(line)
                    }
                    reader.close()

                    val jsonResponse = JSONObject(response.toString())
                    val status = jsonResponse.getString("status")

                    runOnUiThread {
                        if (status == "success") {
                            Toast.makeText(this, "Connexion réussie", Toast.LENGTH_SHORT).show()
                            // Activer le menu de navigation
                            invalidateOptionsMenu()
                        } else {
                            Toast.makeText(this, "Identifiants incorrects", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    runOnUiThread {
                        Toast.makeText(this, "Erreur de connexion", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Erreur : ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val intent: Intent? = when (item.itemId) {
            R.id.menu_creer_compte -> Intent(this, creer_compte::class.java)
            R.id.menu_modifier_compte -> Intent(this, modifier_compte::class.java)
            R.id.menu_voir_abon_pre2020 -> Intent(this, voir_abon_pre2020::class.java)
            R.id.menu_voir_abon_post2020 -> Intent(this, voir_abon_post2020::class.java)
            else -> null
        }

        intent?.let { startActivity(it) }
        return true
    }
}