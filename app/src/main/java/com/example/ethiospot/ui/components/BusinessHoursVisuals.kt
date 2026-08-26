package com.example.ethiospot.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.data.model.BusinessHour
import com.example.ethiospot.ui.theme.BrandGreen
import com.example.ethiospot.ui.theme.TextPrimaryLight
import com.example.ethiospot.ui.theme.TextSecondaryLight
import java.util.Calendar
import java.util.TimeZone

enum class OpenStatusType {
    OPEN,
    CLOSING_SOON,
    OPENING_SOON,
    CLOSED
}

data class BusinessOperatingStatus(
    val isOpen: Boolean,
    val statusType: OpenStatusType,
    val badgeLabel: String,         // e.g. "OPEN NOW", "CLOSED", "CLOSING SOON"
    val scheduleSubtitle: String,   // e.g. "Closes 8:00 PM", "Opens Mon 7:00 AM", "Open 24 Hours"
    val statusColor: Color,
    val containerColor: Color,
    val dotColor: Color,
    val todayScheduleText: String,  // e.g. "07:00 – 20:00" or "Closed" or "Open 24 Hours"
    val todayDayName: String        // e.g. "Tue"
)

private val OpenGreen = Color(0xFF1B873F)
private val OpenGreenContainer = Color(0xFFE8F5E9)
private val ClosedRed = Color(0xFFC62828)
private val ClosedRedContainer = Color(0xFFFFEBEE)
private val WarningAmber = Color(0xFFE65100)
private val WarningAmberContainer = Color(0xFFFFF3E0)

/**
 * Computes live operating status based on business hours schedule and current local time.
 */
