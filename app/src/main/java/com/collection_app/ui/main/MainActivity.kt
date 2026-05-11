package com.collection_app.ui.main

import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.collection_app.R
import com.collection_app.databinding.ActivityMainBinding

private const val PREF_MOSTRAR_JMC_COBROS = "mostrar_jmc_cobros"

/**
 * Activity principal que aloja el BottomNavigationView y el NavHostFragment.
 * Se accede después de un login exitoso.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var prefs: SharedPreferences

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == PREF_MOSTRAR_JMC_COBROS) {
            updateJMCCobrosVisibility()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        setupNavigation()
        updateJMCCobrosVisibility()
    }

    override fun onResume() {
        super.onResume()
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
    }

    override fun onPause() {
        super.onPause()
        prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)
    }

    private fun updateJMCCobrosVisibility() {
        val show = prefs.getBoolean(PREF_MOSTRAR_JMC_COBROS, false)
        binding.bottomNavigation.menu.findItem(R.id.nav_jmc_cobros)?.isVisible = show
    }
}
