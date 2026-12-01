package com.onspot.finolexdistributor.ui.distributor

import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.StringRequest
import com.onspot.finolexdistributor.R
import com.onspot.finolexdistributor.databinding.ActivityScannerBinding
import com.onspot.finolexdistributor.utility.SharedPreferenceClass
import com.onspot.finolexdistributor.utility.Util
import com.onspot.finolexdistributor.webservices.AppController
import org.json.JSONException
import org.json.JSONObject

class DistributorScannerViewActivity: AppCompatActivity() {
    private lateinit var binding: ActivityScannerBinding
    var i = 0
    private var progressDialog: ProgressDialog? = null
    var sharedPreferenceClass: SharedPreferenceClass? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityScannerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        progressDialog =  ProgressDialog(this@DistributorScannerViewActivity)
        progressDialog!!.setMessage("Loading Please wait")
        progressDialog!!.setCancelable(false)
        sharedPreferenceClass= SharedPreferenceClass(this@DistributorScannerViewActivity)
        binding.toolbar.toolbarTitle.text = "Scan Code"
        binding.textWelcome.text = "Welcome ${sharedPreferenceClass?.getValue_string("CODE")}"
        binding.toolbar.ivBack.setOnClickListener{
            finish()
        }
        binding.ivScan.setOnClickListener {
            val intent = Intent(this@DistributorScannerViewActivity, DistributorScannerActivity::class.java)
            startActivity(intent)
        }
        binding.btnScan.setOnClickListener {
            val codeD = binding.etSearch.text.toString().trim()
            if(codeD.isBlank()){
                showAlert("Alert!","Please enter code")
            }else{
                if(Util.isNetworkAvailable(this)){
                    verifyCode(codeD)
                }
            }
        }
    }
    private fun verifyCode(code: String) {
        progressDialog?.show()
        val tagJsonReq = "user_login"
        val url = resources.getString(R.string.main_url) + resources.getString(R.string.dn_pl_data)
        Log.d("URL DATA", url)
        val jObj = JSONObject()
        try {
            jObj.put("dn_pl_number", code)
        } catch (e: JSONException) {
            e.printStackTrace()
        }
        println("params are :$jObj")
        val request = JsonObjectRequest(Request.Method.POST, url, jObj, // No JSON body
            { response ->
                progressDialog?.dismiss()
                try {
                    Log.d("audit Response", response.toString())
                    if (response.getBoolean("success")) {
                        val dataObj = response.getJSONObject("item_data")
                        val intent = Intent(this@DistributorScannerViewActivity, SubmitAuditActivity::class.java)
                        intent.putExtra("DATA_OBJECT", dataObj.toString())
                        startActivity(intent)
                        finish()
                    } else {
                        showAlert("Alert!", response.getString("message"))
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            },
            { error ->
                progressDialog?.dismiss()
                if (error.message == null) {
                    if (i < 3) {
                        Log.e("Retry due to error", "for time : $i")
                        i++
                        verifyCode(code)
                    } else {
                        showAlert("Alert!", "Server Error! Please try after some time")
                    }

                } else {
                    showAlert("Alert!", "Server Error! Please try after some time")
                }
            }
        )

        request.retryPolicy = DefaultRetryPolicy(
            30000,
            0,
            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        )

        AppController.getInstance()
            .requestQueue
            .add(request)
            .addMarker(tagJsonReq)
    }

    private fun showAlert(title: String?, message: String?) {
        val alert = AlertDialog.Builder(this)
        alert.setTitle(title)
        alert.setCancelable(false)
        alert.setMessage(message)
        alert.setPositiveButton(
            "OK",
            DialogInterface.OnClickListener { dialog: DialogInterface?, which: Int ->
                dialog?.dismiss()
            })
        alert.show()
    }
}