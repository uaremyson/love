package com.loveapp.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import io.socket.client.IO
import io.socket.client.Socket
import java.net.URISyntaxException

class SocketService : Service() {
    private lateinit var socket: Socket
    private val CHANNEL_ID = "SocketServiceChannel"
    
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val name = intent?.getStringExtra("name") ?: ""
        val code = intent?.getStringExtra("code") ?: ""
        
        // 启动前台服务
        val notification = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Love App")
            .setContentText("正在连接...")
            .setSmallIcon(android.R.drawable.ic_notification_overlay)
            .build()
        
        startForeground(1, notification)
        
        // 初始化Socket连接
        try {
            // 这里使用本地服务器地址，实际部署时需要修改
            socket = IO.socket("http://192.168.1.100:3000")
            
            socket.on(Socket.EVENT_CONNECT) { args ->
                Log.d("SocketService", "Connected to server")
                // 发送绑定请求
                socket.emit("bind", mapOf(
                    "name" to name,
                    "code" to code
                ))
            }
            
            socket.on("bind_success") { args ->
                Log.d("SocketService", "Bind success")
                // 更新通知
                val successNotification = Notification.Builder(this, CHANNEL_ID)
                    .setContentTitle("Love App")
                    .setContentText("绑定成功！")
                    .setSmallIcon(android.R.drawable.ic_notification_overlay)
                    .build()
                startForeground(1, successNotification)
            }
            
            socket.on("lock_app") { args ->
                Log.d("SocketService", "Lock app command received")
                // 处理锁定应用的逻辑
            }
            
            socket.on(Socket.EVENT_DISCONNECT) { args ->
                Log.d("SocketService", "Disconnected from server")
            }
            
            socket.connect()
        } catch (e: URISyntaxException) {
            Log.e("SocketService", "Error connecting to server", e)
        }
        
        return START_STICKY
    }
    
    override fun onDestroy() {
        super.onDestroy()
        if (::socket.isInitialized) {
            socket.disconnect()
        }
    }
    
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Socket Service Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}
