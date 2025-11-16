package com.roxana.appmovil

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.wearable.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity(), DataClient.OnDataChangedListener {

    private lateinit var tvConnectionStatus: TextView
    private lateinit var tvSensorValue: TextView
    private lateinit var tvTimestamp: TextView
    private lateinit var btnRequestData: Button

    private lateinit var dataClient: DataClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar vistas
        tvConnectionStatus = findViewById(R.id.tvConnectionStatus)
        tvSensorValue = findViewById(R.id.tvSensorValue)
        tvTimestamp = findViewById(R.id.tvTimestamp)
        btnRequestData = findViewById(R.id.btnRequestData)

        // Inicializar cliente de datos
        dataClient = Wearable.getDataClient(this)

        // Configurar botón
        btnRequestData.setOnClickListener {
            sendMessageToWear()
        }

        // Verificar conexión
        checkWearableConnection()
    }

    override fun onResume() {
        super.onResume()
        dataClient.addListener(this)
    }

    override fun onPause() {
        super.onPause()
        dataClient.removeListener(this)
    }

    // Este método recibe datos del reloj
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        for (event in dataEvents) {
            if (event.type == DataEvent.TYPE_CHANGED) {
                val item = event.dataItem
                if (item.uri.path == "/heart_rate") {
                    val dataMap = DataMapItem.fromDataItem(item).dataMap
                    val heartRate = dataMap.getInt("value")
                    val timestamp = dataMap.getLong("timestamp")

                    runOnUiThread {
                        updateUI(heartRate, timestamp)
                    }
                }
            }
        }
    }

    private fun updateUI(heartRate: Int, timestamp: Long) {
        tvSensorValue.text = "$heartRate BPM"

        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val time = sdf.format(Date(timestamp))
        tvTimestamp.text = "Última actualización: $time"
    }

    private fun checkWearableConnection() {
        val nodeClient = Wearable.getNodeClient(this)
        nodeClient.connectedNodes.addOnSuccessListener { nodes ->
            if (nodes.isNotEmpty()) {
                tvConnectionStatus.text = "🟢 Conectado al reloj"
            } else {
                tvConnectionStatus.text = "🔴 Reloj no detectado"
            }
        }
    }

    private fun sendMessageToWear() {
        val nodeClient = Wearable.getNodeClient(this)
        nodeClient.connectedNodes.addOnSuccessListener { nodes ->
            for (node in nodes) {
                val messageClient = Wearable.getMessageClient(this)
                messageClient.sendMessage(node.id, "/request_data", ByteArray(0))
                    .addOnSuccessListener {
                        tvConnectionStatus.text = "🟢 Solicitud enviada"
                    }
            }
        }
    }
}
