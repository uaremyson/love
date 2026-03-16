package com.loveapp.services

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.TextView
import com.loveapp.R

class AccessibilityMonitorService : AccessibilityService() {
    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private val lockedApps = mutableSetOf<String>()
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        Log.d("AccessibilityService", "Service connected")
    }
    
    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString()
            Log.d("AccessibilityService", "Current app: $packageName")
            
            if (packageName != null && lockedApps.contains(packageName)) {
                showLockOverlay()
            } else {
                removeLockOverlay()
            }
        }
    }
    
    override fun onInterrupt() {
        Log.d("AccessibilityService", "Service interrupted")
    }
    
    fun addLockedApp(packageName: String) {
        lockedApps.add(packageName)
    }
    
    fun removeLockedApp(packageName: String) {
        lockedApps.remove(packageName)
    }
    
    fun clearLockedApps() {
        lockedApps.clear()
        removeLockOverlay()
    }
    
    private fun showLockOverlay() {
        if (overlayView == null) {
            val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            overlayView = inflater.inflate(R.layout.overlay_lock_screen, null)
            
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    WindowManager.LayoutParams.TYPE_PHONE
                },
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            )
            
            params.gravity = Gravity.TOP or Gravity.LEFT
            
            overlayView?.let { view ->
                val unlockButton = view.findViewById<Button>(R.id.btn_unlock)
                unlockButton.setOnClickListener {
                    clearLockedApps()
                    // 发送解锁通知给对方
                }
                
                windowManager.addView(view, params)
            }
        }
    }
    
    private fun removeLockOverlay() {
        overlayView?.let {
            try {
                windowManager.removeView(it)
                overlayView = null
            } catch (e: Exception) {
                Log.e("AccessibilityService", "Error removing overlay", e)
            }
        }
    }
}
