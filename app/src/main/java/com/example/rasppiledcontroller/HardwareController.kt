import android.util.Log
import java.io.DataOutputStream
import java.io.File

class HardwareController {
    private val LOGSTAG = "RPiHardware" //Facilita o encontro dos logs
    private val PATH_LED = "sys/class/gpio/gpio18/value" // Path GPIO 18 - Pino 12 - Conectado ao LED
    private val PATH_BTN = "sys/class/gpio/gpio23/value" // Path GPIO 23 - Pino 16 - Conectado ao Botão

    init {
        hardwareSetup() // Responsáveis por ativar os pinos GPIO (do raspberry) utilizados
    }

    private fun hardwareSetup(){
        try{
            val superUser = Runtime.getRuntime().exec("su") //Cria o super usuário
            val dos = DataOutputStream(superUser.outputStream) //Meio para enviar os inputs para o terminal root

            // Cria a conexão com os GPIO (Linux trata os pinos como arquivos) e define a direção dos fluxos elétricos
            dos.writeBytes("echo 18 > /sys/class/gpio/export\n") //Pino 12
            dos.writeBytes("echo 23 > /sys/class/gpio/export\n") // Pino 16
            dos.writeBytes("echo out > /sys/class/gpio/gpio18/direction\n") //envia fluxo
            dos.writeBytes("echo in > /sys/class/gpio/gpio23/direction\n") // recebe fluxo

            // Concedem permição de leitura e escrita para os GPIOs
            dos.writeBytes("chmod 666 /sys/class/gpio/gpio18/value\n")
            dos.writeBytes("chmod 666 /sys/class/gpio/gpio23/value\n")

            //Encerram o terminal do SuperUsuário
            dos.writeBytes("exit\n")
            dos.flush()
            superUser.waitFor()

            Log.d(LOGSTAG, "Hardware configurado com o Root")
        } catch (e: Exception) {
            Log.e(LOGSTAG, "Falha no Setup via Root ", e)
        }
    }

    fun setLed(on: Boolean) { //Responsável pelo controle do envio do fluxo elétrico para o LED
        try {
            File(PATH_LED).writeText(if (on) "1" else "0") //Controle feito a partir de escrita em um arquivo
        } catch (e: Exception) {
            Log.e(LOGSTAG, "Erro durante a escrita no LED: ${e.message}")
        }
    }

    fun isButtonPressed(): Boolean { //Responsável por ler o estado atual do botão
        return try {
            File(PATH_BTN).readText().trim() == "1" //Controle feito através da leitura do PIN
        } catch (e: Exception) {
            false
        }
    }
}