package com.infostack.evapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*

class HomeActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        val station = Station(
            "Green Charge Station",
            "Fast|Available",
            12.9716,
            77.5946
        )

        val marker = mMap.addMarker(
            MarkerOptions()
                .position(LatLng(station.lat, station.lng))
                .title(station.name)
        )
        marker?.tag = station

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
            LatLng(12.9716, 77.5946), 12f))

        mMap.setOnMarkerClickListener {
            val s = it.tag as Station
            val intent = Intent(this, StationDetailActivity::class.java)
            intent.putExtra("name", s.name)
            intent.putExtra("info", s.info)
            startActivity(intent)
            true
        }
    }
}
