package com.onspot.finolexdistributor.ui.distributor

import android.app.Dialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.annotation.UiThread
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.onspot.finolexdistributor.R
import com.onspot.finolexdistributor.databinding.SubmitDialogBinding
import com.onspot.finolexdistributor.ui.MainActivity
import com.onspot.finolexdistributor.utility.SharedPreferenceClass
import com.onspot.finolexdistributor.utility.Util
import com.onspot.finolexdistributor.webservices.AppController
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class SubmitAuditActivity: AppCompatActivity() {
    private lateinit var binding: SubmitDialogBinding
    var documentId = ""
    var documentType = ""
    var i = 0
    private var progressDialog: ProgressDialog? = null
    var sharedPreferenceClass: SharedPreferenceClass? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = SubmitDialogBinding.inflate(layoutInflater)
        setContentView(binding.root)
        progressDialog =  ProgressDialog(this@SubmitAuditActivity)
        progressDialog!!.setMessage("Loading Please wait")
        progressDialog!!.setCancelable(false)

        sharedPreferenceClass= SharedPreferenceClass(this@SubmitAuditActivity)

        binding.toolbar.ivBack.setOnClickListener{
            startActivity(Intent(this@SubmitAuditActivity, MainActivity::class.java)
                .putExtra("FROM","FINOLEX"))
            finishAffinity()
        }

        binding.btnRemove.setOnClickListener{
            startActivity(Intent(this@SubmitAuditActivity, MainActivity::class.java)
                .putExtra("FROM","FINOLEX"))
            finishAffinity()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        val objData = intent.getStringExtra("DATA_OBJECT")
        println("objData $objData")
        val jsonObj = JSONObject(objData)
        println("jsonObj $jsonObj")
        documentId = jsonObj.getString("document_id")
        documentType = jsonObj.getString("document_type")
        binding.toolbar.toolbarTitle.text = jsonObj.getString("delivery_note")
        val arrayD = jsonObj.getJSONArray("items")
        val adapter = DocumentListAdapter(getParsedData(arrayD), this@SubmitAuditActivity)
        binding.recyclerView.adapter = adapter

        binding.btnAdd.setOnClickListener {
            showSubmit()
        }
    }

    private fun getParsedData(jsonArray: JSONArray): ArrayList<DistModel> {
        val arrayD = ArrayList<DistModel>()
        if (jsonArray.length() > 0) {
            for (i in 0 until jsonArray.length()) {
                val model = DistModel()
                model.skuId = jsonArray.getJSONObject(i).getString("sku_id")
                model.materialCode = jsonArray.getJSONObject(i).getString("material_code")
                model.materialDesc = jsonArray.getJSONObject(i).getString("material_description")
                model.qty = jsonArray.getJSONObject(i).getString("qty")
                model.unit = jsonArray.getJSONObject(i).getString("unit")
                model.masterCount = jsonArray.getJSONObject(i).getString("master_count")
                arrayD.add(model)
            }
        }
        return arrayD
    }

    class DocumentListAdapter(private val notesList: ArrayList<DistModel>, private val context: Context) :
        RecyclerView.Adapter<DocumentListAdapter.MyViewHolder>() {

        val activity: SubmitAuditActivity = context as SubmitAuditActivity

        inner class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvMatCode: TextView
            val tvDesc: TextView
            val tvQty: TextView

            init {
                tvMatCode = view.findViewById<TextView>(R.id.tvMatCode)
                tvDesc = view.findViewById<TextView>(R.id.tvDesc)
                tvQty = view.findViewById<TextView>(R.id.tvQty)
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
            val itemView: View = LayoutInflater.from(parent.context)
                .inflate(R.layout.summary_list_row, parent, false)
            return MyViewHolder(itemView)
        }

        @RequiresApi(Build.VERSION_CODES.O)
        override fun onBindViewHolder (holder: MyViewHolder, position: Int) {
            val data = notesList[position]
            holder.tvMatCode.text = data.materialCode
            holder.tvDesc.text = data.materialDesc
            holder.tvQty.text = data.qty
        }

        override fun getItemCount(): Int {
            return notesList.size
        }
    }

    private fun showSubmit() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.activity_sap)
        dialog.setCancelable(false) // optional

        val tvHeader = dialog.findViewById<TextView>(R.id.tvHeader)
        val tvSubmitTxt = dialog.findViewById<TextView>(R.id.tvSubmitTxt)
        val etRemark = dialog.findViewById<EditText>(R.id.etRemark)
        val btnYes = dialog.findViewById<Button>(R.id.btnYes)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)
        etRemark.visibility  = View.GONE
        tvHeader.text = "SUBMIT DETAILS"
        tvSubmitTxt.text = "Are you sure you want to submit?"

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnYes.setOnClickListener {
            dialog.dismiss()
            if (Util.isNetworkAvailable(this@SubmitAuditActivity)) {
                submitCode()
            }
        }
        dialog.show()
        if (dialog.window != null) {
            dialog.window!!.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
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
                if(title == "Success"){
                    startActivity(Intent(this@SubmitAuditActivity, MainActivity::class.java)
                        .putExtra("FROM","FINOLEX"))
                    finishAffinity()
                }
            })
        alert.show()
    }

    private fun submitCode() {
        progressDialog?.show()
        val tagJsonReq = "user_login"
        val url = resources.getString(R.string.main_url) + resources.getString(R.string.distributor_rec)
        Log.d("URL DATA", url)
        val jObj = JSONObject()
        try {
            jObj.put("document_type", documentType)
            jObj.put("document_id", documentId)
            jObj.put("name", sharedPreferenceClass?.getValue_string("CODE"))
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
                        showAlert("Success",response.getString("message"))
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
                        submitCode()
                    } else {
                        showAlert("Alert!", "Server Error! Please try after some time")
                    }
                } else {
                    showAlert("Alert!", "Server Error! Please try after some time")
                }
            }
        )
        request.retryPolicy = DefaultRetryPolicy(30000, 0, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)
        AppController.getInstance().requestQueue.add(request).addMarker(tagJsonReq)
    }
}