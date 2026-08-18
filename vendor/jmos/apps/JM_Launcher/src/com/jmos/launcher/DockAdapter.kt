package com.jmos.launcher

import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

/**
 * Adapter for the glassmorphic dock bar.
 * Shows icon-only items (no label) with spring-touch animations.
 */
class DockAdapter(
    private val apps: List<AppInfo>,
    private val onItemClick: (AppInfo) -> Unit
) : RecyclerView.Adapter<DockAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dockIcon: ImageView = view.findViewById(R.id.dock_app_icon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dock_app, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val app = apps[position]
        holder.dockIcon.setImageDrawable(app.icon)
        holder.dockIcon.contentDescription = app.label

        // Spring-touch physics animation
        holder.itemView.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    view.animate()
                        .scaleX(0.88f)
                        .scaleY(0.88f)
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
                    onItemClick(app)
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
    }

    override fun getItemCount(): Int = apps.size
}
