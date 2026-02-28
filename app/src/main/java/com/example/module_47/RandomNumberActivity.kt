package com.example.module_47

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.module_47.ui.theme.Module_47Theme

class RandomNumberActivity : ComponentActivity() {

    private var randomService: RandomNumberService? = null
    private var isServiceBound = false
    private var currentNumber by mutableStateOf(0)

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as RandomNumberService.RandomBinder
            randomService = binder.getService()
            isServiceBound = true

            // Configurar listener para recibir actualizaciones
            randomService?.setListener(object : RandomNumberService.OnNumberGeneratedListener {
                override fun onNumberGenerated(number: Int) {
                    currentNumber = number
                }
            })
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isServiceBound = false
            randomService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Module_47Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RandomNumberScreen(
                        currentNumber = currentNumber,
                        isConnected = isServiceBound,
                        onConnect = { bindToService() },
                        onDisconnect = { unbindFromService() }
                    )
                }
            }
        }
    }

    private fun bindToService() {
        val intent = Intent(this, RandomNumberService::class.java)
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        Toast.makeText(this, "Connecting...", Toast.LENGTH_SHORT).show()
    }

    private fun unbindFromService() {
        if (isServiceBound) {
            randomService?.removeListener()
            unbindService(serviceConnection)
            isServiceBound = false
            currentNumber = 0
            Toast.makeText(this, "Disconnected", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        if (isServiceBound) {
            unbindService(serviceConnection)
        }
        super.onDestroy()
    }
}

@Composable
fun RandomNumberScreen(
    currentNumber: Int,
    isConnected: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Task 7 - Random Number",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Text(
            text = "$currentNumber",
            fontSize = 100.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            text = if (isConnected) "Connected" else "Disconnected",
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = onConnect,
                enabled = !isConnected,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text(text = "Connect", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = onDisconnect,
                enabled = isConnected,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text(text = "Disconnect", fontSize = 18.sp)
            }
        }
    }
}