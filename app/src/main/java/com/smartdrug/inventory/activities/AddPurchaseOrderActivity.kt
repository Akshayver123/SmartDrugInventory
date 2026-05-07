package com.smartdrug.inventory.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.smartdrug.inventory.databinding.ActivityAddPurchaseOrderBinding

class AddPurchaseOrderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPurchaseOrderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddPurchaseOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "Add Purchase Order"
        }
    }
}
