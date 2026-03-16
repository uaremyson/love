package com.loveapp.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.amap.api.location.AMapLocationListener

class LocationService : Service(), AMapLocationListener {
    private lateinit var locationClient: AMapLocationClient
    private val CHANNEL_ID = "LocationServiceChannel"
    private var locationCallback: ((Double, Double) -> Unit)? = null
    
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        initLocationClient()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 启动前台服务
        val notification = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Love App")
            .setContentText("正在获取位置...")
            .setSmallIcon(android.R.drawable.ic_notification_overlay)
            .build()
        
        startForeground(2, notification)
        
        // 开始定位
        locationClient.startLocation()
        
        return START_STICKY
    }
    
    override fun onDestroy() {
        super.onDestroy()
        locationClient.stopLocation()
        locationClient.onDestroy()
    }
    
    private fun initLocationClient() {
        locationClient = AMapLocationClient(applicationContext)
        val option = AMapLocationClientOption()
        option.locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
        option.isOnceLocation = false
        option.interval = 5000 // 5秒定位一次
        option.isNeedAddress = true
        locationClient.setLocationOption(option)
        locationClient.setLocationListener(this)
    }
    
    override fun onLocationChanged(location: AMapLocation?) {
        location?.let {
            if (it.errorCode == 0) {
                val latitude = it.latitude
                val longitude = it.longitude
                Log.d("LocationService", "Location: $latitude, $longitude")
                
                // 调用回调函数
                locationCallback?.invoke(latitude, longitude)
                
                // 这里可以将位置信息发送给后端
                // 或者更新UI
            } else {
                Log.e("LocationService", "Location error: ${it.errorCode}, ${it.errorInfo}")
            }
        }
    }
    
    fun setLocationCallback(callback: (Double, Double) -> Unit) {
        this.locationCallback = callback
    }
    
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Location Service Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}
