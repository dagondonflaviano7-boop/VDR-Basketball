package com.flaviano.hooplive.data
import android.app.*
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.flaviano.hooplive.MainActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
class HoopMessagingService:FirebaseMessagingService(){
 override fun onMessageReceived(m:RemoteMessage){
  val id="games"; getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(id,"Game updates",NotificationManager.IMPORTANCE_DEFAULT))
  val p=PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE)
  val n=NotificationCompat.Builder(this,id).setSmallIcon(android.R.drawable.star_big_on).setContentTitle(m.notification?.title?:"HoopLive").setContentText(m.notification?.body?:"Game update").setContentIntent(p).setAutoCancel(true).build()
  getSystemService(NotificationManager::class.java).notify(System.currentTimeMillis().toInt(),n)
 }
}
