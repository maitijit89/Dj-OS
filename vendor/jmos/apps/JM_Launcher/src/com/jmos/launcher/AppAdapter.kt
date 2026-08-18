package com.jmos.launcher

import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

/**
 * Adapter for the app drawer grid.
 * Supports search filtering and spring-touch animations.
 */
class AppAdapter(
    private val fullList: List<AppInfo>,
    private val onItemClick: (AppInfo) -> Unit
) : RecyclerView.Adapter<AppAdapter.ViewHolder>() {

    private var filteredList: List<AppInfo> = fullList.toList()

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val appIcon: ImageView = view.findViewById(R.id.app_icon)
        val appName: TextView = view.findViewById(R.id.app_name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val app = filteredList[position]
        holder.appName.text = app.label
        holder.appIcon.setImageDrawable(app.icon)
        holder.appIcon.contentDescription = app.label

        // Staggered fade-in entrance animation
        holder.itemView.alpha = 0f
        holder.itemView.translationY = 30f
        holder.itemView.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(250)
            .setStartDelay((position % 8 * 30).toLong())
            .start()

        // Spring-touch physics scale animation
        holder.itemView.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    view.animate()
                        .scaleX(0.90f)
                        .scaleY(0.90f)
                        .setDuration(100)
                        .setInterpolator(OvershootInterpolator())
                        .start()
                }
                MotionEvent.ACTION_UP -> {
                    view.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(220)
                        .setInterpolator(OvershootInterpolator(2.0f))
                        .start()
                    onItemClick(app)
                }
                MotionEvent.ACTION_CANCEL -> {
                    view.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(220)
                        .setInterpolator(OvershootInterpolator(2.0f))
                        .start()
                }
            }
            true
        }
    }

    override fun getItemCount(): Int = filteredList.size

    /**
     * Filter the app list by a search query.
     * Empty query resets to the full list.
     */
    fun filter(query: String) {
        filteredList = if (query.isBlank()) {
            fullList.toList()
        } else {
            val lowerQuery = query.lowercase(Locale.getDefault())
            fullList.filter {
                it.label.toString().lowercase(Locale.getDefault()).contains(lowerQuery) ||
                it.packageName.lowercase(Locale.getDefault()).contains(lowerQuery)
            }
        }
        notifyDataSetChanged()
    }

    /**
     * Update the full backing list (e.g., when apps are installed/uninstalled).
     */
    fun updateApps(newApps: List<AppInfo>) {
        (fullList as? MutableList)?.let {
            it.clear()
            it.addAll(newApps)
        }
        filteredList = fullList.toList()
        notifyDataSetChanged()
    }
}
