package com.mitch.restorecredentials.data.apppackage

import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat

class PackageInfoProvider(
    private val packageManager: PackageManager
) {
    fun getPackageDetails(pkg: AppPackage): PackageDetails? {
        return try {
            val info = packageManager.getPackageInfoCompat(pkg.packageName)
            PackageDetails(
                versionName = info.versionName ,
                versionCode = PackageInfoCompat.getLongVersionCode(info)
            )
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }
}

data class PackageDetails(
    val versionName: String?,
    val versionCode: Long
)

private fun PackageManager.getPackageInfoCompat(packageName: String): PackageInfo {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        this.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        this.getPackageInfo(packageName, 0)
    }
}
