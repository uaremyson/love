package com.loveapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.loveapp.services.SocketService
import com.loveapp.ui.theme.LoveAppTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LoveAppTheme {
                val context = LocalContext.current
                var code by remember { mutableStateOf("") }
                var name by remember { mutableStateOf("") }
                
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "《Love》",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 32.dp)
                    )
                    
                    TextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("请输入你的名字") },
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    TextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("请输入情侣配对码") },
                        modifier = Modifier.padding(bottom = 32.dp)
                    )
                    
                    Button(
                        onClick = {
                            // 启动Socket服务
                            val socketIntent = Intent(context, SocketService::class.java)
                            socketIntent.putExtra("name", name)
                            socketIntent.putExtra("code", code)
                            context.startService(socketIntent)
                            
                            // 启动位置服务
                            val locationIntent = Intent(context, LocationService::class.java)
                            context.startService(locationIntent)
                        }
                    ) {
                        Text("绑定并开始使用")
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            // 跳转到权限设置页面
                            startActivity(Intent("android.settings.USAGE_ACCESS_SETTINGS"))
                        }
                    ) {
                        Text("开启使用情况访问权限")
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Button(
                        onClick = {
                            // 跳转到无障碍设置页面
                            startActivity(Intent("android.settings.ACCESSIBILITY_SETTINGS"))
                        }
                    ) {
                        Text("开启无障碍服务")
                    }
                }
            }
        }
    }
}
