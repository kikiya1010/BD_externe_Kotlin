package com.example.bd_externe

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.BufferedWriter
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class creer_compte : AppCompatActivity() {
    private lateinit var nomField: EditText
    private lateinit var prenomField: EditText
    private lateinit var emailField: EditText
    private lateinit var motDePasseField: EditText
    private lateinit var usernameField: EditText
    private lateinit var anneeNaissanceField: EditText
    private lateinit var anneeAbonnementField: EditText
    private lateinit var specialiteField: EditText
    private lateinit var paysOrigineField: EditText
    private lateinit var btnCreerCompte: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_creer_compte)

        nomField = findViewById(R.id.nom)
        prenomField = findViewById(R.id.prenom)
        emailField = findViewById(R.id.email)
        motDePasseField = findViewById(R.id.mot_de_passe)
        usernameField = findViewById(R.id.username)
        anneeNaissanceField = findViewById(R.id.annee_naissance)
        anneeAbonnementField = findViewById(R.id.annee_abonnement)
        specialiteField = findViewById(R.id.specialite)
        paysOrigineField = findViewById(R.id.pays_origine)
        btnCreerCompte = findViewById(R.id.btnCreerCompte)

        btnCreerCompte.setOnClickListener {
            // Validation des champs
            if (validateFields()) {
                createAccount()
            }
        }
    }

    private fun validateFields(): Boolean {
        val nom = nomField.text.toString().trim()
        val prenom = prenomField.text.toString().trim()
        val username = usernameField.text.toString().trim()
        val motDePasse = motDePasseField.text.toString().trim()

        return when {
            nom.isEmpty() -> {
                nomField.error = "Nom requis"
                false
            }
            prenom.isEmpty() -> {
                prenomField.error = "Prénom requis"
                false
            }
            username.isEmpty() -> {
                usernameField.error = "Nom d'utilisateur requis"
                false
            }
            motDePasse.isEmpty() -> {
                motDePasseField.error = "Mot de passe requis"
                false
            }
            else -> true
        }
    }

    private fun createAccount() {
        val nom = URLEncoder.encode(nomField.text.toString().trim(), "UTF-8")
        val prenom = URLEncoder.encode(prenomField.text.toString().trim(), "UTF-8")
        val email = URLEncoder.encode(emailField.text.toString().trim(), "UTF-8")
        val motDePasse = URLEncoder.encode(motDePasseField.text.toString().trim(), "UTF-8")
        val username = URLEncoder.encode(usernameField.text.toString().trim(), "UTF-8")
        val anneeNaissance = URLEncoder.encode(anneeNaissanceField.text.toString().trim(), "UTF-8")
        val anneeAbonnement = URLEncoder.encode(anneeAbonnementField.text.toString().trim(), "UTF-8")
        val specialite = URLEncoder.encode(specialiteField.text.toString().trim(), "UTF-8")
        val paysOrigine = URLEncoder.encode(paysOrigineField.text.toString().trim(), "UTF-8")

        Thread {
            try {
                val url = URL("http://192.168.0.185:8080/AndroidToMySQL/creer_un_compte.php")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.doOutput = true

                val postData = "nom=$nom&prenom=$prenom&email=$email&mot_de_passe=$motDePasse" +
                        "&username=$username&annee_naissance=$anneeNaissance" +
                        "&annee_abonnement=$anneeAbonnement&specialite=$specialite&pays_origine=$paysOrigine"

                val outputStream = connection.outputStream
                val writer = BufferedWriter(OutputStreamWriter(outputStream, "UTF-8"))
                writer.write(postData)
                writer.flush()
                writer.close()
                outputStream.close()

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val inputStream = connection.inputStream
                    val reader = inputStream.bufferedReader()
                    val response = reader.use { it.readText() }
                    val jsonResponse = JSONObject(response)

                    runOnUiThread {
                        when (jsonResponse.getString("status")) {
                            "success" -> {
                                Toast.makeText(this, "Compte créé avec succès", Toast.LENGTH_SHORT).show()
                                finish()
                            }
                            else -> Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    runOnUiThread {
                        Toast.makeText(this, "Erreur lors de la création du compte", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Erreur : ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
}