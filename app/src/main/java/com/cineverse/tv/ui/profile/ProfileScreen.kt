package com.cineverse.tv.ui.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import com.cineverse.tv.domain.model.Profile
import com.cineverse.tv.ui.components.CineButton
import com.cineverse.tv.ui.components.FocusableScale
import com.cineverse.tv.ui.theme.CineColors

private const val MAX_PROFILES = 5

private val avatarColors = listOf(
    Color(0xFFE50F5E), Color(0xFF7C4DFF), Color(0xFF00B8D4),
    Color(0xFFFFB300), Color(0xFF43A047), Color(0xFFFF7043)
)

@Composable
fun ProfileScreen(
    onProfileSelected: () -> Unit,
    vm: ProfileViewModel = hiltViewModel()
) {
    val profiles by vm.profiles.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }
    var managing by remember { mutableStateOf(false) }

    val list = profiles
    when {
        list == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading...", color = CineColors.Muted, fontSize = 24.sp)
        }

        creating || list.isEmpty() -> CreateProfile(
            canCancel = list.isNotEmpty(),
            onCancel = { creating = false },
            onSave = { name, avatar ->
                vm.create(name, avatar)
                creating = false
            }
        )

        else -> SelectProfile(
            profiles = list,
            managing = managing,
            onToggleManage = { managing = !managing },
            onAdd = { creating = true },
            onTap = { p ->
                if (managing) {
                    vm.delete(p.id)
                } else {
                    vm.select(p.id)
                    onProfileSelected()
                }
            }
        )
    }
}

@Composable
private fun SelectProfile(
    profiles: List<Profile>,
    managing: Boolean,
    onToggleManage: () -> Unit,
    onAdd: () -> Unit,
    onTap: (Profile) -> Unit
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(profiles.isNotEmpty()) {
        runCatching { firstFocus.requestFocus() }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (managing) "Manage profiles" else "Who's watching?",
            color = CineColors.OnBackground,
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(40.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(36.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 24.dp)
        ) {
            itemsIndexed(profiles, key = { _, p -> p.id }) { index, p ->
                ProfileTile(
                    profile = p,
                    managing = managing,
                    modifier = if (index == 0) Modifier.focusRequester(firstFocus) else Modifier,
                    onClick = { onTap(p) }
                )
            }
            if (profiles.size < MAX_PROFILES && !managing) {
                item { AddTile(onClick = onAdd) }
            }
        }

        Spacer(Modifier.height(32.dp))
        CineButton(
            text = if (managing) "Done" else "Manage profiles",
            onClick = onToggleManage,
            primary = false
        )
    }
}

@Composable
private fun ProfileTile(
    profile: Profile,
    managing: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    FocusableScale(onClick = onClick, modifier = modifier) { focused ->
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Avatar(profile.name, profile.avatarIndex, 120.dp)
            Spacer(Modifier.height(12.dp))
            Text(
                text = profile.name,
                color = if (focused) Color.White else CineColors.Muted,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            if (managing) {
                Text("Remove", color = CineColors.Danger, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun AddTile(onClick: () -> Unit) {
    FocusableScale(onClick = onClick) { focused ->
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(120.dp).clip(CircleShape).background(CineColors.SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = CineColors.OnBackground, fontSize = 56.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Add profile",
                color = if (focused) Color.White else CineColors.Muted,
                fontSize = 22.sp
            )
        }
    }
}

@Composable
private fun CreateProfile(
    canCancel: Boolean,
    onCancel: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var avatar by remember { mutableIntStateOf(0) }
    var fieldFocused by remember { mutableStateOf(false) }
    val nameFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    BackHandler(enabled = canCancel) { onCancel() }
    LaunchedEffect(Unit) { runCatching { nameFocus.requestFocus() } }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (canCancel) "Add profile" else "Create your profile",
            color = CineColors.OnBackground,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(28.dp))
        Avatar(name.ifBlank { "?" }, avatar, 110.dp)
        Spacer(Modifier.height(28.dp))

        BasicTextField(
            value = name,
            onValueChange = { if (it.length <= 16) name = it },
            singleLine = true,
            textStyle = TextStyle(color = CineColors.OnBackground, fontSize = 28.sp),
            cursorBrush = SolidColor(CineColors.Primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier
                .width(420.dp)
                .focusRequester(nameFocus)
                .onFocusChanged { fieldFocused = it.isFocused },
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .border(
                            width = if (fieldFocused) 3.dp else 1.dp,
                            color = if (fieldFocused) CineColors.Focus else CineColors.SurfaceVariant,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .background(CineColors.Surface, RoundedCornerShape(12.dp))
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    if (name.isEmpty()) {
                        Text("Profile name", color = CineColors.Muted, fontSize = 28.sp)
                    }
                    inner()
                }
            }
        )

        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            avatarColors.forEachIndexed { i, _ ->
                FocusableScale(
                    onClick = { avatar = i },
                    shape = CircleShape,
                    scaleOnFocus = 1.15f
                ) {
                    Box(
                        modifier = Modifier
                            .border(
                                width = if (avatar == i) 3.dp else 0.dp,
                                color = if (avatar == i) Color.White else Color.Transparent,
                                shape = CircleShape
                            )
                            .padding(5.dp)
                    ) {
                        Avatar(name.ifBlank { "?" }, i, 52.dp)
                    }
                }
            }
        }

        Spacer(Modifier.height(36.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            CineButton(text = "Save", onClick = {
                if (name.isNotBlank()) onSave(name.trim(), avatar)
            })
            if (canCancel) {
                CineButton(text = "Cancel", onClick = onCancel, primary = false)
            }
        }
    }
}

@Composable
fun Avatar(name: String, index: Int, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(avatarColors[index.mod(avatarColors.size)]),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.take(1).uppercase(),
            color = Color.White,
            fontSize = (size.value * 0.45f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}
