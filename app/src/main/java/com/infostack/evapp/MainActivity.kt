package com.infostack.evapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.android.material.floatingactionbutton.FloatingActionButton

// ---------------- DATA CLASS ----------------
data class StationData(
    val name: String,
    val location: LatLng,
    val address: String,
    val chargerType: String,
    val cost: String
)

// ---------------- MAIN ACTIVITY ----------------
class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var locationCallback: LocationCallback? = null
    private var userMarker: Marker? = null
    private val stationMarkers = mutableListOf<Marker>()
    private lateinit var btnMyLocation: FloatingActionButton

    private val LOCATION_PERMISSION_REQUEST = 101

    // 🔋 EV Stations
    private val allEvStations = listOf(
        StationData("IOCL - Shabdi", LatLng(17.6568, 75.9068), "Akkalkot Road", "AC/DC", "₹18/kWh"),
        StationData("IOCL - Akkalwade", LatLng(17.6650, 75.8960), "Basaveshwar Nagar", "DC Fast", "₹20/kWh"),
        StationData("UTPL Charging", LatLng(17.6950, 75.9000), "Suste", "DC Fast", "₹19/kWh"),
        StationData("Glida Charger", LatLng(17.6725, 75.9075), "Bale", "AC", "₹15/kWh")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnMyLocation = findViewById(R.id.btnMyLocation)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        btnMyLocation.setOnClickListener {
            if (checkPermission()) moveToUserLocation()
            else requestPermission()
        }

        if (checkPermission()) initMap() else requestPermission()
    }

    private fun checkPermission() =
        ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    private fun requestPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            LOCATION_PERMISSION_REQUEST
        )
    }

    private fun initMap() {
        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.uiSettings.isZoomControlsEnabled = true

        if (checkPermission()) {
            mMap.isMyLocationEnabled = true
            startLiveLocation()
        }

        // 👉 Station click
        mMap.setOnMarkerClickListener { marker ->
            val station = marker.tag as? StationData
            station?.let {
                showStationDetailDialog(it)
                true
            } ?: false
        }
    }

    // ---------------- LIVE LOCATION ----------------
    private fun startLiveLocation() {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 4000
        ).build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                updateUserMarker(location)
                showStations()
            }
        }

        fusedLocationClient.requestLocationUpdates(
            request, locationCallback!!, Looper.getMainLooper()
        )
    }

    private fun updateUserMarker(location: Location) {
        val latLng = LatLng(location.latitude, location.longitude)

        if (userMarker == null) {
            userMarker = mMap.addMarker(
                MarkerOptions()
                    .position(latLng)
                    .title("You are here")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
            )
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14f))
        } else {
            userMarker!!.position = latLng
        }
    }

    // ---------------- STATIONS ----------------
    private fun showStations() {
        stationMarkers.forEach { it.remove() }
        stationMarkers.clear()

        for (station in allEvStations) {
            val marker = mMap.addMarker(
                MarkerOptions()
                    .position(station.location)
                    .title(station.name)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
            )
            marker?.tag = station
            marker?.let { stationMarkers.add(it) }
        }
    }

    // ---------------- STATION DETAIL + BOOKING ----------------
    private fun showStationDetailDialog(station: StationData) {
        AlertDialog.Builder(this)
            .setTitle(station.name)
            .setMessage(
                "📍 Address: ${station.address}\n" +
                        "⚡ Charger: ${station.chargerType}\n" +
                        "💰 Cost: ${station.cost}"
            )
            .setPositiveButton("Book Now") { _, _ ->
                Toast.makeText(
                    this,
                    "✅ Booking Confirmed at ${station.name}",
                    Toast.LENGTH_LONG
                ).show()
            }
            .setNegativeButton("Get Direction") { _, _ ->
                openDirectionInGoogleMaps(station.location)
            }
            .setNeutralButton("Cancel", null)
            .show()
    }

    // ---------------- GOOGLE MAPS DIRECTION ----------------
    private fun openDirectionInGoogleMaps(destination: LatLng) {
        val uri = "google.navigation:q=${destination.latitude},${destination.longitude}".toUri()
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.setPackage("com.google.android.apps.maps")

        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "Google Maps not installed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun moveToUserLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener {
            it?.let { updateUserMarker(it) }
        }
    }

    override fun onPause() {
        super.onPause()
        locationCallback?.let { fusedLocationClient.removeLocationUpdates(it) }
    }
}