fun getBusinessOperatingStatus(business: Business): BusinessOperatingStatus {
    // Addis Ababa / East Africa Time or local device time
    val cal = try {
        Calendar.getInstance(TimeZone.getTimeZone("Africa/Addis_Ababa"))
    } catch (_: Exception) {
        Calendar.getInstance()
    }

    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun, 2=Mon, 3=Tue, 4=Wed, 5=Thu, 6=Fri, 7=Sat
    val currentHour = cal.get(Calendar.HOUR_OF_DAY)
    val currentMinute = cal.get(Calendar.MINUTE)
    val currentMinutesOfDay = currentHour * 60 + currentMinute

    val dayAbbr = when (dayOfWeek) {
        Calendar.MONDAY -> "Mon"
        Calendar.TUESDAY -> "Tue"
        Calendar.WEDNESDAY -> "Wed"
        Calendar.THURSDAY -> "Thu"
        Calendar.FRIDAY -> "Fri"
        Calendar.SATURDAY -> "Sat"
        Calendar.SUNDAY -> "Sun"
        else -> "Mon"
    }

    val hoursList = business.hours

    // If no specific schedule is provided, fallback to business.isOpenNow flag
    if (hoursList.isEmpty()) {
        val isOpen = business.isOpenNow
        return if (isOpen) {
            BusinessOperatingStatus(
                isOpen = true,
                statusType = OpenStatusType.OPEN,
                badgeLabel = "OPEN NOW",
                scheduleSubtitle = "Open today",
                statusColor = OpenGreen,
                containerColor = OpenGreenContainer,
                dotColor = OpenGreen,
                todayScheduleText = "Open today",
                todayDayName = dayAbbr
            )
        } else {
            BusinessOperatingStatus(
                isOpen = false,
                statusType = OpenStatusType.CLOSED,
                badgeLabel = "CLOSED",
                scheduleSubtitle = "Closed today",
                statusColor = ClosedRed,
                containerColor = ClosedRedContainer,
                dotColor = ClosedRed,
                todayScheduleText = "Closed",
                todayDayName = dayAbbr
            )
        }
    }

    // Find schedule entry for today
    val todayHourEntry = findHourEntryForDay(hoursList, dayAbbr, dayOfWeek)

    if (todayHourEntry == null) {
        val isOpen = business.isOpenNow
        return BusinessOperatingStatus(
            isOpen = isOpen,
            statusType = if (isOpen) OpenStatusType.OPEN else OpenStatusType.CLOSED,
            badgeLabel = if (isOpen) "OPEN NOW" else "CLOSED",
            scheduleSubtitle = if (isOpen) "Open today" else "Closed today",
            statusColor = if (isOpen) OpenGreen else ClosedRed,
            containerColor = if (isOpen) OpenGreenContainer else ClosedRedContainer,
            dotColor = if (isOpen) OpenGreen else ClosedRed,
            todayScheduleText = if (isOpen) "Open" else "Closed",
            todayDayName = dayAbbr
        )
    }

    val timeStr = todayHourEntry.time.trim()

    // 24 Hours check
    if (timeStr.contains("24", ignoreCase = true) || timeStr.contains("always", ignoreCase = true)) {
        return BusinessOperatingStatus(
            isOpen = true,
            statusType = OpenStatusType.OPEN,
            badgeLabel = "OPEN 24/7",
            scheduleSubtitle = "Open 24 Hours",
            statusColor = OpenGreen,
            containerColor = OpenGreenContainer,
            dotColor = OpenGreen,
            todayScheduleText = "Open 24 Hours",
            todayDayName = dayAbbr
        )
    }

    // Closed today check
    if (timeStr.equals("Closed", ignoreCase = true) || timeStr.startsWith("Close", ignoreCase = true)) {
        // Find next opening day
        val nextOpen = findNextOpenDay(hoursList, dayOfWeek)
        val subtitle = if (nextOpen != null) "Opens $nextOpen" else "Closed today"
        return BusinessOperatingStatus(
            isOpen = false,
            statusType = OpenStatusType.CLOSED,
            badgeLabel = "CLOSED",
            scheduleSubtitle = subtitle,
            statusColor = ClosedRed,
            containerColor = ClosedRedContainer,
            dotColor = ClosedRed,
            todayScheduleText = "Closed",
            todayDayName = dayAbbr
        )
    }

    // Parse time range (e.g., "07:00–20:00", "08:30 - 22:00", "06:00 - 23:30")
    val parsedRange = parseOperatingTimeRange(timeStr)
    if (parsedRange != null) {
        val (openMin, closeMin, formattedClose, formattedOpen) = parsedRange

        val isOpen = if (closeMin > openMin) {
            currentMinutesOfDay in openMin until closeMin
        } else {
            // Overnight operating hours (e.g. 18:00 - 03:00)
            currentMinutesOfDay >= openMin || currentMinutesOfDay < closeMin
        }

        if (isOpen) {
            val minutesUntilClose = if (closeMin > openMin) {
                closeMin - currentMinutesOfDay
            } else {
                if (currentMinutesOfDay >= openMin) (1440 - currentMinutesOfDay) + closeMin
                else closeMin - currentMinutesOfDay
            }

            return if (minutesUntilClose in 1..45) {
                BusinessOperatingStatus(
                    isOpen = true,
                    statusType = OpenStatusType.CLOSING_SOON,
                    badgeLabel = "CLOSING SOON",
                    scheduleSubtitle = "Closes at $formattedClose",
                    statusColor = WarningAmber,
                    containerColor = WarningAmberContainer,
                    dotColor = WarningAmber,
                    todayScheduleText = timeStr,
                    todayDayName = dayAbbr
                )
            } else {
                BusinessOperatingStatus(
                    isOpen = true,
                    statusType = OpenStatusType.OPEN,
                    badgeLabel = "OPEN NOW",
                    scheduleSubtitle = "Closes at $formattedClose",
                    statusColor = OpenGreen,
                    containerColor = OpenGreenContainer,
                    dotColor = OpenGreen,
                    todayScheduleText = timeStr,
                    todayDayName = dayAbbr
                )
            }
        } else {
            // Currently closed
            val isOpeningSoon = currentMinutesOfDay in (openMin - 60) until openMin
            val subtitle = if (isOpeningSoon) "Opens soon at $formattedOpen" else "Opens $formattedOpen"
            return BusinessOperatingStatus(
                isOpen = false,
                statusType = if (isOpeningSoon) OpenStatusType.OPENING_SOON else OpenStatusType.CLOSED,
                badgeLabel = if (isOpeningSoon) "OPENS SOON" else "CLOSED",
                scheduleSubtitle = subtitle,
                statusColor = if (isOpeningSoon) WarningAmber else ClosedRed,
                containerColor = if (isOpeningSoon) WarningAmberContainer else ClosedRedContainer,
                dotColor = if (isOpeningSoon) WarningAmber else ClosedRed,
                todayScheduleText = timeStr,
                todayDayName = dayAbbr
            )
        }
    }

    // Default fallback if time string could not be parsed with exact regex
    val isOpen = business.isOpenNow
    return BusinessOperatingStatus(
        isOpen = isOpen,
        statusType = if (isOpen) OpenStatusType.OPEN else OpenStatusType.CLOSED,
        badgeLabel = if (isOpen) "OPEN NOW" else "CLOSED",
        scheduleSubtitle = timeStr,
        statusColor = if (isOpen) OpenGreen else ClosedRed,
        containerColor = if (isOpen) OpenGreenContainer else ClosedRedContainer,
        dotColor = if (isOpen) OpenGreen else ClosedRed,
        todayScheduleText = timeStr,
        todayDayName = dayAbbr
    )
}

