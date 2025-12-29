package com.infostack.evapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class BookingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        findViewById<Button>(R.id.btnConfirm).setOnClickListener {

            saveBooking("EV Charging Station")

            Toast.makeText(this, "Booking Confirmed ✔️", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun saveBooking(stationName: String) {
        val prefs = getSharedPreferences("booking_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()

        val time = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date())

        val oldData = prefs.getString("history", "") ?: ""
        val newEntry = "$stationName|$time|Confirmed\n"

        editor.putString("history", oldData + newEntry)
        editor.apply()

        startActivity(Intent(this, BookingHistoryActivity::class.java))

    }
}
