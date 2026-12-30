package com.aurora.launcher

import android.content.pm.ResolveInfo
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.SoundEffectConstants
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AppAdapter(
    private val apps: List<ResolveInfo>,
    private val onAppFocused: (String) -> Unit,
    private val onAppClicked: (ResolveInfo, View) -> Unit,
    private val onAddAppClicked: () -> Unit,
    private val includeAddTile: Boolean = false
) : RecyclerView.Adapter<AppAdapter.AppVH>() {

    class AppVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgBanner: ImageView = itemView.findViewById(R.id.imgBanner)
        val appName: TextView = itemView.findViewById(R.id.tvAppName)
        val addApp: TextView = itemView.findViewById(R.id.tvAddApp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app_card, parent, false)
        return AppVH(view)
    }

    override fun onBindViewHolder(holder: AppVH, position: Int) {
        holder.itemView.background = cardBackground(holder.itemView)
        if (includeAddTile && position == apps.size) {
            holder.imgBanner.visibility = View.GONE
            holder.appName.visibility = View.GONE
            holder.addApp.visibility = View.VISIBLE
            holder.itemView.setOnFocusChangeListener { view, focused ->
                view.applyTvOSFocus(focused, 1.07f)
                if (focused) view.playSoundEffect(SoundEffectConstants.CLICK)
            }
            holder.itemView.setOnClickListener { onAddAppClicked() }
            return
        }

        val context = holder.itemView.context
        val pm = context.packageManager
        val info = apps[position]
        val preferences = context.getSharedPreferences("aurora_app_preferences", 0)
        val label = preferences.getString("name_${info.activityInfo.packageName}", null)
            ?: info.loadLabel(pm).toString()

        holder.addApp.visibility = View.GONE
        holder.imgBanner.visibility = View.VISIBLE
        holder.appName.visibility = View.VISIBLE
        holder.imgBanner.setImageDrawable(info.loadIcon(pm))
        holder.appName.text = label

        holder.itemView.setOnFocusChangeListener { view, hasFocus ->
            view.applyTvOSFocus(hasFocus, 1.07f)
            if (hasFocus) {
                view.playSoundEffect(SoundEffectConstants.CLICK)
                onAppFocused(label)
            }
        }
        holder.itemView.setOnClickListener { onAppClicked(info, holder.itemView) }
    }

    private fun cardBackground(view: View) = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(0x38FFFFFF, 0x18141418, 0x80141418.toInt())
    ).apply {
        cornerRadius = 20f * view.resources.displayMetrics.density
        setStroke(
            view.resources.displayMetrics.density.toInt().coerceAtLeast(1),
            0x55FFFFFF.toInt()
        )
    }

    override fun getItemCount(): Int = apps.size + if (includeAddTile) 1 else 0
}
