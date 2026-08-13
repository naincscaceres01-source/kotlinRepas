package com.example.actividadfinalnain

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.actividadfinalnain.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {

    val db = Firebase.firestore
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tipos = arrayOf("Tarea", "Proyecto", "Evaluación")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tipos)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnTipo.adapter = adapter

        binding.btnConsultar.setOnClickListener {
            consultarActividades()
        }

        binding.btnGuardar.setOnClickListener {
            guardarActividad()
        }
    }

    private fun consultarActividades() {
        db.collection("actividades")
            .get()
            .addOnSuccessListener { resultado ->
                if (resultado.isEmpty) {
                    binding.tvResultados.text = "No hay actividades registradas"
                    return@addOnSuccessListener
                }

                val builder = StringBuilder()
                for (documento in resultado) {
                    val estado = documento.getString("Estado") ?: ""
                    val fecha = documento.getString("FechaEntrega") ?: ""
                    val tipo = documento.getString("Tipo") ?: ""
                    val asignatura = documento.getString("Asignatura") ?: ""
                    val nombre = documento.getString("Nombre") ?: ""

                    builder.append("Actividad: $nombre\n")
                    builder.append("Asignatura: $asignatura\n")
                    builder.append("Tipo: $tipo\n")
                    builder.append("Fecha de entrega: $fecha\n")
                    builder.append("Estado: $estado\n")
                    builder.append("------------------------\n")
                }
                binding.tvResultados.text = builder.toString()
            }
            .addOnFailureListener { exception ->
                binding.tvResultados.text = "Error al consultar las actividades"
                Log.w("ErrorConsulta", "Error al consultar actividades", exception)
            }
    }

    private fun guardarActividad() {
        val tipo = binding.spnTipo.selectedItem.toString()
        val nombre = binding.edtNombre.text.toString().trim()
        val descripcion = binding.edtDescripcion.text.toString().trim()
        val asignatura = binding.edtAsignatura.text.toString().trim()
        val fecha = binding.edtFecha.text.toString().trim()

        if (asignatura.isEmpty() || nombre.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(this, "Complete los campos obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        val estado = if (binding.switchEstado.isChecked) "Completada" else "Pendiente"

        val actividad = hashMapOf(
            "Estado" to estado,
            "Nombre" to nombre,
            "Asignatura" to asignatura,
            "Tipo" to tipo,
            "Descripcion" to descripcion,
            "FechaEntrega" to fecha
        )

        db.collection("actividades")
            .add(actividad)
            .addOnSuccessListener { documentReference ->
                Toast.makeText(this, "Actividad guardada correctamente", Toast.LENGTH_SHORT).show()
                Log.d("GuardadoExitoso", "Actividad guardada con ID: ${documentReference.id}")
                limpiarCampos()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al guardar la actividad", Toast.LENGTH_SHORT).show()
                Log.w("GuardadoFallido", "Error al guardar la actividad", e)
            }
    }

    private fun limpiarCampos() {
        binding.switchEstado.isChecked = false
        binding.edtNombre.text.clear()
        binding.edtFecha.text.clear()
        binding.edtAsignatura.text.clear()
        binding.spnTipo.setSelection(0)
        binding.edtDescripcion.text.clear()
    }
}