package com.example.capteur_app


import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// 3 infos textuelles (Nom, Type, Valeur) + 1 état (Actif)
data class Capteur(val id: Long, val nom: String, val type: String, val valeur: String, val estActif: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppScreen() }
    }
}

@Composable
fun AppScreen() {
    val capteurs = remember { mutableStateListOf<Capteur>() }
    var nom by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var valeur by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        TextField(value = nom, onValueChange = { nom = it }, label = { Text("Nom (ex: DHT11)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        TextField(value = type, onValueChange = { type = it }, label = { Text("Type (ex: Temp)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        TextField(value = valeur, onValueChange = { valeur = it }, label = { Text("Valeur (ex: 24°C)") }, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                if (nom.isNotEmpty() && type.isNotEmpty() && valeur.isNotEmpty()) {
                    capteurs.add(Capteur(System.currentTimeMillis(), nom, type, valeur, false))
                    Log.i("IOT_LOG", "Ajout: $nom ($valeur)")
                    nom = ""
                    type = ""
                    valeur = ""
                }
            },
            modifier = Modifier.align(Alignment.End).padding(top = 8.dp)
        ) { Text("Ajouter") }

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(capteurs) { capteur ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(capteur.nom, style = MaterialTheme.typography.titleMedium)
                        Text("${capteur.type} - ${capteur.valeur}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = capteur.estActif,
                            onCheckedChange = {
                                val index = capteurs.indexOf(capteur)
                                capteurs[index] = capteur.copy(estActif = it)
                                Log.i("IOT_LOG", "Etat change pour ${capteur.nom}: $it")
                            }
                        )
                        IconButton(onClick = {
                            capteurs.remove(capteur)
                            Log.i("IOT_LOG", "Suppression: ${capteur.nom}")
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                        }
                    }
                }
                Divider()
            }
        }
    }
}