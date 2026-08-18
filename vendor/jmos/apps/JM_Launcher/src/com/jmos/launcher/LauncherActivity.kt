package com.jmos.launcher

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.AnimationUtils
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * JM OS Launcher — Premium Home Screen with Swipe-Up App Drawer.
 *
 * Features:
 * - Edge-to-edge immersive display with transparent system bars
 * - Live clock + date + weather widget
 * - Glassmorphic search bar and dock
 * - 5-icon pinned dock
 * - Swipe-up app drawer with real-time search filtering
 * - Spring-touch physics animations throughout
 */
class LauncherActivity : Activity() {

    // ── Views: Home Screen ──
    private lateinit var homeContent: View
    private lateinit var clockText: TextView
    private lateinit var dateText: TextView
    private lateinit var weatherText: TextView
    private lateinit var homeSearchContainer: View
    private lateinit var launcherDock: LinearLayout
    private lateinit var drawerHandle: View

    // ── Views: App Drawer ──
    private lateinit var drawerScrim: View
    private lateinit var drawerContainer: View
    private lateinit var drawerSearchInput: EditText
    private lateinit var drawerRecyclerView: RecyclerView

    // ── Data ──
    private var allApps: MutableList<AppInfo> = mutableListOf()
    private lateinit var drawerAdapter: AppAdapter

    // ── Clock ──
    private val handler = Handler(Looper.getMainLooper())
    private val clockUpdater = object : Runnable {
        override fun run() {
            updateClock()
            handler.postDelayed(this, 1000)
        }
    }

    // ── Gesture detection for swipe-up ──
    private lateinit var gestureDetector: GestureDetector

