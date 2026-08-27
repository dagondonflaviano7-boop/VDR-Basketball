package com.flaviano.hooplive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.flaviano.hooplive.ui.HoopApp

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){ super.onCreate(savedInstanceState); setContent{
  MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFFEA580C),secondary=Color(0xFF1E3A8A),surface=Color(0xFFFFFBF5))){HoopApp()}
 }}
}
