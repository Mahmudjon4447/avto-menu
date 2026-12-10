package uz.dilink.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.*

/**
 * Avto Menyu — BYD DiLink uchun oddiy o'zbekcha bosh ekran.
 * Katta tugmalar: bir bosishda YouTube, Yandex Navigator, Yandex Music va boshqalar ochiladi.
 */
class MainActivity : Activity() {

    /** Plitka: nomi, rangi va ochiladigan paket nomlari (birinchi topilgani ochiladi). */
    private data class Tile(
        val title: String,
        val color: String,
        val packages: List<String> = emptyList(),
        val action: (() -> Unit)? = null
    )

    private val tiles by lazy {
        listOf(
            Tile("YouTube", "#C4302B", listOf("com.google.android.youtube", "com.google.android.youtube.tv")),
            Tile("Yandex Navigator", "#E5A50A", listOf("ru.yandex.yandexnavi")),
            Tile("Yandex Music", "#6C3BD1", listOf("ru.yandex.music")),
            Tile("Yandex Xaritalar", "#1E88E5", listOf("ru.yandex.yandexmaps")),
            Tile("Alisa (Yandex)", "#7B1FA2", listOf("ru.yandex.searchplugin", "com.yandex.browser")),
            Tile("Batareya (tajriba)", "#00796B", action = {
                safeStart(Intent(this, BatteryActivity::class.java))
            }),
            Tile("Barcha ilovalar", "#2E7D32", action = { showAllApps() }),
            Tile("Sozlamalar", "#455A64", action = { safeStart(Intent(Settings.ACTION_SETTINGS)) }),
        )
    }

    private fun dp(v: Int) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(32), dp(24), dp(32), dp(24))
        }

        // Yuqori qism: soat va sana
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(TextClock(this).apply {
            format24Hour = "HH:mm"
            format12Hour = "HH:mm"
            textSize = 56f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        })
        header.addView(TextClock(this).apply {
            format24Hour = "EEEE, d MMMM"
            format12Hour = "EEEE, d MMMM"
            textSize = 22f
            setTextColor(Color.parseColor("#9AA4B2"))
            setPadding(dp(24), 0, 0, 0)
        })
        root.addView(header)

        // Plitkalar to'ri: 4 ustun
        val grid = GridLayout(this).apply {
            columnCount = 4
            setPadding(0, dp(24), 0, 0)
        }
        tiles.forEach { grid.addView(makeTile(it)) }
        root.addView(ScrollView(this).apply { addView(grid) })

        setContentView(root)
    }

    private fun makeTile(tile: Tile): View {
        val icon: Drawable? = tile.packages.firstNotNullOfOrNull { appIcon(it) }

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                cornerRadius = dp(20).toFloat()
                setColor(Color.parseColor(tile.color))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { onTileClick(tile) }
        }
        if (icon != null) {
            box.addView(ImageView(this).apply { setImageDrawable(icon) },
                LinearLayout.LayoutParams(dp(72), dp(72)))
        }
        box.addView(TextView(this).apply {
            text = tile.title
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(12), dp(8), 0)
        })

        val lp = GridLayout.LayoutParams(
            GridLayout.spec(GridLayout.UNDEFINED, 1f),
            GridLayout.spec(GridLayout.UNDEFINED, 1f)
        ).apply {
            width = 0
            height = dp(190)
            setMargins(dp(10), dp(10), dp(10), dp(10))
        }
        box.layoutParams = lp
        return box
    }

    private fun onTileClick(tile: Tile) {
        tile.action?.let { it(); return }
        for (pkg in tile.packages) {
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                safeStart(intent)
                return
            }
        }
        Toast.makeText(this, "${tile.title} o'rnatilmagan. Avval APK'ni o'rnating.", Toast.LENGTH_LONG).show()
    }

    private fun appIcon(pkg: String): Drawable? = try {
        packageManager.getApplicationIcon(pkg)
    } catch (e: PackageManager.NameNotFoundException) {
        null
    }

    /** O'rnatilgan barcha ilovalar ro'yxati (alifbo tartibida). */
    private fun showAllApps() {
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(main, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        val labels = apps.map { it.loadLabel(packageManager).toString() }.toTypedArray()

        AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog)
            .setTitle("Barcha ilovalar")
            .setItems(labels) { _, i ->
                val info = apps[i].activityInfo
                safeStart(Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setClassName(info.packageName, info.name)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            .setNegativeButton("Yopish", null)
            .show()
    }

    private fun safeStart(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Ochib bo'lmadi: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