/**
 * Helper to match day abbreviations and common ranges like "Mon–Sat", "Mon–Fri", "Daily".
 */
private fun findHourEntryForDay(hours: List<BusinessHour>, dayAbbr: String, dayOfWeek: Int): BusinessHour? {
    val exact = hours.firstOrNull { it.day.equals(dayAbbr, ignoreCase = true) }
    if (exact != null) return exact

    // Check ranges
    for (entry in hours) {
        val d = entry.day.lowercase()
        if (d.contains("daily") || d.contains("everyday") || d.contains("all")) return entry
        if (d.contains("mon") && d.contains("sat")) {
            if (dayOfWeek in Calendar.MONDAY..Calendar.SATURDAY) return entry
        }
        if (d.contains("mon") && d.contains("sun")) {
            return entry
        }
        if (d.contains("mon") && d.contains("fri")) {
            if (dayOfWeek in Calendar.MONDAY..Calendar.FRIDAY) return entry
        }
        if (d.contains("weekend") || (d.contains("sat") && d.contains("sun"))) {
            if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) return entry
        }
    }

    return hours.firstOrNull()
}

/**
 * Searches the list to find the next day the business opens.
 */
private fun findNextOpenDay(hours: List<BusinessHour>, currentDayOfWeek: Int): String? {
    val dayMap = listOf(
        Calendar.MONDAY to "Mon",
        Calendar.TUESDAY to "Tue",
        Calendar.WEDNESDAY to "Wed",
        Calendar.THURSDAY to "Thu",
        Calendar.FRIDAY to "Fri",
        Calendar.SATURDAY to "Sat",
        Calendar.SUNDAY to "Sun"
    )

    val currentIndex = dayMap.indexOfFirst { it.first == currentDayOfWeek }
    for (i in 1..7) {
        val nextIdx = (currentIndex + i) % 7
        val (calDay, abbr) = dayMap[nextIdx]
        val entry = findHourEntryForDay(hours, abbr, calDay)
        if (entry != null && !entry.time.contains("Close", ignoreCase = true)) {
            val formattedTime = formatTimePretty(entry.time.split("–", "-").firstOrNull()?.trim() ?: "")
            return "$abbr at $formattedTime"
        }
    }
    return null
}

data class ParsedTimeRange(
    val openMinutes: Int,
    val closeMinutes: Int,
    val formattedClose: String,
    val formattedOpen: String
)

private fun parseOperatingTimeRange(timeStr: String): ParsedTimeRange? {
    val delimiter = when {
        timeStr.contains("–") -> "–"
        timeStr.contains(" - ") -> " - "
        timeStr.contains("-") -> "-"
        timeStr.contains("to", ignoreCase = true) -> "to"
        else -> return null
    }

    val parts = timeStr.split(delimiter)
    if (parts.size != 2) return null

    val openMinutes = parseTimeToMinutes(parts[0].trim()) ?: return null
    val closeMinutes = parseTimeToMinutes(parts[1].trim()) ?: return null

    val formattedOpen = formatMinutesTo12Hour(openMinutes)
    val formattedClose = formatMinutesTo12Hour(closeMinutes)

    return ParsedTimeRange(openMinutes, closeMinutes, formattedClose, formattedOpen)
}

private fun parseTimeToMinutes(timePart: String): Int? {
    val clean = timePart.trim().uppercase()
    val isPm = clean.contains("PM")
    val isAm = clean.contains("AM")
    val digitsOnly = clean.replace("AM", "").replace("PM", "").trim()

    val pieces = digitsOnly.split(":")
    if (pieces.isEmpty()) return null

    var hour = pieces[0].trim().toIntOrNull() ?: return null
    val minute = if (pieces.size > 1) pieces[1].trim().toIntOrNull() ?: 0 else 0

    if (isPm && hour < 12) hour += 12
    if (isAm && hour == 12) hour = 0

    return hour * 60 + minute
}