    // ── App install/uninstall receiver ──
    private val appChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshApps()
        }
    }

    // ══════════════════════════════════════════════════
    //  LIFECYCLE
    // ══════════════════════════════════════════════════

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge-to-edge immersive: transparent system bars, draw behind them
        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )

        setContentView(R.layout.activity_launcher)

        bindViews()
        applyWindowInsets()
        setupClock()
        setupGestures()
        setupSearchBar()
        setupDrawerSearch()

        // Load apps and populate dock + drawer
        refreshApps()

        // Listen for app installs/uninstalls
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        registerReceiver(appChangeReceiver, filter)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(clockUpdater)
        try {
            unregisterReceiver(appChangeReceiver)
        } catch (_: Exception) { }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (isDrawerOpen()) {
            closeDrawer()
        }
        // Do nothing when on home screen — we ARE the home
    }

    // ══════════════════════════════════════════════════
    //  VIEW BINDING
    // ══════════════════════════════════════════════════

    private fun bindViews() {
        // Home screen
        homeContent = findViewById(R.id.home_content)
        clockText = findViewById(R.id.clock_text)
        dateText = findViewById(R.id.date_text)
        weatherText = findViewById(R.id.weather_text)
        homeSearchContainer = findViewById(R.id.home_search_container)
        launcherDock = findViewById(R.id.launcher_dock)
        drawerHandle = findViewById(R.id.drawer_handle)

        // App drawer
        drawerScrim = findViewById(R.id.drawer_scrim)
        drawerContainer = findViewById(R.id.app_drawer_container)
        drawerSearchInput = findViewById(R.id.drawer_search_input)
        drawerRecyclerView = findViewById(R.id.drawer_apps_recycler_view)
    }

    // ══════════════════════════════════════════════════
    //  EDGE-TO-EDGE INSETS
    // ══════════════════════════════════════════════════

    private fun applyWindowInsets() {
        val root = findViewById<View>(R.id.launcher_root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Apply top padding to status bar spacer
            findViewById<View>(R.id.status_bar_spacer).layoutParams.height = systemBars.top

            // Apply bottom padding to nav bar spacer
            findViewById<View>(R.id.nav_bar_spacer).layoutParams.height = systemBars.bottom

            insets
        }
    }

    // ══════════════════════════════════════════════════
    //  CLOCK + DATE + WEATHER
    // ══════════════════════════════════════════════════

    private fun setupClock() {
        updateClock()
        handler.post(clockUpdater)
    }

    private fun updateClock() {
        val now = Date()
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())

        clockText.text = timeFmt.format(now)
        dateText.text = dateFmt.format(now).uppercase(Locale.getDefault())
        // Weather remains as static placeholder for now
    }

    // ══════════════════════════════════════════════════
    //  SEARCH BAR (HOME)
    // ══════════════════════════════════════════════════

    private fun setupSearchBar() {
        homeSearchContainer.setOnClickListener {
            openDrawer()
            // Auto-focus the drawer search input
            drawerSearchInput.postDelayed({
                drawerSearchInput.requestFocus()
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(drawerSearchInput, InputMethodManager.SHOW_IMPLICIT)
            }, 400)
        }
    }

    // ══════════════════════════════════════════════════
    //  GESTURE DETECTION (SWIPE UP/DOWN)
    // ══════════════════════════════════════════════════

    private fun setupGestures() {
        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            private val SWIPE_THRESHOLD = 100
            private val SWIPE_VELOCITY_THRESHOLD = 100

            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                val diffY = (e1?.y ?: 0f) - e2.y
                if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffY > 0) {
                        // Swipe UP → open drawer
                        openDrawer()
                        return true
                    }
                }
                return false
            }
        })

        // Attach gesture detector to the home content area
        homeContent.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false
        }

        // Also attach to the drawer handle for explicit swipe target
        drawerHandle.setOnClickListener { openDrawer() }

        // Close drawer on scrim tap
        drawerScrim.setOnClickListener { closeDrawer() }
    }

    // ══════════════════════════════════════════════════
    //  APP DRAWER
    // ══════════════════════════════════════════════════

    private fun isDrawerOpen(): Boolean {
        return drawerContainer.visibility == View.VISIBLE
    }

    private fun openDrawer() {
        if (isDrawerOpen()) return

        drawerScrim.visibility = View.VISIBLE
        drawerScrim.animate()
            .alpha(1f)
            .setDuration(200)
            .start()

        drawerContainer.visibility = View.VISIBLE
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        drawerContainer.startAnimation(slideUp)

        // Reset search
        drawerSearchInput.setText("")
        drawerAdapter.filter("")
    }

    private fun closeDrawer() {
        if (!isDrawerOpen()) return

        // Hide keyboard
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(drawerSearchInput.windowToken, 0)

        // Animate scrim out
        drawerScrim.animate()
            .alpha(0f)
            .setDuration(250)
            .withEndAction {
                drawerScrim.visibility = View.GONE
            }
            .start()

        // Animate drawer out
        val slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down)
        drawerContainer.startAnimation(slideDown)
        handler.postDelayed({
            drawerContainer.visibility = View.GONE
        }, 280)
    }

    // ══════════════════════════════════════════════════
    //  DRAWER SEARCH FILTERING
    // ══════════════════════════════════════════════════

    private fun setupDrawerSearch() {
        drawerSearchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                drawerAdapter.filter(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    // ══════════════════════════════════════════════════
    //  APP LOADING + REFRESH
    // ══════════════════════════════════════════════════

    private fun refreshApps() {
        allApps = fetchInstalledApps().toMutableList()
        setupDrawerGrid()
        setupDock()
    }

    private fun setupDrawerGrid() {
        drawerAdapter = AppAdapter(allApps) { app ->
            app.intent?.let { startActivity(it) }
            closeDrawer()
        }
        drawerRecyclerView.layoutManager = GridLayoutManager(this, 4)
        drawerRecyclerView.adapter = drawerAdapter
    }

    private fun setupDock() {
        // Pick top 5 apps for the dock (alphabetical for now)
        val dockApps = allApps.take(5)
        launcherDock.removeAllViews()

        val inflater = LayoutInflater.from(this)
        for (app in dockApps) {
            val itemView = inflater.inflate(R.layout.item_dock_app, launcherDock, false)
            val iconView: ImageView = itemView.findViewById(R.id.dock_app_icon)

            iconView.setImageDrawable(app.icon)
            iconView.contentDescription = app.label

            // Spring-touch animation on dock icons
            itemView.setOnTouchListener { view, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        view.animate()
                            .scaleX(0.85f)
                            .scaleY(0.85f)
                            .setDuration(80)
                            .setInterpolator(OvershootInterpolator())
                            .start()
                    }
                    MotionEvent.ACTION_UP -> {
                        view.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(250)
                            .setInterpolator(OvershootInterpolator(2.5f))
                            .start()
                        app.intent?.let { startActivity(it) }
                    }
                    MotionEvent.ACTION_CANCEL -> {
                        view.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(250)
                            .setInterpolator(OvershootInterpolator(2.5f))
                            .start()
                    }
                }
                true
            }

            launcherDock.addView(itemView)
        }
    }

    // ══════════════════════════════════════════════════
    //  FETCH INSTALLED APPS
    // ══════════════════════════════════════════════════

    private fun fetchInstalledApps(): List<AppInfo> {
        val pm = packageManager
        val apps = mutableListOf<AppInfo>()

        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val availableActivities = pm.queryIntentActivities(intent, 0)
        for (ri in availableActivities) {
            val app = AppInfo(
                label = ri.loadLabel(pm),
                packageName = ri.activityInfo.packageName,
                icon = ri.activityInfo.loadIcon(pm),
                intent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    setClassName(
                        ri.activityInfo.applicationInfo.packageName,
                        ri.activityInfo.name
                    )
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                }
            )
            // Don't show ourselves in the drawer
            if (app.packageName != packageName) {
                apps.add(app)
            }
        }

        apps.sortBy { it.label.toString().lowercase(Locale.getDefault()) }
        return apps
    }
}
