package com.example.stepcounter

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

class MainActivity : Activity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private lateinit var store: StepStore
    private lateinit var stepsText: TextView
    private lateinit var statusText: TextView

    private var stepSensor: Sensor? = null
    private var lastTotal = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        stepsText = findViewById(R.id.stepsText)
        statusText = findViewById(R.id.statusText)
        store = StepStore(this)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        findViewById<Button>(R.id.resetButton).setOnClickListener {
            store.reset(lastTotal)
            stepsText.text = "0"
        }

        if (stepSensor == null) {
            statusText.text = "Tu dispositivo no tiene contador de pasos."
        } else if (!hasPermission()) {
            requestPermissions(arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), REQUEST_CODE)
        }
    }

    private fun hasPermission(): Boolean =
        Build.VERSION.SDK_INT < 29 ||
            checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) ==
            PackageManager.PERMISSION_GRANTED

    override fun onResume() {
        super.onResume()
        startListening()
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    private fun startListening() {
        val sensor = stepSensor ?: return
        if (hasPermission()) {
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
            statusText.text = "Camina con el teléfono para contar pasos."
        } else {
            statusText.text = "Se necesita el permiso de actividad física."
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE) startListening()
    }

    override fun onSensorChanged(event: SensorEvent) {
        lastTotal = event.values[0].toInt()
        stepsText.text = store.stepsToday(lastTotal).toString()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private companion object {
        const val REQUEST_CODE = 1
    }
}
