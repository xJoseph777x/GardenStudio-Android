package com.example.triplejardines7

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import com.example.triplejardines7.modelo.aviso.AvisosDelUsuario
import com.example.triplejardines7.vista.aviso.crearCanalDeAvisos
import com.example.triplejardines7.vista.aviso.mostrarAvisosNuevos
import com.example.triplejardines7.vistamodelo.aviso.AvisosViewModel

class MainActivity : AppCompatActivity() {

    // Los avisos (tarea 98) son de toda la app, no de una pantalla.
    private val avisosViewModel: AvisosViewModel by viewModels()

    // Se escuchan también con la app en segundo plano: por eso observeForever, que se quita al cerrar.
    private val alLlegarAvisos = Observer<AvisosDelUsuario?> { avisos ->
        if (avisos != null) mostrarAvisosNuevos(this, avisos)
    }

    // Si el usuario niega el permiso, la app funciona igual, sin avisos.
    private val pedirPermisoDeAvisos = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        crearCanalDeAvisos(this)
        pedirPermisoSiFalta()
        avisosViewModel.avisos.observeForever(alLlegarAvisos)
    }

    override fun onDestroy() {
        avisosViewModel.avisos.removeObserver(alLlegarAvisos)
        super.onDestroy()
    }

    // Android 13 o más nuevo pide permiso para mostrar notificaciones.
    private fun pedirPermisoSiFalta() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val permiso = Manifest.permission.POST_NOTIFICATIONS
        if (ContextCompat.checkSelfPermission(this, permiso) != PackageManager.PERMISSION_GRANTED) {
            pedirPermisoDeAvisos.launch(permiso)
        }
    }
}
