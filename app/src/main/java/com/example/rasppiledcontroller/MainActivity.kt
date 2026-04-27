package com.example.rasppiledcontroller

import HardwareController
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var hardware: HardwareController
    private lateinit var txtStatus: TextView
    private var isRunning = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtStatus = findViewById(R.id.txtStatus)
        hardware = HardwareController()


        thread(start = true) { //Faz com que o loop de leitura do botão rode em paralelo para não travar a aplicação
            while (isRunning) {
                val pressed = hardware.isButtonPressed() //Checa o estado do botão

                hardware.setLed(pressed) //avisa sobre o estado do botão para o LED

                runOnUiThread {  //Conecta essa Thread que roda em background com a principal, atualizando a UI
                    updateUI(pressed)
                }

                Thread.sleep(50) // Ciclo de leitura de 50ms
            }
        }
    }

    private fun updateUI(isPressed: Boolean) {
        if (isPressed) {
            txtStatus.text = "BOTÃO: PRESSIONADO\nLED: ACESO"
            txtStatus.setTextColor(ContextCompat.getColor(this, R.color.bright_red))
        } else {
            txtStatus.text = "BOTÃO: SOLTO \nLED: APAGADO"
            txtStatus.setTextColor(ContextCompat.getColor(this, R.color.dull_red))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false // Para a thread ao fechar o app
    }
}