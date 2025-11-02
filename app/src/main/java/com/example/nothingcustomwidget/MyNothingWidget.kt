package com.example.nothingcustomwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.widget.RemoteViews
import androidx.core.content.res.ResourcesCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MyNothingWidget : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // There may be multiple widgets active, so update all of them
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Enter relevant functionality for when the first widget is created
    }

    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is disabled
    }
}

internal fun updateAppWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int
) {
    // 1. Calculate Date Safely
    val calendar = Calendar.getInstance()
    val dateFormat = SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault())
    val widgetText = dateFormat.format(calendar.time)

    // Construct the RemoteViews object
    val views = RemoteViews(context.packageName, R.layout.my_nothing_widget)

    // 2. 💡 DRAW THE TEXT TO A BITMAP
    val textBitmap = drawTextToBitmap(context, widgetText)

    // 3. Set the Bitmap on the ImageView
    // Use the ID of the ImageView in the layout: R.id.appwidget_image
    views.setImageViewBitmap(R.id.appwidget_image, textBitmap)

    // Instruct the widget manager to update the widget
    appWidgetManager.updateAppWidget(appWidgetId, views)

}




fun drawTextToBitmap(context: Context, text: String): Bitmap? {
    // 1. Setup Paint and Typeface
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Load the custom font file
    val typeface = ResourcesCompat.getFont(context, R.font.ntype82_regular)
    paint.typeface = typeface

    // Custom font size (adjust this for desired size)
    val customSpSize = 46f
    val textSizePx = customSpSize * context.resources.displayMetrics.scaledDensity
    paint.textSize = textSizePx

    // 💡 1. COLOR FIX: Set to a slightly grayish black
    paint.color = Color.parseColor("#f3f3f3") // Use #0d1116 for grey

    // 💡 2. BOLDNESS FIX: Reduce fake bolding by setting a custom stroke width
    // Setting isFakeBoldText to false first, then applying a stroke.
    paint.isFakeBoldText = false // Ensure fake bold is OFF for custom stroke
    paint.style = Paint.Style.FILL_AND_STROKE // Draw fill and stroke
    paint.strokeWidth = 0.5f // Adjust this value (e.g., 0.1f to 1.0f) for desired boldness
    // Smaller values = less bold. Start around 0.5f.

    // 2. Measure Text Dimensions
    val textBounds = Rect()
    // Use measureText to get approximate width, and FontMetrics for height.
    val textWidth = paint.measureText(text)
    val fontMetrics = paint.fontMetrics

    // 💡 3. CLIPPING FIX: Calculate height more precisely and add padding for ascenders/descenders
    // Add extra padding to top/bottom to ensure no clipping, especially for tall characters.
    val paddingY = 8 // Adjust this padding as needed (e.g., 4 to 12 pixels)

    // Calculate the total height needed, including the full extent of the font (ascent to descent)
    // and the additional padding.
    val height = (fontMetrics.descent - fontMetrics.ascent + paddingY * 2).toInt()
    val width = textWidth.toInt() + 4 // Add a small horizontal buffer

    if (width <= 0 || height <= 0) return null

    // 3. Create Bitmap and Canvas
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(Color.TRANSPARENT) // Ensure background is transparent

    // 4. Draw the Text
    // Calculate X to center the text visually (start at left edge + padding)
    val x = 2f // Keep small horizontal padding

    // 💡 3. CLIPPING FIX: Adjust Y to ensure text is vertically centered and not clipped.
    // y = -fontMetrics.ascent + topPadding
    val y = -fontMetrics.ascent + paddingY

    canvas.drawText(text, x, y, paint)

    return bitmap
}