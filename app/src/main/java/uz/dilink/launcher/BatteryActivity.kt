package uz.dilink.launcher

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.TypedValue
import android.view.Gravity
import android.widget.*

/**
 * TAJRIBA bo'limi — mashina batareyasi va holati.
 *
 * MUHIM: bu ekran faqat MA'LUMOT O'QIydi, mashinaga hech qanday buyruq YUBORMAYDI.
 * BYD batareya ma'lumotlarini oddiy ilovalarga ochiq bermaydi, shuning uchun
 * quyidagi usullar sizning DiLink versiyangizda ishlamasligi mumkin. Ishlamasa,
 * ekran buni ochiq aytadi — hech narsa buzilmaydi.
 */
class BatteryActivity : Activity() {

    private fun dp(v: Int) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(32), dp(24), dp(32), dp(24))
            setBackgroundColor(Color.parseColor("#0E1116"))
        }

        root.addView(TextView(this).apply {
            text = "Batareya va holat (tajriba)"
            textSize = 30f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, dp(16))
        })

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
            background = GradientDrawable().apply {
                cornerRadius = dp(20).toFloat()
                setColor(Color.parseColor("#1B2430"))
            }
        }
        card.addView(makeRow("Zaryad (SOC)", readSoc()))
        card.addView(makeRow("Holati", readStatus()))
        card.addView(makeRow("Kuchlanish", readVoltage()))
        card.addView(makeRow("Harorat", readTemp()))
        root.addView(card)

        root.addView(TextView(this).apply {
            text = "\nEslatma: bu qiymatlar ekran blokining ichki batareyasiniki " +
                "bo'lishi mumkin, mashinaning yuqori kuchlanishli (HV) batareyasiniki emas. " +
                "BYD HV batareya ma'lumotlarini oddiy ilovalarga bermaydi.\n\n" +
                "Ishonchli o'qish uchun OBD-II (ELM327) adapteri kerak — buni keyingi " +
                "bosqichda qo'shamiz."
            textSize = 16f
            setTextColor(Color.parseColor("#9AA4B2"))
            setPadding(0, dp(16), 0, 0)
        })

        val back = Button(this).apply {
            text = "◀ Orqaga"
            textSize = 20f
            setOnClickListener { finish() }
        }
        root.addView(back)

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun makeRow(label: String, value: String): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(10), 0, dp(10))
            addView(TextView(this@BatteryActivity).apply {
                text = label
                textSize = 20f
                setTextColor(Color.parseColor("#9AA4B2"))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(TextView(this@BatteryActivity).apply {
                text = value
                textSize = 20f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
            })
        }

    /** Android standart BatteryManager — har doim biror narsa qaytaradi. */
    private fun readSoc(): String = try {
        val bm = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        if (pct in 0..100) "$pct%" else "yo'q"
    } catch (e: Exception) { "o'qib bo'lmadi" }

    private fun batteryIntent() =
        registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

    private fun readStatus(): String = try {
        val s = batteryIntent()?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        when (s) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "zaryadlanmoqda"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "sarflanmoqda"
            BatteryManager.BATTERY_STATUS_FULL -> "to'la"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "zaryadlanmayapti"
            else -> "noma'lum"
        }
    } catch (e: Exception) { "o'qib bo'lmadi" }

    private fun readVoltage(): String = try {
        val mv = batteryIntent()?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        if (mv > 0) String.format("%.2f V", mv / 1000.0) else "yo'q"
    } catch (e: Exception) { "o'qib bo'lmadi" }

    private fun readTemp(): String = try {
        val t = batteryIntent()?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        if (t > 0) String.format("%.1f °C", t / 10.0) else "yo'q"
    } catch (e: Exception) { "o'qib bo'lmadi" }
}
