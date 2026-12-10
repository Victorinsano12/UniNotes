package co.edu.iub.uninotes.data.local

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import co.edu.iub.uninotes.MainActivity
import co.edu.iub.uninotes.R

class RecordatorioReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val permitido = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED || android.os.Build.VERSION.SDK_INT < 33
        if (!permitido) return

        crearCanal(context)
        val abrirApp = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(intent.getStringExtra(TITULO))
            .setContentText(intent.getStringExtra(MENSAJE))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(intent.getIntExtra(CODIGO, 0), notificacion)
    }

    private fun crearCanal(context: Context) {
        val canal = NotificationChannel(CANAL, "Recordatorios", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Entregas próximas y clases que están por empezar"
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    companion object {
        const val CANAL = "recordatorios"
        const val TITULO = "titulo"
        const val MENSAJE = "mensaje"
        const val CODIGO = "codigo"
    }
}
