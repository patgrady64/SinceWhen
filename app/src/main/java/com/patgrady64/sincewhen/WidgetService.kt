package com.patgrady64.sincewhen

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.ZoneId
import java.util.*

class WidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return UpcomingRemoteViewsFactory(this.applicationContext)
    }
}

class UpcomingRemoteViewsFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {

    private var upcomingMoments: List<Moment> = listOf()

    override fun onCreate() {}

    override fun onDataSetChanged() {

        val prefs = context.getSharedPreferences("Prefs", Context.MODE_PRIVATE)

        val json = prefs.getString("list", "[]") ?: "[]"

        val type = object : TypeToken<List<Moment>>() {}.type

        val allMoments: List<Moment> =
            Gson().fromJson(json, type)

        val now = System.currentTimeMillis()

        val zone = ZoneId.systemDefault()
        upcomingMoments = allMoments
            .filter { MomentDates.daysUntil(now, it.timestamp, zone) > 0 }
            .sortedBy { it.timestamp }
    }

    override fun onDestroy() {}

    override fun getCount(): Int = upcomingMoments.size

    override fun getViewAt(position: Int): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_item_row)
        val moment = upcomingMoments.getOrNull(position) ?: return views

        // Format Date string: MM/dd/yy (e.g., 6/11/26)
        val cal = Calendar.getInstance().apply { timeInMillis = moment.timestamp }
        val dateStr = "${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.YEAR).toString().takeLast(2)}"

        val now = System.currentTimeMillis()
        val totalDays = MomentDates.daysUntil(now, moment.timestamp, ZoneId.systemDefault())
        if (totalDays <= 0L) return views.apply { setTextViewText(R.id.txtWidgetItem, "") }

        val dayLabel = if (totalDays == 1L) "day" else "days"

        views.setTextViewText(R.id.txtWidgetItem, "$dateStr ${moment.title} ($totalDays $dayLabel)")

        val fillInIntent = Intent()
        views.setOnClickFillInIntent(R.id.txtWidgetItem, fillInIntent)

        return views
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = true
}
