package com.example.poktrainer.ui.navigation
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CatchingPokemon
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.example.poktrainer.R

enum class TopLevelDestination(
    val key: NavKey,
    @StringRes val label: Int,
    val icon: ImageVector,
) {
    TEAM(MyPokemon, R.string.nav_team, Icons.Outlined.CatchingPokemon),
    TRAINERS(Trainers, R.string.nav_trainers, Icons.Outlined.Groups),
    PROFILE(Profile, R.string.nav_profile, Icons.Outlined.Person),
}

