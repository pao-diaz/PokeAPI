package com.example.poktrainer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.poktrainer.ui.navigation.PokeTrainerNavigation
import com.example.poktrainer.ui.screens.splash.splash.SplashContent
import com.example.poktrainer.ui.theme.PokeTrainerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as PokeTrainerApp).container
        setContent {
            PokeTrainerTheme {
                PokeTrainerNavigation(container)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainActivityPreview() {
    PokeTrainerTheme {
        SplashContent()
    }
}
