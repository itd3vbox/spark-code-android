package com.infinitesparkbox.sparkcode.settings

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infinitesparkbox.sparkcode.FontAwesome
import com.infinitesparkbox.sparkcode.R

object SettingsStorageView {

    @Composable
    fun StorageBox(context: Context) {
        var useMemoryCard by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 50.dp)
                .border(
                    width = 2.dp,
                    color = colorResource(id = R.color.color_16),
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable { useMemoryCard = !useMemoryCard }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (useMemoryCard) "\uf0c7" else "\uf0a0",
                    fontFamily = FontAwesome,
                    fontSize = 36.sp,
                    color = colorResource(id = R.color.color_16)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (useMemoryCard) "Memory Card" else "Local Storage",
                    fontSize = 15.sp,
                    color = colorResource(id = R.color.color_16)
                )

                Spacer(modifier = Modifier.height(10.dp))

                val usagePercent by remember {
                    mutableStateOf(
                        if (useMemoryCard) getMemoryCardUsage(context)
                        else getAppMemoryUsage(context)
                    )
                }
                val animatedUsage by animateFloatAsState(targetValue = usagePercent)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(Color.LightGray, shape = RoundedCornerShape(2.5.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedUsage)
                            .height(5.dp)
                            .background(Color(0xFFFFD700), shape = RoundedCornerShape(2.5.dp))
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val used = if (useMemoryCard) getMemoryCardUsedMB(context) else getAppMemoryUsedMB(context)
                val total = if (useMemoryCard) getTotalMemoryCardMB(context) else getTotalStorageMB()

                Text(
                    text = "Used: ${formatMemory(used)} / ${formatMemory(total)}",
                    fontSize = 14.sp,
                    color = colorResource(id = R.color.color_16)
                )
            }
        }
    }

    fun getMemoryCardUsage(context: Context): Float {
        val path = Environment.getExternalStorageDirectory()
        val stat = StatFs(path.path)
        val total = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            stat.blockCountLong * stat.blockSizeLong
        } else {
            stat.blockCount.toLong() * stat.blockSize.toLong()
        }
        val available = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            stat.availableBlocksLong * stat.blockSizeLong
        } else {
            stat.availableBlocks.toLong() * stat.blockSize.toLong()
        }
        val used = total - available
        return used.toFloat() / total.toFloat()
    }

    fun getMemoryCardUsedMB(context: Context): Long {
        val path = Environment.getExternalStorageDirectory()
        val stat = StatFs(path.path)
        val total = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) stat.blockCountLong * stat.blockSizeLong
        else stat.blockCount.toLong() * stat.blockSize.toLong()
        val available = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) stat.availableBlocksLong * stat.blockSizeLong
        else stat.availableBlocks.toLong() * stat.blockSize.toLong()
        return (total - available) / (1024 * 1024)
    }

    fun getTotalMemoryCardMB(context: Context): Long {
        val path = Environment.getExternalStorageDirectory()
        val stat = StatFs(path.path)
        val total = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) stat.blockCountLong * stat.blockSizeLong
        else stat.blockCount.toLong() * stat.blockSize.toLong()
        return total / (1024 * 1024)
    }

    fun getAppMemoryUsage(context: Context): Float {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        val totalMem = memoryInfo.totalMem.toFloat()
        val usedMem = totalMem - memoryInfo.availMem.toFloat()
        return usedMem / totalMem
    }

    fun getAppMemoryUsedMB(context: Context): Long {
        val runtime = Runtime.getRuntime()
        return (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
    }

    fun getTotalStorageMB(): Long {
        val path = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        val total = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) stat.blockCountLong * stat.blockSizeLong
        else stat.blockCount.toLong() * stat.blockSize.toLong()
        return total / (1024 * 1024)
    }

    fun formatMemory(mb: Long): String {
        return when {
            mb >= 1024 -> "${mb / 1024} GB"
            mb >= 1 -> "$mb MB"
            else -> "${mb * 1024} KB"
        }
    }
}