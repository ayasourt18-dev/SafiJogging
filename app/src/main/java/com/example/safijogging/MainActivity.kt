package com.example.safijogging

import android.Manifest
import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import pub.devrel.easypermissions.AppSettingsDialog
import pub.devrel.easypermissions.EasyPermissions

class MainActivity : AppCompatActivity(), EasyPermissions.PermissionCallbacks {

    private lateinit var tvSuivi: TextView
    private lateinit var tvPosition: TextView
    private lateinit var btnStartTracking: Button

    companion object {
        const val RC_LOCATION = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvSuivi = findViewById(R.id.tvSuivi)
        tvPosition = findViewById(R.id.tvPosition)
        btnStartTracking = findViewById(R.id.btnStartTracking)

        btnStartTracking.setOnClickListener {
            checkLocationPermission()
        }
    }

    private fun checkLocationPermission() {
        if (EasyPermissions.hasPermissions(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            )) {
            startTracking()
        } else {
            EasyPermissions.requestPermissions(
                this,
                "SafiJogging a besoin de votre position pour suivre votre course.",
                RC_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )

        EasyPermissions.onRequestPermissionsResult(
            requestCode, permissions, grantResults, this
        )
    }

    override fun onPermissionsGranted(
        requestCode: Int, perms: List<String>
    ) {
        if (requestCode == RC_LOCATION) startTracking()
    }

    override fun onPermissionsDenied(
        requestCode: Int, perms: List<String>
    ) {
        if (EasyPermissions.somePermissionPermanentlyDenied(this, perms)) {
            AppSettingsDialog.Builder(this).build().show()
        }

        Toast.makeText(
            this,
            "Permission refusée. Impossible d'activer le suivi.",
            Toast.LENGTH_LONG
        ).show()

        btnStartTracking.isEnabled = false
    }

    private fun startTracking() {
        tvSuivi.text = "Suivi activé ✅"
        showLocation()
    }

    @SuppressLint("MissingPermission")
    private fun showLocation() {
        LocationServices.getFusedLocationProviderClient(this)
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                tvPosition.text = if (location == null)
                    "Position introuvable"
                else
                    "%.4f, %.4f".format(
                        location.latitude,
                        location.longitude
                    )
            }
    }
}