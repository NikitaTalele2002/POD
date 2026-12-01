package com.onspot.finolexdistributor.ui

import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavInflater
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.android.volley.AuthFailureError
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.google.android.material.navigation.NavigationView
import com.onspot.finolexdistributor.R
import com.onspot.finolexdistributor.database.SQLiteDB
import com.onspot.finolexdistributor.databinding.ActivityMainBinding
import com.onspot.finolexdistributor.ui.distributor.FinolexLoginActivity
import com.onspot.finolexdistributor.utility.SharedPreferenceClass
import com.onspot.finolexdistributor.utility.Util
import com.onspot.finolexdistributor.webservices.AppController
import org.json.JSONException
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    var from = ""
    var i = 0
    var db: SQLiteDB? = null
    private var progressDialog: ProgressDialog? = null
    var sharedPreferenceClass: SharedPreferenceClass? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = SQLiteDB(this)
        setSupportActionBar(binding.appBarMain.toolbar)
        progressDialog =  ProgressDialog(this@MainActivity)
        progressDialog!!.setMessage("Loading Please wait")
        progressDialog!!.setCancelable(false)
        sharedPreferenceClass= SharedPreferenceClass(this@MainActivity)

        from = intent.getStringExtra("FROM")!!
        val drawerLayout: DrawerLayout = binding.drawerLayout
        val navView: NavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        appBarConfiguration = AppBarConfiguration(setOf(
            R.id.nav_finolex,
            R.id.nav_slideshow,
            R.id.nav_submitted,
            R.id.nav_logout
        ), drawerLayout)
        setupDrawerContent(navView)
        val navInflater: NavInflater = navController.navInflater
        val graph = navInflater.inflate(R.navigation.mobile_navigation)
        if(from == "FINOLEX"){
            graph.setStartDestination(R.id.nav_finolex)
        }
        navController.graph = graph
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)
        //Setting Navigation View Item Selected Listener to handle the item click of the navigation menu
        navView.setNavigationItemSelectedListener(NavigationView.OnNavigationItemSelectedListener { menuItem ->
            // This method will trigger on item Click of navigation menu
            when (menuItem.itemId) {
                R.id.nav_logout -> {
                    if (drawerLayout.isDrawerOpen(Gravity.LEFT)) {
                        drawerLayout.closeDrawer(Gravity.LEFT)
                    }
                    showLogout()
                }
                R.id.nav_finolex -> {
                    if (drawerLayout.isDrawerOpen(Gravity.LEFT)) {
                        drawerLayout.closeDrawer(Gravity.LEFT)
                    }
                }
                R.id.nav_slideshow -> {
                    if (drawerLayout.isDrawerOpen(Gravity.LEFT)) {
                        drawerLayout.closeDrawer(Gravity.LEFT)
                    }
                }
                R.id.nav_submitted -> {
                    if (drawerLayout.isDrawerOpen(Gravity.LEFT)) {
                        drawerLayout.closeDrawer(Gravity.LEFT)
                    }
                    val arrList = db!!.allTXNData
                    println("arrList "+arrList.size)
                    println("arrList1 $arrList")
                }
            }
            true
        })
    }

    private fun setupDrawerContent(navigationView: NavigationView) {
        val navMenu: Menu = navigationView.menu
        val navItemSync: MenuItem = navMenu.findItem(R.id.nav_slideshow)
        val navItemSub: MenuItem = navMenu.findItem(R.id.nav_submitted)
        val navItemFino: MenuItem = navMenu.findItem(R.id.nav_finolex)
        if(from == "FINOLEX"){
            //navItemFino.isVisible = true
            //navItemSync.isVisible = true
            //navItemSub.isVisible = true
        }
    }

    private fun showAlert(Title: String, Message: String) {
        //capture.onPause();
        val alert = AlertDialog.Builder(this@MainActivity)
        alert.setTitle(Title)
        alert.setCancelable(false)
        alert.setMessage(Message)
        alert.setPositiveButton(
            "OK",
            DialogInterface.OnClickListener { dialog, which -> //capture.onResume();
               dialog.dismiss()
            })
        alert.show()
    }
    private fun showLogout(){
        AlertDialog.Builder(this@MainActivity)
            .setTitle("Alert")
            .setCancelable(false)
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { dialog, which ->
                //db?.emptyBadgeTable()
                if(Util.isNetworkAvailable(this@MainActivity)){
                    //validateLogout()
                    sharedPreferenceClass!!.clearData()
                    startActivity(Intent(this@MainActivity, HomeActivity::class.java))
                    finishAffinity()
                }else{
                    Toast.makeText(this@MainActivity, "NO Internet Available!", Toast.LENGTH_LONG).show()
                }

            }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.main, menu)
        return true
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    private fun validateLogout() {
        progressDialog?.show()
        val tag_json_req = "user_login"
        val data: StringRequest = object : StringRequest(Method.POST,
            resources.getString(R.string.main_url) + resources
                .getString(R.string.logout_url) + sharedPreferenceClass!!.getValue_string("TOKEN"),
            Response.Listener<String?> { response ->
                progressDialog?.dismiss()
                try {
                    Log.d("login response is ", response!!)
                    val jsonObject = JSONObject(response)
                    if (jsonObject.getBoolean("success")) {
                        Toast.makeText(this@MainActivity, jsonObject.getString("message"), Toast.LENGTH_LONG).show()
                        sharedPreferenceClass!!.clearData()
                        startActivity(Intent(this@MainActivity, FinolexLoginActivity::class.java))
                        finishAffinity()

                    } else {
                        Toast.makeText(this@MainActivity, jsonObject.getString("message"), Toast.LENGTH_LONG).show()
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
                        validateLogout()
                    } else {
                        Toast.makeText(this@MainActivity, "Check your network connection.",
                            Toast.LENGTH_LONG
                        ).show()

                    }
                } else Toast.makeText(this@MainActivity, error.message, Toast.LENGTH_LONG).show()
            }) {

            @Throws(AuthFailureError::class)
            override fun getParams(): Map<String, String> {
                val params: MutableMap<String, String> = HashMap()
                Log.d("params are :", "" + params)
                return params
            }
        }
        data.setRetryPolicy(DefaultRetryPolicy(30000, 0, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT))
        AppController.getInstance().requestQueue.add(data).addMarker(tag_json_req)
    }

}