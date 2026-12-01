package com.onspot.finolexdistributor.ui.distributor

import android.app.Dialog
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.AuthFailureError
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.onspot.finolexdistributor.R
import com.onspot.finolexdistributor.databinding.ActivityFinolexLayoutBinding
import com.onspot.finolexdistributor.ui.MainActivity
import com.onspot.finolexdistributor.utility.SharedPreferenceClass
import com.onspot.finolexdistributor.utility.Util
import com.onspot.finolexdistributor.webservices.AppController
import org.json.JSONException
import org.json.JSONObject

class FinolexLoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFinolexLayoutBinding
    var i = 0
    private var progressDialog: ProgressDialog? = null
    var sharedPreferenceClass: SharedPreferenceClass? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFinolexLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        progressDialog =  ProgressDialog(this@FinolexLoginActivity)
        progressDialog!!.setMessage("Loading Please wait")
        progressDialog!!.setCancelable(false)
        sharedPreferenceClass= SharedPreferenceClass(this@FinolexLoginActivity)
        binding.signin.setOnClickListener{
            if (Util.validateFields(binding.etExistingUserNo) &&
                Util.validateFields(binding.etPassword) && Util.isNetworkAvailable(this)) {
                validateLogin()
                //startActivity(Intent(this@FinolexLoginActivity, SAPActivity::class.java))
            }
        }
    }



    private fun validateLogin() {
        progressDialog?.show()
        val tag_json_req = "user_login"
        val email = binding.etExistingUserNo.text.toString().trim()
        val url = resources.getString(R.string.main_url) +
                resources.getString(R.string.login_url_distributor) + email + "&number="+binding.etPassword.text.toString().trim()
        println("url data: $url")
        val data: StringRequest = object : StringRequest(Method.POST, url, Response.Listener<String?> { response ->
                progressDialog?.dismiss()
                try {
                    Log.d("login response is ", response!!)
                    val jsonObject = JSONObject(response)
                    if (jsonObject.getBoolean("success")) {
                        Toast.makeText(this@FinolexLoginActivity, jsonObject.getString("message"), Toast.LENGTH_LONG).show()
                        val dataObj = jsonObject.getJSONObject("data")
                        sharedPreferenceClass?.setValue_boolean("ISLOGIN", true)
                        sharedPreferenceClass?.setValue_string("CODE",dataObj.getString("code"))
                        sharedPreferenceClass?.setValue_string("DESCRIPTION",dataObj.getString("description"))
                        sharedPreferenceClass?.setValue_string("CITY",dataObj.getString("city"))
                        startActivity(Intent(this@FinolexLoginActivity, MainActivity::class.java)
                            .putExtra("FROM","FINOLEX"))
                        finish()
                    } else {
                        Toast.makeText(this@FinolexLoginActivity, jsonObject.getString("message"), Toast.LENGTH_LONG).show()
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }, Response.ErrorListener { error ->
                progressDialog?.dismiss()
                if (error.message == null) {
                    if (i < 3) {
                        Log.e("Retry due to error ", "for time : $i")
                        i++
                        validateLogin()
                    } else {
                        Toast.makeText(this@FinolexLoginActivity, "Check your network connection.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else Toast.makeText(this@FinolexLoginActivity, error.message, Toast.LENGTH_LONG).show()
            }) {

            @Throws(AuthFailureError::class)
            override fun getParams(): Map<String, String> {
                val params: MutableMap<String, String> = HashMap()
                Log.d("params are :", "" + params)
                return params
            }
        }
        data.retryPolicy = DefaultRetryPolicy(30000, 0, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)
        AppController.getInstance().requestQueue.add(data).addMarker(tag_json_req)
    }
}