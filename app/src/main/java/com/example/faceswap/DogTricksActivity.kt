package com.example.faceswap

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity

class DogTricksActivity : AppCompatActivity() {

    private lateinit var dogView: DogTricksView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dog_tricks)
        supportActionBar?.apply {
            title = "Dog Tricks!"
            setDisplayHomeAsUpEnabled(true)
        }
        dogView = findViewById(R.id.dogTricksView)
        dogView.startAnimation()
    }

    override fun onPause() {
        super.onPause()
        dogView.stopAnimation()
    }

    override fun onResume() {
        super.onResume()
        dogView.startAnimation()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }
}
