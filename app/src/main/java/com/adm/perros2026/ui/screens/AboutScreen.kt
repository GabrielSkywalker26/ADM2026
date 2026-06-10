package com.adm.perros2026.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.adm.perros2026.ui.theme.NearBlack
import com.adm.perros2026.ui.theme.NearBlackDark
import com.adm.perros2026.ui.theme.Orange
import com.adm.perros2026.ui.theme.White

@Composable
fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "BuscaPerros",
            style = MaterialTheme.typography.labelSmall,
            color = Orange
        )
        Text(
            text = "Sobre nosotros",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Somos una app de práctica creada para explorar fotos y razas de perros consumiendo una API pública.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        AboutCard(
            tag = "Objetivo",
            title = "Aprender consumiendo APIs",
            description = "La app usa Jetpack Compose, Kotlin, OkHttp y Dog CEO para resolver una experiencia concreta con datos externos.",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        AboutCard(
            tag = "Materia",
            title = "ADM 2026",
            description = "Proyecto desarrollado para la materia Aplicaciones Móviles (ADM) de UTU ESI Buceo.",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        AboutCard(
            tag = "Desarrollo",
            title = "Gabriel Fiumarelli",
            description = "Proyecto  — versión mobile de la web BuscaPerros presentada en la materia RIA 2026.",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AboutCard(
    tag: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall,
                color = White,
                modifier = Modifier
                    .background(NearBlackDark, RoundedCornerShape(50.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
