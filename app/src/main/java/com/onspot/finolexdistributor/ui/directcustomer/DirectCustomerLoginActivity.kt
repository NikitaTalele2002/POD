package com.onspot.finolexdistributor.ui.directcustomer

import android.Manifest
import android.app.ProgressDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.android.volley.AuthFailureError
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.Request.Method
import com.android.volley.Response
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.StringRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.onspot.finolexdistributor.R
import com.onspot.finolexdistributor.databinding.ActivityDirectCustomerLoginBinding
import com.onspot.finolexdistributor.databinding.ActivityFinolexLayoutBinding
import com.onspot.finolexdistributor.ui.MainActivity
import com.onspot.finolexdistributor.utility.SharedPreferenceClass
import com.onspot.finolexdistributor.utility.Util
import com.onspot.finolexdistributor.webservices.AppController
import org.json.JSONException
import org.json.JSONObject

class DirectCustomerLoginActivity: AppCompatActivity() {

    private lateinit var binding: ActivityDirectCustomerLoginBinding
    var i = 0
    var latitude = ""
    var longitude = ""
    private var progressDialog: ProgressDialog? = null
    var sharedPreferenceClass: SharedPreferenceClass? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDirectCustomerLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        progressDialog =  ProgressDialog(this@DirectCustomerLoginActivity)
        progressDialog!!.setMessage("Loading Please wait")
        progressDialog!!.setCancelable(false)
        sharedPreferenceClass= SharedPreferenceClass(this@DirectCustomerLoginActivity)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        binding.signin.setOnClickListener{
            if (Util.validateFields(binding.etExistingUserNo) &&
                Util.validateFields(binding.etPassword) && Util.isNetworkAvailable(this)) {
                submitCode()
                //startActivity(Intent(this@FinolexLoginActivity, SAPActivity::class.java))
            }
        }
        checkPermissionAndGetLocation()
    }

    private fun checkPermissionAndGetLocation() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getCurrentLocation()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                getCurrentLocation()
            } else {
                Log.d("LOCATION", "Permission denied")
            }
        }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun getCurrentLocation() {
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location: Location? ->
            location?.let {
                latitude = it.latitude.toString()
                longitude = it.longitude.toString()
                Log.d("LOCATION", "Latitude: $latitude")
                Log.d("LOCATION", "Longitude: $longitude")
            }
        }
    }

    private fun submitCode() {
        progressDialog?.show()
        val tagJsonReq = "user_login"
        val url = resources.getString(R.string.main_url) +
                resources.getString(R.string.login_url_direct_customer)
        Log.d("URL DATA", url)
        val jObj = JSONObject()
        try {
            jObj.put("sap_id", binding.etExistingUserNo.text.toString().trim())
            jObj.put("number", binding.etPassword.text.toString().trim())
            jObj.put("latitude", latitude)
            jObj.put("longitude", longitude)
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
                        Toast.makeText(this@DirectCustomerLoginActivity, response.getString("message"), Toast.LENGTH_LONG).show()
                        binding.tvSubTitle.text = "Enter OTP"
                        binding.titExsuserno.visibility = View.GONE
                        binding.titMobile.visibility = View.GONE
                        binding.titleOtp.visibility = View.VISIBLE
                        binding.signin.text = "verify and login"
                        binding.signin.isEnabled = false

                    } else {
                        Toast.makeText(this@DirectCustomerLoginActivity, response.getString("message"), Toast.LENGTH_LONG).show()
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
                        submitCode()
                    } else {
                        Toast.makeText(this@DirectCustomerLoginActivity, "Server Error! Please try after some time",
                            Toast.LENGTH_LONG
                        ).show()                    }

                } else {
                    Toast.makeText(this@DirectCustomerLoginActivity, "Server Error! Please try after some time",
                        Toast.LENGTH_LONG
                    ).show()
                    //showAlert("Alert!", "Server Error! Please try after some time")
                }
            }
        )

        request.retryPolicy = DefaultRetryPolicy(30000, 0, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)
        AppController.getInstance().requestQueue.add(request).addMarker(tagJsonReq)
    }
}