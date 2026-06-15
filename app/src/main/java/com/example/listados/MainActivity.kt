package com.example.listados

import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/************************************************************
 * AGENDA DE CONTACTOS – JETPACK COMPOSE
 * ----------------------------------------------------------
 * Funcionalidades:
 *  - Agregar contactos
 *  - Listar contactos
 *  - Editar contactos
 *  - Eliminar contactos
 *
 * Conceptos aplicados:
 *  - Estado en Compose (remember, mutableStateOf)
 *  - LazyColumn
 *  - Componentes reutilizables
 *  - Separación básica de responsabilidades
 ************************************************************/

import android.os.Bundle
import androidx.activity.ComponentActivity

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/************************************************************
 * ACTIVITY PRINCIPAL
 ************************************************************/
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AgendaView()
        }
    }
}

/************************************************************
 * MODELO DE DATOS
 ************************************************************/
data class Contacto(
    val nombre: String,
    val numero: Int
)

/************************************************************
 * VISTA PRINCIPAL (UI)
 ************************************************************/
@Composable
@Preview(showSystemUi = true)
fun AgendaView() {
    // Estado del formulario
    var nombre by remember { mutableStateOf("") }
    var numero by remember { mutableStateOf("") }

    // Estado de la lista y edición
    val listaContactos = remember { mutableStateListOf<Contacto>() }
    var indexEditar by remember { mutableStateOf<Int?>(null) }  // ✅ Declarado correctamente

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
    ) {
        // Formulario de entrada
        FormularioContacto(
            nombre = nombre,
            numero = numero,
            onNombreChange = { nombre = it },
            onNumeroChange = { numero = it },
            isEditing = indexEditar != null,
            onGuardar = {
                val num = numero.toIntOrNull()
                if (nombre.isNotBlank() && num != null) {
                    if (indexEditar == null) {
                        listaContactos.add(Contacto(nombre, num))
                    } else {
                        listaContactos[indexEditar!!] = Contacto(nombre, num)
                        indexEditar = null
                    }
                    nombre = ""
                    numero = ""
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(8.dp))

        // Lista de contactos
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            itemsIndexed(listaContactos) { index, contacto ->
                ContactoItem(
                    contacto = contacto,
                    onEditar = {
                        nombre = contacto.nombre
                        numero = contacto.numero.toString()
                        indexEditar = index
                    },
                    onEliminar = {
                        listaContactos.removeAt(index)
                        if (indexEditar == index) {
                            nombre = ""
                            numero = ""
                            indexEditar = null
                        }
                    }
                )
            }
        }
    }
}

/************************************************************
 * COMPONENTE FORMULARIO
 ************************************************************/
@Composable
fun FormularioContacto(
    nombre: String,
    numero: String,
    onNombreChange: (String) -> Unit,
    onNumeroChange: (String) -> Unit,
    isEditing: Boolean,
    onGuardar: () -> Unit
) {
    Column {
        OutlinedTextField(
            value = nombre,
            onValueChange = onNombreChange,
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = numero,
            onValueChange = onNumeroChange,
            label = { Text("Número") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onGuardar,
            modifier = Modifier.fillMaxWidth(),
            enabled = nombre.isNotBlank() && numero.isNotBlank()
        ) {
            Text(text = if (isEditing) "Actualizar contacto" else "Guardar contacto")
        }
    }
}

/************************************************************
 * COMPONENTE CONTACTO
 ************************************************************/
@Composable
fun ContactoItem(
    contacto: Contacto,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(vertical = 6.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = contacto.nombre,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = contacto.numero.toString(),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row {
                IconButton(onClick = onEditar) {
                    Icon(painter = painterResource(id = R.drawable.ic_launcher_foreground), contentDescription = "Editar")
                }
                IconButton(onClick = onEliminar) {
                    Icon(painter = painterResource(id=R.drawable.ic_launcher_background), contentDescription = "Eliminar")
                }
            }
        }
    }
}