private fun formatMinutesTo12Hour(minutes: Int): String {
    val h24 = (minutes / 60) % 24
    val m = minutes % 60
    val period = if (h24 >= 12) "PM" else "AM"
    val h12 = when {
        h24 == 0 -> 12
        h24 > 12 -> h24 - 12
        else -> h24
    }
    return if (m == 0) "$h12:00 $period" else String.format("%d:%02d %s", h12, m, period)
}

private fun formatTimePretty(raw: String): String {
    val parsed = parseTimeToMinutes(raw) ?: return raw
    return formatMinutesTo12Hour(parsed)
}

/**
 * Reusable visual Open/Closed Pill Badge with glowing status indicator dot.
 */
@Composable
fun OpenClosedBadge(
    business: Business,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
    showScheduleText: Boolean = false
) {
    val status = getBusinessOperatingStatus(business)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(if (isCompact) 6.dp else 8.dp),
        color = status.containerColor
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                horizontal = if (isCompact) 6.dp else 8.dp,
                vertical = if (isCompact) 2.5.dp else 3.5.dp
            )
        ) {
            // Live Status Dot
            Box(
                modifier = Modifier
                    .size(if (isCompact) 6.dp else 7.dp)
                    .clip(CircleShape)
                    .background(status.dotColor)
            )

            Spacer(modifier = Modifier.width(if (isCompact) 4.dp else 5.dp))

            Text(
                text = status.badgeLabel,
                color = status.statusColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (isCompact) 9.5.sp else 10.5.sp,
                letterSpacing = 0.3.sp
            )

            if (showScheduleText && status.scheduleSubtitle.isNotBlank()) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "• ${status.scheduleSubtitle}",
                    color = status.statusColor.copy(alpha = 0.9f),
                    fontSize = if (isCompact) 9.sp else 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * Open/Closed Status Row with detailed hours subtitle for list items and bottom sheets.
 */
@Composable
fun OpenClosedStatusRow(
    business: Business,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false
) {
    val status = getBusinessOperatingStatus(business)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = status.containerColor
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(status.dotColor)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = status.badgeLabel,
                    fontSize = if (isCompact) 9.5.sp else 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = status.statusColor
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = status.scheduleSubtitle,
            fontSize = if (isCompact) 11.sp else 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

/**
 * Expandable Operating Hours Section for Business Detail & Bottom Sheet views.
 */
@Composable
fun BusinessHoursScheduleCard(
    business: Business,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false
) {
    var isExpanded by remember { mutableStateOf(initiallyExpanded) }
    val status = getBusinessOperatingStatus(business)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(status.containerColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = "Operating Hours",
                            tint = status.statusColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = status.badgeLabel,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = status.statusColor
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• ${status.scheduleSubtitle}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Today (${status.todayDayName}): ${status.todayScheduleText}",
                            fontSize = 12.sp,
                            color = TextSecondaryLight
                        )
                    }
                }

                if (business.hours.isNotEmpty()) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Hide Schedule" else "Show Full Week Schedule",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Expandable Weekly Schedule Table
            if (business.hours.isNotEmpty()) {
                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                    ) {
                        androidx.compose.material3.HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        business.hours.forEach { hour ->
                            val isToday = hour.day.equals(status.todayDayName, ignoreCase = true) ||
                                    (status.todayDayName in listOf("Mon", "Tue", "Wed", "Thu", "Fri") && hour.day.contains("Mon–Fri")) ||
                                    (status.todayDayName in listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat") && hour.day.contains("Mon–Sat")) ||
                                    hour.day.contains("Daily")

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isToday) status.containerColor.copy(alpha = 0.4f) else Color.Transparent,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isToday) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(status.dotColor)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = hour.day,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isToday) status.statusColor else TextPrimaryLight
                                    )
                                }

                                Text(
                                    text = hour.time,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = if (hour.time.contains("Close", ignoreCase = true)) ClosedRed
                                    else if (isToday) status.statusColor
                                    else TextPrimaryLight
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
