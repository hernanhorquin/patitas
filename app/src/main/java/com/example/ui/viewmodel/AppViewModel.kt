package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Animal
import com.example.data.model.Message
import com.example.data.repository.AnimalRepository
import com.example.data.repository.MessageRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Representation of a Conversation Header for the Chat Tab
data class ChatHeader(
    val animalId: Int,
    val animalName: String,
    val animalImageUrl: String,
    val partnerName: String,
    val lastMessage: String,
    val lastMessageTimestamp: Long,
    val lastMessageIsMine: Boolean
)

class AppViewModel(
    private val animalRepository: AnimalRepository,
    private val messageRepository: MessageRepository
) : ViewModel() {

    // Filtering & Navigation State
    private val _selectedCity = MutableStateFlow("Todas")
    val selectedCity: StateFlow<String> = _selectedCity.asStateFlow()

    private val _currentTab = MutableStateFlow(0) // 0: Home, 1: Upload, 2: Messages
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    private val _selectedAnimal = MutableStateFlow<Animal?>(null)
    val selectedAnimal: StateFlow<Animal?> = _selectedAnimal.asStateFlow()

    private val _activeChat = MutableStateFlow<Pair<Int, String>?>(null) // (animalId, partnerName)
    val activeChat: StateFlow<Pair<Int, String>?> = _activeChat.asStateFlow()

    // Flow of all animals
    val allAnimals: StateFlow<List<Animal>> = animalRepository.allAnimals
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filtered animals based on city selection
    val filteredAnimals: StateFlow<List<Animal>> = combine(allAnimals, _selectedCity) { animals, city ->
        if (city == "Todas") {
            animals
        } else {
            animals.filter { it.location.equals(city, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // List of cities derived from animals + "Todas" and preloaded cities
    val availableCities: StateFlow<List<String>> = allAnimals.map { animals ->
        val list = animals.map { it.location.trim() }.distinct().sorted()
        listOf("Todas") + list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("Todas", "Buenos Aires", "Córdoba", "Rosario", "Mendoza", "Salta"))

    // Exposed conversation list
    val conversations: StateFlow<List<ChatHeader>> = messageRepository.allMessages
        .map { messages ->
            messages.groupBy { it.animalId to it.partnerName }
                .map { (key, msgs) ->
                    val lastMsg = msgs.maxByOrNull { it.timestamp }!!
                    ChatHeader(
                        animalId = key.first,
                        partnerName = key.second,
                        animalName = lastMsg.animalName,
                        animalImageUrl = lastMsg.animalImageUrl,
                        lastMessage = lastMsg.content,
                        lastMessageTimestamp = lastMsg.timestamp,
                        lastMessageIsMine = lastMsg.isMine
                    )
                }
                .sortedByDescending { it.lastMessageTimestamp }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Current active chat messages list
    val activeChatMessages: StateFlow<List<Message>> = combine(messageRepository.allMessages, _activeChat) { messages, active ->
        if (active == null) {
            emptyList()
        } else {
            messages.filter { it.animalId == active.first && it.partnerName == active.second }
                .sortedBy { it.timestamp }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Pre-populate if database is empty
        viewModelScope.launch {
            val isDbEmpty = animalRepository.allAnimals.first().isEmpty()
            if (isDbEmpty) {
                preloadAnimals()
            }
        }
    }

    private suspend fun preloadAnimals() {
        val defaultAnimals = listOf(
            Animal(
                name = "Toby",
                breed = "Golden Retriever",
                age = "2 años",
                location = "Buenos Aires",
                description = "Toby es un perro excelente, súper juguetón, cariñoso y con mucha energía para pasear. Ya está castrado, vacunado y desparasitado. Ideal para familias con patio o personas activas.",
                imageUrlsString = "https://images.unsplash.com/photo-1552053831-71594a27632d?q=80&w=600,https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?q=80&w=600,https://images.unsplash.com/photo-1530281700549-e82e7bf110d6?q=80&w=600",
                ownerName = "Lucía Gómez",
                ownerPhone = "+54911223344",
                isMine = false
            ),
            Animal(
                name = "Luna",
                breed = "Siamés",
                age = "1 año",
                location = "Córdoba",
                description = "Luna es muy tranquila y compañera. Le encanta dormir al sol y jugar con pelotitas de lana. Se lleva bien con otros gatos y está lista para encontrar un hogar responsable.",
                imageUrlsString = "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?q=80&w=600,https://images.unsplash.com/photo-1573865526739-10659fec78a5?q=80&w=600,https://images.unsplash.com/photo-1533738363-b7f9aef128ce?q=80&w=600",
                ownerName = "Carlos Pérez",
                ownerPhone = "+549351445566",
                isMine = false
            ),
            Animal(
                name = "Milo",
                breed = "Cocker Spaniel",
                age = "3 años",
                location = "Rosario",
                description = "Milo es vital y alegre. Ama correr en el parque y jugar a la pelota. Es súper sociable con otros perritos. Se entrega con libreta sanitaria al día.",
                imageUrlsString = "https://images.unsplash.com/photo-1543466835-00a7907e9de1?q=80&w=600,https://images.unsplash.com/photo-1598133894008-61f7fdb8cc3a?q=80&w=600",
                ownerName = "Sofía Díaz",
                ownerPhone = "+549341556677",
                isMine = false
            ),
            Animal(
                name = "Simba",
                breed = "Mestizo",
                age = "5 meses",
                location = "Mendoza",
                description = "Simba es un cachorrito sumamente dulce y mimoso. Lo rescatamos de la calle y ahora busca un hogar donde le den mucho amor. Usa el arenero perfectamente.",
                imageUrlsString = "https://images.unsplash.com/photo-1519052537078-e6302a4968d4?q=80&w=600,https://images.unsplash.com/photo-1495360010541-f48722b34f7d?q=80&w=600",
                ownerName = "Mariano Torres",
                ownerPhone = "+549261889900",
                isMine = false
            ),
            Animal(
                name = "Duquesa",
                breed = "Conejo Cabeza de León",
                age = "8 meses",
                location = "Salta",
                description = "Duquesa es dócil e ideal para espacios interiores o patios pequeños. Come heno y verduras frescas cotidianamente. Busca un dueño que entienda sobre el cuidado de conejitos.",
                imageUrlsString = "https://images.unsplash.com/photo-1585110396000-c9ffd4e4b308?q=80&w=600,https://images.unsplash.com/photo-1592194996308-7b43878e84a6?q=80&w=600",
                ownerName = "Hernán Horquín",
                ownerPhone = "+549387445588",
                isMine = true // This is the current user's pet for demonstration!
            )
        )

        for (animal in defaultAnimals) {
            animalRepository.insertAnimal(animal)
        }
    }

    // Setters for UI
    fun selectTab(tabIndex: Int) {
        _currentTab.value = tabIndex
        _selectedAnimal.value = null
        _activeChat.value = null
    }

    fun selectAnimal(animal: Animal?) {
        _selectedAnimal.value = animal
    }

    fun selectChat(animalId: Int, partnerName: String?) {
        if (partnerName == null) {
            _activeChat.value = null
        } else {
            _activeChat.value = Pair(animalId, partnerName)
            _currentTab.value = 2 // Switch tab directly to Messages
            _selectedAnimal.value = null // Close detail screen
        }
    }

    fun setCityFilter(city: String) {
        _selectedCity.value = city
    }

    // Add Animal flow
    fun uploadAnimal(name: String, breed: String, age: String, location: String, description: String, imageUrls: List<String>) {
        viewModelScope.launch {
            val imgString = imageUrls.filter { it.isNotBlank() }.joinToString(",")
            val newAnimal = Animal(
                name = name,
                breed = breed,
                age = age,
                location = location,
                description = description,
                imageUrlsString = imgString,
                ownerName = "Tú",
                ownerPhone = "+54911000000",
                isMine = true
            )
            animalRepository.insertAnimal(newAnimal)
            // Select Home Tab to show the uploaded pet
            _selectedCity.value = "Todas"
            _currentTab.value = 0
        }
    }

    // Message flow
    fun sendMessage(animalId: Int, animalName: String, imageUrl: String, partnerName: String, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            val userMsg = Message(
                animalId = animalId,
                animalName = animalName,
                animalImageUrl = imageUrl,
                partnerName = partnerName,
                content = content,
                isMine = true
            )
            messageRepository.insertMessage(userMsg)

            // Trigger automated friendly responses from the owner
            triggerAutoReply(animalId, animalName, imageUrl, partnerName, content)
        }
    }

    private fun triggerAutoReply(animalId: Int, animalName: String, imageUrl: String, partnerName: String, userMessage: String) {
        viewModelScope.launch {
            delay(1500) // 1.5s delay for realistic chatting effect!

            val replyText = when (animalName) {
                "Toby" -> {
                    if (userMessage.contains("hola", ignoreCase = true)) {
                        "¡Hola! Sí, Toby todavía está en adopción. Es súper bueno y compañero de verdad. ¿De dónde sos? ¿Tenés patio en tu casa?"
                    } else if (userMessage.contains("adoptar", ignoreCase = true) || userMessage.contains("requisitos", ignoreCase = true)) {
                        "¡Qué lindo! Los requisitos son fundamentalmente compromiso, amor, castrarlo si hiciera falta (pero ya está castrado) y que nos vayas mandando fotos para saber cómo está. ¿Te gustaría venir a conocerlo?"
                    } else {
                        "¡Hola! Gracias de corazón por interesarte en él. Es un perrito excelente. Si te parece bien, podemos agendar un día de estos para que vengas a pasearlo en Buenos Aires y se conozcan."
                    }
                }
                "Luna" -> {
                    "¡Hola! Sí, mi gatita Luna sigue disponible. Es muy tranquila y dulce. ¿Vivís en departamento? Si querés te paso mi contacto para que coordinemos."
                }
                "Milo" -> {
                    "¡Buenas! Milo está disponible y con muchas ganas de tener una nueva familia. Tiene muchísima energía y es muy fiel. ¿Tenés otras mascotas en casa?"
                }
                "Simba" -> {
                    "¡Hola, qué alegría tu mensaje! Simba es re chiquito, súper ronronero. Sí, está listo para irse a su nuevo hogar en Mendoza. ¿Te gustaría buscarlo este finde?"
                }
                else -> {
                    "¡Hola! Muchas gracias por escribir. Sí, sigue buscando adopción responsable. Contame un poco sobre vos, ¿vivís en casa o departamento?"
                }
            }

            val systemMsg = Message(
                animalId = animalId,
                animalName = animalName,
                animalImageUrl = imageUrl,
                partnerName = partnerName,
                content = replyText,
                isMine = false
            )
            messageRepository.insertMessage(systemMsg)
        }
    }
}

class AppViewModelFactory(
    private val animalRepository: AnimalRepository,
    private val messageRepository: MessageRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppViewModel(animalRepository, messageRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
