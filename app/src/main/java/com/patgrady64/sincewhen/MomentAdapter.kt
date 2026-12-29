package com.patgrady64.sincewhen

import android.graphics.Color
import android.view.*
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.patgrady64.sincewhen.theme.ThemeManager
import java.time.Period
import java.time.ZoneId

class MomentAdapter(
    private val moments: MutableList<Moment>,
    private val onStartDrag: (RecyclerView.ViewHolder) -> Unit
) : RecyclerView.Adapter<MomentAdapter.MomentViewHolder>() {

    init {
        setHasStableIds(true)
    }

    class MomentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardView: MaterialCardView = view as MaterialCardView
        val txtTitle: TextView = view.findViewById(R.id.txtTitle)
        val txtDuration: TextView = view.findViewById(R.id.txtDuration)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val dragHandle: ImageView = view.findViewById(R.id.imgDragHandle)

    }

    override fun getItemId(position: Int): Long {
        return moments[position].id.hashCode().toLong()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MomentViewHolder {
        // ✅ Inflates item_moment layout explicitly for your app list view
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_moment, parent, false)
        return MomentViewHolder(view)


    }
    @Suppress("ClickableViewAccessibility")
    override fun onBindViewHolder(holder: MomentViewHolder, position: Int) {
        val moment = moments[position]
        val theme = ThemeManager.getTheme(holder.itemView.context)

        holder.txtTitle.text = moment.title

        val zone = ZoneId.systemDefault()
        val now = System.currentTimeMillis()
        val daysBetween = MomentDates.daysUntil(now, moment.timestamp, zone)

        val (bg, durationText) = when {
            daysBetween == 0L -> {
                theme.success to "Today"
            }
            daysBetween > 0L -> {
                theme.warning to "Countdown: ${getCountdownString(moment.timestamp - now)}"
            }
            else -> {
                val elapsed = MomentDates.elapsed(moment.timestamp, now, zone)
                theme.info to "For ${getPastRelativeString(elapsed, -daysBetween)}"
            }
        }

        holder.cardView.setCardBackgroundColor(bg)
        holder.cardView.strokeColor = theme.cardStroke

        val textColor = getReadableTextColor(bg)
        holder.txtTitle.setTextColor(textColor)
        holder.txtDuration.setTextColor(textColor)

        holder.txtDuration.text = durationText

        holder.btnEdit.setOnClickListener {
            (holder.itemView.context as? MainActivity)?.showMomentDialog(moment)
        }

        holder.dragHandle.setOnLongClickListener {
            onStartDrag(holder)
            true
        }
    }

    override fun getItemCount(): Int {
        return moments.size
    }

    private fun getPastRelativeString(period: Period, totalDays: Long): String {
        val years = period.years
        val months = period.months
        val days = period.days

        val parts = mutableListOf<String>()
        if (years > 0) parts.add("${years}y")
        if (months > 0) parts.add("${months}m")
        if (days > 0) parts.add("${days}d")

        val brokenDownTime = if (parts.isEmpty()) "0d" else parts.joinToString(" ")

        val unit = if (totalDays == 1L) "day" else "days"
        return "$brokenDownTime\n($totalDays $unit)"
    }

    // Standard countdown string formatting
    private fun getCountdownString(diff: Long): String {
        val totalDays = diff / (1000 * 60 * 60 * 24)
        val hours = (diff / (1000 * 60 * 60)) % 24
        val minutes = (diff / (1000 * 60)) % 60
        val seconds = (diff / 1000) % 60

        return "${totalDays}d ${hours}h ${minutes}m ${seconds}s"
    }

    fun getReadableTextColor(background: Int): Int {
        val darkness =
            1 - (0.299 * Color.red(background) +
                    0.587 * Color.green(background) +
                    0.114 * Color.blue(background)) / 255

        return if (darkness > 0.5) Color.WHITE else Color.BLACK
    }
}