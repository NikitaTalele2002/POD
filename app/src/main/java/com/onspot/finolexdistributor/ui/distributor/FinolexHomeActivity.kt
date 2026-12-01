package com.onspot.finolexdistributor.ui.distributor

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.onspot.finolexdistributor.databinding.ActivityHomeRetailerBinding
import com.onspot.finolexdistributor.utility.SharedPreferenceClass

class FinolexHomeActivity: Fragment() {
    private var _binding: ActivityHomeRetailerBinding? = null
    private val binding get() = _binding!!
    var i = 0
    private var progressDialog: ProgressDialog? = null
    var sharedPreferenceClass: SharedPreferenceClass? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = ActivityHomeRetailerBinding.inflate(inflater, container, false)
        val root: View = binding.root
        progressDialog =  ProgressDialog(requireContext())
        progressDialog!!.setMessage("Loading Please wait")
        progressDialog!!.setCancelable(false)
        sharedPreferenceClass = SharedPreferenceClass(requireContext())

        binding.textWelcome.text = "Welcome ${sharedPreferenceClass?.getValue_string("CODE")}"
        binding.btnRcv.setOnClickListener {
            val intent = Intent(requireActivity(), DistributorScannerViewActivity::class.java)
            startActivity(intent)
        }
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}