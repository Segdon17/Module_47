package com.example.module_47

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import kotlin.random.Random

class RandomNumberService : Service() {

    private val binder = RandomBinder()
    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false
    private var currentNumber = 0
    private var listener: OnNumberGeneratedListener? = null

    interface OnNumberGeneratedListener {
        fun onNumberGenerated(number: Int)
    }

    inner class RandomBinder : Binder() {
        fun getService(): RandomNumberService = this@RandomNumberService
    }

    private val generateRunnable = object : Runnable {
        override fun run() {
            if (isRunning) {
                currentNumber = Random.nextInt(0, 101) // 0..100 inclusive
                listener?.onNumberGenerated(currentNumber)
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        handler.post(generateRunnable)
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onDestroy() {
        isRunning = false
        handler.removeCallbacks(generateRunnable)
        super.onDestroy()
    }

    fun setListener(listener: OnNumberGeneratedListener) {
        this.listener = listener
        // Enviar el valor actual inmediatamente si ya existe
        listener.onNumberGenerated(currentNumber)
    }

    fun removeListener() {
        this.listener = null
    }
}