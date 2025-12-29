package com.infostack.evapp

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class BookingHistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_history)

        val listView = findViewById<ListView>(R.id.listHistory)

        val prefs = getSharedPreferences("booking_prefs", Context.MODE_PRIVATE)
        val data = prefs.getString("history", "") ?: ""

        val bookings = data.split("\n")
            .filter { it.isNotBlank() }
            .map {
                val parts = it.split("|")
                "🔌 ${parts[0]}\n📅 ${parts[1]}\n✅ ${parts[2]}"
            }

        listView.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            bookings
        )
    }
}
