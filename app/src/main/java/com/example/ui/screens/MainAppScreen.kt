package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.Animal
import com.example.data.model.Message
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.ChatHeader
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: AppViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val selectedAnimal by viewModel.selectedAnimal.collectAsStateWithLifecycle()
    val activeChat by viewModel.activeChat.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            if (selectedAnimal == null && activeChat == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { viewModel.selectTab(0) },
                        icon = { Icon(Icons.Default.Pets, contentDescription = "Adoptar") },
                        label = { Text("Adoptar", fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangeMain,
                            selectedTextColor = OrangeMain,
                            indicatorColor = OrangeBgLight
                        ),
                        modifier = Modifier.testTag("nav_tab_adopt")
                    )

                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { viewModel.selectTab(1) },
                        icon = { Icon(Icons.Default.AddCircle, contentDescription = "Publicar") },
                        label = { Text("Publicar", fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangeMain,
                            selectedTextColor = OrangeMain,
                            indicatorColor = OrangeBgLight
                        ),
                        modifier = Modifier.testTag("nav_tab_upload")
                    )

                    NavigationBarItem(
                        selected = currentTab == 2,
                        onClick = { viewModel.selectTab(2) },
                        icon = { Icon(Icons.Default.Chat, contentDescription = "Mensajes") },
                        label = { Text("Mensajes", fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangeMain,
                            selectedTextColor = OrangeMain,
                            indicatorColor = OrangeBgLight
                        ),
                        modifier = Modifier.testTag("nav_tab_messages")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen Navigating Structure
            when {
                selectedAnimal != null -> {
                    AnimalDetailScreen(
                        animal = selectedAnimal!!,
                        onBack = { viewModel.selectAnimal(null) },
                        onContact = { animal ->
                            viewModel.selectChat(animal.id, animal.ownerName)
                        }
                    )
                }
                activeChat != null -> {
                    val matchingPet = viewModel.allAnimals.collectAsStateWithLifecycle().value.firstOrNull { it.id == activeChat!!.first }
                    val petName = matchingPet?.name ?: "Mascota"
                    val petImage = matchingPet?.getImageList()?.firstOrNull() ?: ""
                    ActiveChatDetailScreen(
                        animalId = activeChat!!.first,
                        partnerName = activeChat!!.second,
                        animalName = petName,
                        animalImageUrl = petImage,
                        viewModel = viewModel,
                        onBack = { viewModel.selectChat(-1, null) }
                    )
                }
                else -> {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                        },
                        label = "MainTabsAnim"
                    ) { tab ->
                        when (tab) {
                            0 -> AdoptHomeScreen(viewModel)
                            1 -> PostPetScreen(viewModel)
                            2 -> MessagesDashboardScreen(viewModel)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 1: ADOPT HOME SCREEN
// ==========================================
@Composable
fun AdoptHomeScreen(viewModel: AppViewModel) {
    val filteredAnimals by viewModel.filteredAnimals.collectAsStateWithLifecycle()
    val availableCities by viewModel.availableCities.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    
    var searchQuery by remember { mutableStateOf("") }

    val displayedAnimals = remember(filteredAnimals, searchQuery) {
        if (searchQuery.isBlank()) {
            filteredAnimals
        } else {
            filteredAnimals.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.breed.contains(searchQuery, ignoreCase = true) ||
                it.location.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Header Brand
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(OrangeMain.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Patitas",
                        style = MaterialTheme.typography.headlineLarge,
                        color = OrangeMain,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Adoptá a tu nuevo mejor amigo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateGray,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    Icons.Default.Pets,
                    contentDescription = "Paws Logo",
                    tint = OrangeMain,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar Component
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar por nombre, raza o ubicación...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar", tint = OrangeMain) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Despejar", tint = SlateGray)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeMain,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pet_search_bar")
            )
        }

        // City Filters Select
        Text(
            text = "Filtrar por ciudad:",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp),
            fontSize = 14.sp
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            items(availableCities) { city ->
                val isSelected = city == selectedCity
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setCityFilter(city) },
                    label = { Text(city, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OrangeMain,
                        selectedLabelColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = if (isSelected) OrangeMain else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        selectedBorderColor = OrangeMain,
                        enabled = true,
                        selected = isSelected
                    ),
                    modifier = Modifier.testTag("city_filter_${city.lowercase().replace(" ", "_")}")
                )
            }
        }

        // Pets list
        if (displayedAnimals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "No hay mascotas",
                        tint = OrangeMain.copy(alpha = 0.6f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No se encontraron mascotas en esta ciudad",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Probá borrando el filtro o buscando de otra forma.",
                        textAlign = TextAlign.Center,
                        color = SlateGray,
                        modifier = Modifier.padding(top = 4.dp),
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(displayedAnimals, key = { it.id }) { animal ->
                    AnimalCard(
                        animal = animal,
                        onCardTap = { viewModel.selectAnimal(animal) },
                        onSendMessageTap = { viewModel.selectChat(animal.id, animal.ownerName) }
                    )
                }
            }
        }
    }
}

// Component representing detailed info on animal with swipable imagery
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AnimalCard(
    animal: Animal,
    onCardTap: () -> Unit,
    onSendMessageTap: () -> Unit
) {
    val images = animal.getImageList()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .clickable { onCardTap() }
            .testTag("animal_card_${animal.name.lowercase()}")
    ) {
        Column {
            // Swipable or scrollable images container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                if (images.isNotEmpty()) {
                    val pagerState = rememberPagerState(pageCount = { images.size })
                    
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(images[page])
                                .crossfade(true)
                                .build(),
                            contentDescription = "Foto de ${animal.name}",
                            contentScale = ContentScale.Crop,
                            placeholder = painterResource(android.R.drawable.ic_menu_gallery),
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Dot Indicator
                    if (images.size > 1) {
                        Row(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            repeat(images.size) { index ->
                                val isSelected = pagerState.currentPage == index
                                Box(
                                    modifier = Modifier
                                        .size(if (isSelected) 10.dp else 8.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) OrangeMain else Color.White.copy(alpha = 0.7f))
                                )
                            }
                        }
                    }
                } else {
                    // Fallback visual
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(OrangeBgLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Pets, contentDescription = "Pet icon", modifier = Modifier.size(48.dp), tint = OrangeMain)
                            Text("Sin Imagen Cargada", color = OrangeMain, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }

                // Decorative City Tag
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CharcoalDark.copy(alpha = 0.7f),
                    modifier = Modifier
                        .padding(14.dp)
                        .align(Alignment.TopStart)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Ubicación", tint = OrangeMain, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(animal.location, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Owner tag if it's mine
                if (animal.isMine) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = OrangeMain,
                        modifier = Modifier
                            .padding(14.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        Text(
                            "Tu Publicación",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Pet Info
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = animal.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    // Breed Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = OrangeBgLight,
                    ) {
                        Text(
                            text = animal.breed,
                            color = OrangeMain,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.HourglassEmpty,
                        contentDescription = "Edad",
                        tint = SlateGray,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Edad: ${animal.age}",
                        color = SlateGray,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "Publicado por: ${if (animal.isMine) "Mí" else animal.ownerName}",
                        color = SlateGray,
                        fontSize = 13.sp,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = animal.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onCardTap,
                        colors = ButtonDefaults.textButtonColors(contentColor = OrangeMain)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Ver Detalle", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = "Ver Detalle", modifier = Modifier.size(16.dp))
                        }
                    }

                    if (!animal.isMine) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onSendMessageTap,
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeMain),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = "Mensaje", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Adoptar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// SCREEN 1B: ANIMAL DETAIL SCREEN (Full layout)
// ==========================================
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AnimalDetailScreen(
    animal: Animal,
    onBack: () -> Unit,
    onContact: (Animal) -> Unit
) {
    val images = animal.getImageList()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App bar top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
                
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface, shape = CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), shape = CircleShape)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = OrangeMain)
            }
            Text(
                text = "Detalle de ${animal.name}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = {}, // Placehold share
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface, shape = CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), shape = CircleShape),
                enabled = false
            ) {
                Icon(Icons.Default.Share, contentDescription = "Compartir", tint = SlateGray)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
        ) {
            // Media swiper
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(28.dp))
            ) {
                if (images.isNotEmpty()) {
                    val pagerState = rememberPagerState(pageCount = { images.size })

                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(images[page])
                                .crossfade(true)
                                .build(),
                            contentDescription = "Foto de ${animal.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (images.size > 1) {
                        Row(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            repeat(images.size) { index ->
                                val isSelected = pagerState.currentPage == index
                                Box(
                                    modifier = Modifier
                                        .size(if (isSelected) 10.dp else 8.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) OrangeMain else Color.White.copy(alpha = 0.7f))
                                )
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(OrangeBgLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Pets, contentDescription = null, modifier = Modifier.size(64.dp), tint = OrangeMain)
                    }
                }
            }

            // Info Details Box
            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = animal.name,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = OrangeMain, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Ubicación: ${animal.location}",
                                color = SlateGray,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Adopt Status Indicator
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = OrangeMain,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            "DISPONIBLE",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Feature grid / detail cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DetailFeatureCard(
                        title = "Raza",
                        value = animal.breed.ifBlank { "Mestizo" },
                        icon = Icons.Default.Info,
                        modifier = Modifier.weight(1f)
                    )
                    DetailFeatureCard(
                        title = "Edad",
                        value = animal.age.ifBlank { "Desconocida" },
                        icon = Icons.Default.HourglassEmpty,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bio
                Text(
                    text = "Su Historia",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (animal.description.isBlank()) "Sin descripción provista." else animal.description,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Rescuer Card
                Text(
                    text = "Contacto",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(OrangeBgLight, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = animal.ownerName.take(1).uppercase(),
                                color = OrangeMain,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = animal.ownerName,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (animal.isMine) "Creador de la publicación" else "Dueño / Recatador",
                                color = SlateGray,
                                fontSize = 12.sp
                            )
                        }

                        if (!animal.isMine && animal.ownerPhone.isNotBlank()) {
                            Icon(
                                Icons.Default.Phone,
                                contentDescription = "Teléfono",
                                tint = OrangeMain,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // Fixed bottom primary button "Adopt me!" if not mine
        if (!animal.isMine) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
                    .padding(20.dp)
                    .navigationBarsPadding()
            ) {
                Button(
                    onClick = { onContact(animal) },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeMain),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("adopt_button_contact")
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Quiero Adoptar a ${animal.name}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        letterSpacing = 0.2.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DetailFeatureCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OrangeBgLight.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = OrangeMain)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    color = SlateGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = OrangeMain,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


// ==========================================
// SCREEN 2: POST PET SCREEN (Middle tab)
// ==========================================
@Composable
fun PostPetScreen(viewModel: AppViewModel) {
    var name by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Buenos Aires") }
    var description by remember { mutableStateOf("") }
    
    // Simulating selecting a beautiful stock photo avatar for simplicity & elegance!
    val stockPhotos = listOf(
        "https://images.unsplash.com/photo-1543466835-00a7907e9de1?q=80&w=600", // Puppy
        "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?q=80&w=600", // Cat
        "https://images.unsplash.com/photo-1585110396000-c9ffd4e4b308?q=80&w=600", // Rabbit
        "https://images.unsplash.com/photo-1537151625747-768eb6cf92b2?q=80&w=600", // Corgi
        "https://images.unsplash.com/photo-1533738363-b7f9aef128ce?q=80&w=600"  // Cat glasses
    )
    
    var selectedStockPhoto by remember { mutableStateOf(stockPhotos[0]) }
    var customUrl by remember { mutableStateOf("") }

    val cities = listOf("Buenos Aires", "Córdoba", "Rosario", "Mendoza", "Salta")
    
    var expanded by remember { mutableStateOf(false) }
    val snackScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Simple header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(28.dp), tint = OrangeMain)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Nueva Publicación",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Text(
                "Ingresá los datos de la mascota para comenzar la búsqueda de un hogar.",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateGray,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Select Cover Photo
            Text("Seleccioná foto de portada:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                items(stockPhotos) { photoUrl ->
                    val isSelected = photoUrl == selectedStockPhoto && customUrl.isBlank()
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                3.dp,
                                if (isSelected) OrangeMain else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                selectedStockPhoto = photoUrl
                                customUrl = ""
                            }
                    ) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Stock pet",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Seleccionado", tint = Color.White)
                            }
                        }
                    }
                }
            }

            // Custom URL option
            OutlinedTextField(
                value = customUrl,
                onValueChange = { customUrl = it },
                label = { Text("O pegá la URL de una foto web:") },
                placeholder = { Text("https://ejemplo.com/mi_foto.jpg") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeMain,
                    focusedLabelColor = OrangeMain
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
                    .testTag("upload_custom_url_input")
            )

            // Name input
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre de la mascota *") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeMain,
                    focusedLabelColor = OrangeMain
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .testTag("upload_name_input")
            )

            // Breed input (raza)
            OutlinedTextField(
                value = breed,
                onValueChange = { breed = it },
                label = { Text("Raza * (ej: Siamés, Mestizo, Ovejero)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeMain,
                    focusedLabelColor = OrangeMain
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .testTag("upload_breed_input")
            )

            // Age (edad)
            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Edad * (ej: 6 meses, 2 años)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeMain,
                    focusedLabelColor = OrangeMain
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .testTag("upload_age_input")
            )

            // Location Selection Dropdown (Filtrar por ciudades)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                OutlinedTextField(
                    value = location,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Ubicación/Ciudad *") },
                    trailingIcon = {
                        IconButton(onClick = { expanded = !expanded }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Ver ciudades")
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeMain,
                        focusedLabelColor = OrangeMain
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = true }
                        .testTag("upload_location_trigger")
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth(0.85f)
                ) {
                    cities.forEach { city ->
                        DropdownMenuItem(
                            text = { Text(city, fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                location = city
                                expanded = false
                            }
                        )
                    }
                }
            }

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Breve descripción del animal y cuidados") },
                minLines = 3,
                maxLines = 5,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeMain,
                    focusedLabelColor = OrangeMain
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 30.dp)
                    .testTag("upload_description_input")
            )

            // Publish Button
            Button(
                onClick = {
                    if (name.isBlank() || breed.isBlank() || age.isBlank()) {
                        // validation logic
                    } else {
                        val finalImage = if (customUrl.isNotBlank()) customUrl else selectedStockPhoto
                        viewModel.uploadAnimal(
                            name = name,
                            breed = breed,
                            age = age,
                            location = location,
                            description = description,
                            imageUrls = listOf(finalImage)
                        )
                    }
                },
                enabled = name.isNotBlank() && breed.isNotBlank() && age.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangeMain,
                    disabledContainerColor = OrangeMain.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("upload_submit_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = "Subir animal")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publicar Mascota", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}


// ==========================================
// SCREEN 3: MESSAGES DASHBOARD SCREEN (Chats list)
// ==========================================
@Composable
fun MessagesDashboardScreen(viewModel: AppViewModel) {
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Cool Top Bar Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(28.dp), tint = OrangeMain)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Bandeja de Entrada",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (conversations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(OrangeBgLight, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.QuestionAnswer,
                            contentDescription = null,
                            tint = OrangeMain,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Sin conversaciones todavía",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "¡Para contactar, hacé click en 'Quiero Adoptar' desde los detalles de cualquier animal!",
                        textAlign = TextAlign.Center,
                        color = SlateGray,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(conversations) { chat ->
                    ConversationItem(
                        chat = chat,
                        onChatTap = {
                            viewModel.selectChat(chat.animalId, chat.partnerName)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ConversationItem(
    chat: ChatHeader,
    onChatTap: () -> Unit
) {
    val format = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val timeString = format.format(Date(chat.lastMessageTimestamp))

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clickable { onChatTap() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pet image bubble
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
            ) {
                if (chat.animalImageUrl.isNotBlank()) {
                    AsyncImage(
                        model = chat.animalImageUrl,
                        contentDescription = chat.animalName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(OrangeBgLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Pets, contentDescription = null, tint = OrangeMain)
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = chat.partnerName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = timeString,
                        color = SlateGray,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Referencing pet name
                Text(
                    text = "Asunto: Adoptar a ${chat.animalName}",
                    fontWeight = FontWeight.Bold,
                    color = OrangeMain,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (chat.lastMessageIsMine) "Tú: ${chat.lastMessage}" else chat.lastMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


// ==========================================
// SCREEN 4: ACTIVE CHAT DETAIL SCREEN
// ==========================================
@Composable
fun ActiveChatDetailScreen(
    animalId: Int,
    partnerName: String,
    animalName: String,
    animalImageUrl: String,
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val messages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    var messageText by remember { mutableStateOf("") }
    val listState = remember { androidx.compose.foundation.lazy.LazyListState() }
    val coroutineScope = rememberCoroutineScope()

    // Suggestion chips
    val suggestions = listOf(
        "¿Sigue disponible?",
        "¿Dónde puedo ir a verlo?",
        "¿Tiene vacunas?",
        "¡Me interesa un montón!"
    )

    // Autoscroll to bottom whenever a new messages array is observed
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Chat Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = OrangeMain)
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Partner Image representation
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(OrangeBgLight),
                contentAlignment = Alignment.Center
            ) {
                if (animalImageUrl.isNotBlank()) {
                    AsyncImage(
                        model = animalImageUrl,
                        contentDescription = animalName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = partnerName.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = OrangeMain,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = partnerName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Conversación sobre $animalName",
                    color = SlateGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(messages) { message ->
                MessageBubble(message = message)
            }
        }

        // Horizontal scrolling suggested replies
        Text(
            text = "Respuestas rápidas:",
            color = SlateGray,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            items(suggestions) { keyword ->
                SuggestionChip(
                    onClick = {
                        viewModel.sendMessage(
                            animalId = animalId,
                            animalName = animalName,
                            imageUrl = animalImageUrl,
                            partnerName = partnerName,
                            content = keyword
                        )
                    },
                    label = { Text(keyword, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = OrangeBgLight,
                        labelColor = OrangeMain
                    ),
                    border = BorderStroke(1.dp, OrangeMain.copy(alpha = 0.2f))
                )
            }
        }

        // Messaging Input Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                placeholder = { Text("Escribí un mensaje...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeMain,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field")
            )

            Spacer(modifier = Modifier.width(10.dp))

            IconButton(
                onClick = {
                    if (messageText.isNotBlank()) {
                        viewModel.sendMessage(
                            animalId = animalId,
                            animalName = animalName,
                            imageUrl = animalImageUrl,
                            partnerName = partnerName,
                            content = messageText
                        )
                        messageText = ""
                    }
                },
                modifier = Modifier
                    .size(50.dp)
                    .background(OrangeMain, shape = CircleShape)
                    .testTag("chat_send_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Enviar",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun MessageBubble(message: Message) {
    val format = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val timeStr = format.format(Date(message.timestamp))

    val arrangement = if (message.isMine) Arrangement.End else Arrangement.Start
    val bubbleColor = if (message.isMine) OrangeMain else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (message.isMine) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val shape = if (message.isMine) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 2.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = arrangement
    ) {
        Column(
            horizontalAlignment = if (message.isMine) Alignment.End else Alignment.Start,
            modifier = Modifier.fillMaxWidth(0.82f)
        ) {
            Surface(
                shape = shape,
                color = bubbleColor,
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = message.content,
                        color = textColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = timeStr,
                        color = if (message.isMine) Color.White.copy(alpha = 0.7f) else SlateGray,
                        fontSize = 9.sp,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}


