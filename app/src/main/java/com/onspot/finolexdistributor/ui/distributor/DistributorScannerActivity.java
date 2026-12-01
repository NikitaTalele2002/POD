package com.onspot.finolexdistributor.ui.distributor;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.Image;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.OptIn;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.onspot.finolexdistributor.R;
import com.onspot.finolexdistributor.utility.SharedPreferenceClass;
import com.onspot.finolexdistributor.utility.Util;
import com.onspot.finolexdistributor.webservices.AppController;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class DistributorScannerActivity extends AppCompatActivity {
    private AlertDialog.Builder alert = null;
    private ProcessCameraProvider cameraProvider;
    private BarcodeScanner barcodeScanner;
    private PreviewView previewView;
    private AppCompatButton btnStop;
    private String from = "", fgCode = "", monoCode = "";
    SharedPreferenceClass sharedPreferenceClass;
    private boolean isScanningPaused = false;
    private ProgressDialog progressDialog;
    private int i =0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner_new);
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading Please wait");
        progressDialog.setCancelable(false);
        sharedPreferenceClass = new SharedPreferenceClass(this);
        ImageView ivBack = findViewById(R.id.ivBack);
        TextView title = findViewById(R.id.toolbar_title);

        previewView = findViewById(R.id.previewView);
        btnStop = findViewById(R.id.button_stop_scanning);
        from = getIntent().getStringExtra("FROM");
        //title.setText("SCAN AND ACTIVATE WARRANTY");
        title.setText("SCAN CODE");

        barcodeScanner = BarcodeScanning.getClient();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 1001);
        } else {
            startCamera();
        }

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
    }
    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCamera();
            } catch (ExecutionException | InterruptedException e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void bindCamera() {
        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(this), imageProxy -> {
            processImage(imageProxy);
        });

        CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

        cameraProvider.unbindAll();
        cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void processImage(ImageProxy imageProxy) {
        if (isScanningPaused) {
            imageProxy.close();
            return;
        }

        Image mediaImage = imageProxy.getImage();
        if (mediaImage == null) {
            return;
        }

        InputImage image = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees());

        barcodeScanner.process(image).addOnSuccessListener(barcodes -> {
                    for (Barcode barcode : barcodes) {
                        String value = barcode.getRawValue();
                        if (value != null && !value.isEmpty()) {
                            if(value.contains("https")){
                                String[] parts = value.split("/");
                                String validCode = parts[parts.length - 1];  // Get the last part
                                System.out.println("Code: " + validCode);
                                handleResult(validCode);
                            }else{
                                handleResult(value);
                            }
                            imageProxy.close();
                            return;
                        }
                    }
                    imageProxy.close();
                })
                .addOnFailureListener(e -> {
                    imageProxy.close();
                });
    }

    private void handleResult(String result) {
        Toast.makeText(this, "Scanned: " + result, Toast.LENGTH_SHORT).show();
        if(Util.isNetworkAvailable(DistributorScannerActivity.this)){
            verifyCode(result);
        }
    }
    private void verifyCode(String code) {
        isScanningPaused = true;
        if (progressDialog != null) {progressDialog.show();}
        String tagJsonReq = "user_login";
        String url = getResources().getString(R.string.main_url) + getResources().getString(R.string.dn_pl_data);
        Log.d("URL DATA", url);
        JSONObject jObj = new JSONObject();
        try {
            jObj.put("dn_pl_number", code);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Log.d("params are :", jObj.toString());
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jObj, response -> {
                    if (progressDialog != null) {progressDialog.dismiss();}
                    try {
                        Log.d("audit Response", response.toString());
                        if (response.getBoolean("success")) {
                            JSONObject dataObj = response.getJSONObject("item_data");
                            Intent intent = new Intent(DistributorScannerActivity.this, SubmitAuditActivity.class);
                            intent.putExtra("DATA_OBJECT", dataObj.toString());
                            startActivity(intent);
                            finish();
                        } else {
                            showAlert("Alert!", response.getString("message"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    if (progressDialog != null) {progressDialog.dismiss();}
                    if (error.getMessage() == null) {
                        if (i < 3) {
                            Log.e("Retry due to error", "for time : " + i);
                            i++;
                            verifyCode(code);
                        } else {
                            showAlert("Alert!", "Server Error! Please try after some time");
                        }
                    } else {
                        showAlert("Alert!", "Server Error! Please try after some time");
                    }
                }
        );
        request.setRetryPolicy(new DefaultRetryPolicy(30000, 0, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        AppController.getInstance().getRequestQueue().add(request).addMarker(tagJsonReq);
    }
    private void showAlert(String Title, String Message) {
        alert = new AlertDialog.Builder(this);
        alert.setTitle(Title);
        alert.setCancelable(false);
        alert.setMessage(Message);
        alert.setPositiveButton("OK", (dialog, which) -> {
            alert = null;
            isScanningPaused = false;
        });
        alert.show();
    }
}
