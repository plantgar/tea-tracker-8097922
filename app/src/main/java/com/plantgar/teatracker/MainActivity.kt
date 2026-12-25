package com.plantgar.teatracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.plantgar.teatracker.data.local.TeaDatabase
import com.plantgar.teatracker.data.repository.TeaRepositoryImpl
import com.plantgar.teatracker.ui.TeaTrackerApp
import com.plantgar.teatracker.ui.TeaTrackerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = TeaRepositoryImpl(TeaDatabase.getInstance(applicationContext).teaEntryDao())
        val factory = TeaTrackerViewModel.Factory(repository)
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setContent {
            val viewModel: TeaTrackerViewModel = viewModel(factory = factory)
            MaterialTheme {
                TeaTrackerApp(viewModel) { onResult ->
                    fusedLocationClient.lastLocation
                        .addOnSuccessListener { location ->
                            onResult(location?.let { it.latitude to it.longitude })
                        }
                        .addOnFailureListener {
                            onResult(null)
                        }
                        .addOnCanceledListener {
                            onResult(null)
                        }
                }
            }
        }
    }
}
