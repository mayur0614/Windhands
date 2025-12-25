package com.csmayur.windhands.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.csmayur.windhands.R
import com.csmayur.windhands.api.RetrofitClient
import com.csmayur.windhands.model.LoginRequest
import com.csmayur.windhands.utils.NetworkUtils

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val email = findViewById<EditText>(R.id.etEmail)
        val password = findViewById<EditText>(R.id.etPassword)
        val loginBtn = findViewById<Button>(R.id.btnLogin)
        val registerText = findViewById<TextView>(R.id.tvRegister)
        val progressBar = findViewById<ProgressBar>(R.id.loginProgressBar)

        loginBtn.setOnClickListener {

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

            when {
                emailText.isEmpty() -> email.error = "Email required"
                passwordText.isEmpty() -> password.error = "Password required"
                else -> {

                    progressBar.visibility = View.VISIBLE
                    loginBtn.isEnabled = false

                    val request = LoginRequest(
                        email = emailText,
                        password = passwordText
                    )

                    RetrofitClient.apiService.loginUser(request)
                        .enqueue(object : retrofit2.Callback<Any> {

                            override fun onResponse(
                                call: retrofit2.Call<Any>,
                                response: retrofit2.Response<Any>
                            ) {
                                progressBar.visibility = View.GONE
                                loginBtn.isEnabled = true

                                if (response.isSuccessful) {
                                    Toast.makeText(
                                        this@LoginActivity,
                                        "Login Successful",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    val intent = Intent(
                                        this@LoginActivity,
                                        HomeActivity::class.java
                                    )
                                    intent.flags =
                                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(intent)

                                } else {
                                    Toast.makeText(
                                        this@LoginActivity,
                                        "Invalid email or password",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }

                            override fun onFailure(call: retrofit2.Call<Any>, t: Throwable) {
                                progressBar.visibility = View.GONE
                                loginBtn.isEnabled = true

                                Toast.makeText(
                                    this@LoginActivity,
                                    "Error: ${t.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        })
                }
            }
        }

        registerText.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
