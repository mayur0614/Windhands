package com.csmayur.windhands.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.csmayur.windhands.R
import com.csmayur.windhands.api.RetrofitClient
import com.csmayur.windhands.model.RegisterRequest
import com.csmayur.windhands.utils.NetworkUtils

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val email = findViewById<EditText>(R.id.reEmail)
        val password = findViewById<EditText>(R.id.rePassword)
        val name = findViewById<EditText>(R.id.reName)
        val registerBtn = findViewById<Button>(R.id.btnRegister)
        val loginText = findViewById<TextView>(R.id.tvLogin)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        loginText.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        registerBtn.setOnClickListener {

            // 🔴 Internet check
            if (!NetworkUtils.isInternetAvailable(this)) {
                Toast.makeText(
                    this,
                    "No Internet Connection",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            val emailText = email.text.toString().trim()
            val passwordText = password.text.toString().trim()
            val nameText = name.text.toString().trim()

            when {
                emailText.isEmpty() -> email.error = "Email required"
                passwordText.isEmpty() -> password.error = "Password required"
                nameText.isEmpty() -> name.error = "Name required"
                else -> {

                    progressBar.visibility = View.VISIBLE
                    registerBtn.isEnabled = false

                    val request = RegisterRequest(
                        name = nameText,
                        email = emailText,
                        password = passwordText
                    )

                    RetrofitClient.apiService.registerUser(request)
                        .enqueue(object : retrofit2.Callback<Any> {

                            override fun onResponse(
                                call: retrofit2.Call<Any>,
                                response: retrofit2.Response<Any>
                            ) {
                                progressBar.visibility = View.GONE
                                registerBtn.isEnabled = true

                                if (response.isSuccessful) {
                                    Toast.makeText(
                                        this@RegisterActivity,
                                        "Registration Successful",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    val intent = Intent(
                                        this@RegisterActivity,
                                        LoginActivity::class.java
                                    )
                                    intent.flags =
                                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(intent)
                                } else {
                                    Toast.makeText(
                                        this@RegisterActivity,
                                        "Registration Failed",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }

                            override fun onFailure(call: retrofit2.Call<Any>, t: Throwable) {
                                progressBar.visibility = View.GONE
                                registerBtn.isEnabled = true

                                Toast.makeText(
                                    this@RegisterActivity,
                                    "Error: ${t.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        })
                }
            }
        }
    }
}
