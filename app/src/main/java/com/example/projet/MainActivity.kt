package com.example.projet

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.example.polyhome.Api
import com.example.polyhome.PreferencesManager
import android.view.LayoutInflater
import android.view.View
import com.example.polyhome.DevicesResponse
import com.example.polyhome.CommandRequest
import android.view.ViewGroup
import com.example.polyhome.Device
import com.example.polyhome.House
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val api = Api()
    private lateinit var prefs: PreferencesManager
    private val devices = ArrayList<Device>()
    private lateinit var adapter: DeviceAdapter
    private var houses = listOf<House>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Check if user is logged in, if not, redirect to LoginActivity
        prefs = PreferencesManager(this)
        if (prefs.getUserToken() == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        val listView = findViewById<ListView>(R.id.listDevices)
        adapter = DeviceAdapter(this, devices) { device, cmd -> sendCommand(device, cmd) }
        listView.adapter = adapter

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            prefs.clearAllData()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        loadHouses()
    }

    private fun loadHouses() {
        val token = prefs.getUserToken() ?: return
        api.get<List<House>>("${api.baseUrl}/houses", { code, result ->
            runOnUiThread {
                if (code == 200 && result != null) {
                    houses = result
                    setupHouseSpinner()
                } else {
                    Toast.makeText(this, "Erreur lors du chargement des maisons: $code", Toast.LENGTH_SHORT).show()
                }
            }
        }, token)
    }

    private fun setupHouseSpinner() {
        val spinner = findViewById<Spinner>(R.id.spinnerHouses)
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, houses.map { "Maison #${it.houseId}" })
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapterSpinner

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                prefs.saveCurrentHouseId(houses[pos].houseId)
                loadDevices()
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        // Select the previously saved house if available
        val currentHouseId = prefs.getCurrentHouseId()
        val selectedHouseIndex = houses.indexOfFirst { it.houseId == currentHouseId }
        if (selectedHouseIndex != -1) {
            spinner.setSelection(selectedHouseIndex)
        } else if (houses.isNotEmpty()) {
            // If no saved house or saved house not found, select the first one
            prefs.saveCurrentHouseId(houses[0].houseId)
            loadDevices()
        }
    }

    // Rendue interne pour permettre l'accès depuis la fonction inline api.post
    internal fun loadDevices() {
        val token = prefs.getUserToken() ?: return
        val houseId = prefs.getCurrentHouseId()
        if (houseId == -1) { // No house selected
            devices.clear()
            adapter.notifyDataSetChanged()
            return
        }
        api.get<DevicesResponse>("${api.baseUrl}/houses/$houseId/devices", { code, result ->
            runOnUiThread {
                if (code == 200 && result != null) {
                    devices.clear()
                    devices.addAll(result.devices)
                    adapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(this, "Erreur lors du chargement des appareils: $code", Toast.LENGTH_SHORT).show()
                }
            }
        }, token)
    }

    private fun sendCommand(device: Device, command: String) {
        val token = prefs.getUserToken() ?: return
        val houseId = prefs.getCurrentHouseId()
        val cmd = CommandRequest(command)
        api.post<CommandRequest>("${api.baseUrl}/houses/$houseId/devices/${device.id}/command", cmd, { code ->
            runOnUiThread {
                if (code == 200) {
                    Toast.makeText(this, "Commande envoyée", Toast.LENGTH_SHORT).show()
                    loadDevices()
                } else {
                    Toast.makeText(this, "Erreur lors de l\"envoi de la commande: $code", Toast.LENGTH_SHORT).show()
                }
            }
        }, token)
    }}