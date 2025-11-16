package com.roxana.appmovil.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Text
import com.google.android.gms.wearable.*
import kotlin.random.Random

class MainActivity : ComponentActivity(), MessageClient.OnMessageReceivedListener {

    private lateinit var dataClient: DataClient
    private lateinit var messageClient: MessageClient

    private var currentHeartRate = mutableStateOf(72)
    private var buttonText = mutableStateOf("Enviar")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar clientes de Wearable
        dataClient = Wearable.getDataClient(this)
        messageClient = Wearable.getMessageClient(this)

        // Simular cambios de frecuencia cardíaca
        simulateHeartRate()

        setContent {
            WearApp(
                heartRate = currentHeartRate.value,
                buttonText = buttonText.value,
                onSendClick = { sendHeartRateToPhone() }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        messageClient.addListener(this)
    }

    override fun onPause() {
        super.onPause()
        messageClient.removeListener(this)
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path == "/request_data") {
            sendHeartRateToPhone()
        }
    }

    private fun simulateHeartRate() {
        android.os.Handler(mainLooper).postDelayed(object : Runnable {
            override fun run() {
                currentHeartRate.value = Random.nextInt(60, 100)
                android.os.Handler(mainLooper).postDelayed(this, 2000)
            }
        }, 2000)
    }

    private fun sendHeartRateToPhone() {
        val putDataReq = PutDataMapRequest.create("/heart_rate").apply {
            dataMap.putInt("value", currentHeartRate.value)
            dataMap.putLong("timestamp", System.currentTimeMillis())
        }

        val putDataTask = dataClient.putDataItem(putDataReq.asPutDataRequest())
        putDataTask.addOnSuccessListener {
            buttonText.value = "✓ Enviado"
            android.os.Handler(mainLooper).postDelayed({
                buttonText.value = "Enviar"
            }, 1500)
        }
    }
}

@Composable
fun WearApp(
    heartRate: Int,
    buttonText: String,
    onSendClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            // Emoji Corazón
            Text(
                text = "❤️",
                fontSize = 32.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Valor BPM
            Text(
                text = heartRate.toString(),
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF5252)
            )

            // Texto BPM
            Text(
                text = "BPM",
                fontSize = 16.sp,
                color = Color(0xFFAAAAAA),
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
            )

            // Botón Enviar
            Button(
                onClick = onSendClick,
                modifier = Modifier
                    .width(120.dp)
                    .height(48.dp)
            ) {
                Text(
                    text = buttonText,
                    fontSize = 14.sp
                )
            }
        }
    }
}
