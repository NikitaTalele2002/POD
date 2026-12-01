package com.onspot.finolexdistributor.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import com.onspot.finolexdistributor.databinding.ActivityInspectDetailsBinding
import com.onspot.finolexdistributor.databinding.SubmitDialogBinding
import com.onspot.finolexdistributor.ui.directcustomer.DirectCustomerLoginActivity
import com.onspot.finolexdistributor.ui.distributor.FinolexLoginActivity
import com.onspot.finolexdistributor.utility.SharedPreferenceClass

class HomeActivity: AppCompatActivity() {
    private lateinit var binding: ActivityInspectDetailsBinding
    var sharedPreferenceClass: SharedPreferenceClass? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInspectDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.toolbarTitle.text = "CHOOSE LOGIN"
        binding.toolbar.ivBack.visibility = View.GONE
        sharedPreferenceClass= SharedPreferenceClass(this@HomeActivity)
        binding.btnLoginDist.setOnClickListener{
            val role1 = sharedPreferenceClass!!.getValue_boolean("ISLOGIN")
        println("role1 $role1")
        if(sharedPreferenceClass!!.getValue_boolean("ISLOGIN")){
            startActivity(Intent(this@HomeActivity, MainActivity::class.java)
                .putExtra("FROM","FINOLEX"))
            finish()
        }else{
            startActivity(Intent(this@HomeActivity, FinolexLoginActivity::class.java))
            //finish()
        }
        }
        binding.btnLoginCustomer.setOnClickListener{
            startActivity(Intent(this@HomeActivity, DirectCustomerLoginActivity::class.java))
            //finish()
        }
    }
}