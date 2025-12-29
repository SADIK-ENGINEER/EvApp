package com.infostack.evapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class StationDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_station_detail)

        val name = intent.getStringExtra("name")
        val address = intent.getStringExtra("address")
        val type = intent.getStringExtra("type")
        val price = intent.getStringExtra("price")

        findViewById<TextView>(R.id.txtName).text = name
        findViewById<TextView>(R.id.txtAddress).text = address
        findViewById<TextView>(R.id.txtType).text = type
        findViewById<TextView>(R.id.txtPrice).text = price

        findViewById<Button>(R.id.btnBookNow).setOnClickListener {
            startActivity(Intent(this, BookingActivity::class.java))
        }
    }
}
