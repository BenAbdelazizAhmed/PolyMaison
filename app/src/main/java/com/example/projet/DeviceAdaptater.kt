package com.example.projet

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.example.polyhome.Device

class DeviceAdapter(val context: Context, val list: List<Device>, val onCmd: (Device, String) -> Unit) : BaseAdapter() {
    override fun getCount() = list.size
    override fun getItem(p0: Int) = list[p0]
    override fun getItemId(p0: Int) = p0.toLong()
    override fun getView(pos: Int, view: View?, parent: ViewGroup?): View {
        val v = view ?: LayoutInflater.from(context).inflate(R.layout.item_device, parent, false)
        val d = list[pos]
        v.findViewById<TextView>(R.id.textDeviceName).text = d.id
        v.findViewById<TextView>(R.id.textDeviceType).text = d.type
        val state = if (d.power != null) "Puissance: ${d.power}%" else if (d.opening != null) "Ouverture: ${d.opening}%" else ""
        v.findViewById<TextView>(R.id.textDeviceState).text = state

        val layout = v.findViewById<LinearLayout>(R.id.layoutCommands)
        layout.removeAllViews()
        d.availableCommands.forEach { cmd ->
            val b = Button(context)
            b.text = cmd
            b.setOnClickListener { onCmd(d, cmd) }
            layout.addView(b)
        }
        return v
    }}