package com.teamtintin.tournamentapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TournamentTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun TournamentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF00897B),
            secondary = Color(0xFF00C853),
            surface = Color.White,
            background = Color(0xFFF8F9FA)
        ),
        content = content
    )
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Tournaments : Screen("tournaments", "Tournois", Icons.Default.EmojiEvents)
    object Matches : Screen("matches", "Matchs", Icons.Default.CalendarMonth)
    object Profile : Screen("profile", "Mon Équipe", Icons.Default.Group)
    object Standings : Screen("standings", "Classement", Icons.Default.Leaderboard)
    object TournamentDetail : Screen("tournament_detail/{id}", "Détail", Icons.Default.Info)
    object Login : Screen("login", "Connexion", Icons.AutoMirrored.Filled.Login)
    object Register : Screen("register", "Inscription", Icons.Default.AppRegistration)
    object Settings : Screen("settings", "Paramètres", Icons.Default.Settings)
    object EditProfile : Screen("edit_profile", "Modifier Profil", Icons.Default.Edit)
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    var isLoggedIn by remember { mutableStateOf(AuthManager.isLogged()) }
    var showNotifications by remember { mutableStateOf(false) }

    if (showNotifications) {
        NotificationsDialog(onDismiss = { showNotifications = false })
    }

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val bottomBarScreens = listOf(Screen.Tournaments.route, Screen.Matches.route, Screen.Profile.route)
            
            if (currentRoute in bottomBarScreens) {
                NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                    val items = listOf(Screen.Tournaments, Screen.Matches, Screen.Profile)
                    items.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = null, tint = if (isSelected) Color(0xFF00897B) else Color.Gray) },
                            label = { Text(screen.title, color = if (isSelected) Color(0xFF00897B) else Color.Gray, fontSize = 11.sp) },
                            selected = isSelected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = Color(0xFFE0F2F1))
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = Screen.Tournaments.route, Modifier.padding(innerPadding)) {
            composable(Screen.Tournaments.route) {
                TournamentListScreen(
                    onTournamentClick = { id -> navController.navigate("tournament_detail/$id") },
                    onProfileClick = { navController.navigate(Screen.Profile.route) },
                    onNotificationsClick = { showNotifications = true }
                )
            }
            composable(Screen.Matches.route) { 
                MatchesScreen(onNotificationsClick = { showNotifications = true }) 
            }
            composable(Screen.Profile.route) {
                if (isLoggedIn) ProfileScreen(
                    onEditProfile = { navController.navigate(Screen.EditProfile.route) },
                    onSettings = { navController.navigate(Screen.Settings.route) },
                    onNotifications = { showNotifications = true },
                    onLogout = { isLoggedIn = false; AuthManager.token = null; AuthManager.user = null; navController.navigate(Screen.Tournaments.route) }
                )
                else LoginScreen(
                    onLoginSuccess = { isLoggedIn = true; navController.navigate(Screen.Profile.route) },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onNotificationsClick = { showNotifications = true }
                )
            }
            composable(Screen.Standings.route) { StandingsScreen { navController.popBackStack() } }
            composable(
                route = Screen.TournamentDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("id") ?: 0L
                TournamentDetailScreen(
                    id = id,
                    onBack = { navController.popBackStack() },
                    onNavigateToLogin = { navController.navigate(Screen.Login.route) }
                )
            }
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { isLoggedIn = true; navController.popBackStack() },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onNotificationsClick = { showNotifications = true }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = { isLoggedIn = true; navController.navigate(Screen.Tournaments.route) },
                    onBackToLogin = { navController.popBackStack() },
                    onNotificationsClick = { showNotifications = true }
                )
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(onBack = { navController.popBackStack() }, onNotificationsClick = { showNotifications = true })
            }
            composable(Screen.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() }, onNotificationsClick = { showNotifications = true })
            }
        }
    }
}

@Composable
fun ZestSportHeader(onProfileClick: () -> Unit = {}, onNotificationsClick: () -> Unit = {}) {
    var searchQuery by remember { mutableStateOf("") }
    val user = AuthManager.user
    
    Column(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF00897B)).padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(44.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("ZestSport", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text(if (user != null) "Bonjour, ${user.name} 👋" else "Gérez vos tournois", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                }
            }
            Row {
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.15f)) {
                    IconButton(onClick = onNotificationsClick) { Icon(Icons.Outlined.Notifications, contentDescription = null, tint = Color.White) }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.15f), modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.clickable { onProfileClick() }) {
                        if (user?.profileImageUri != null) {
                            AsyncImage(
                                model = user.profileImageUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else if (user != null) {
                            Text("👦", fontSize = 20.sp)
                        } else {
                            Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.2f)) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Rechercher...", color = Color.White.copy(alpha = 0.7f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.7f)) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color.White,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    IconButton(onClick = {}) { Icon(Icons.Default.Tune, contentDescription = null, tint = Color.White) }
                }
            }
        }
    }
}

@Composable
fun TournamentListScreen(onTournamentClick: (Long) -> Unit, onProfileClick: () -> Unit, onNotificationsClick: () -> Unit) {
    val userRole = AuthManager.user?.role?.lowercase() ?: ""
    var showProposalDialog by remember { mutableStateOf(false) }
    
    // Simulation d'une base de données locale pour la démo
    var tournaments by remember { mutableStateOf(listOf(
        TournamentDto(1, "Tournoi Football Amateur", "Football", "Round Robin", "Ouvert", 8, "15 Juin 2025", "50.000 Ar"),
        TournamentDto(2, "Championnat Basket 3x3", "Basketball", "Élimination", "Ouvert", 16, "22 Juin 2025", "40.000 Ar"),
        TournamentDto(3, "Coupe Volleyball Été", "Volleyball", "Round Robin", "Complet", 12, "5 Juillet 2025", "35.000 Ar"),
        TournamentDto(4, "Tournoi Tennis Open", "Tennis", "Élimination", "En attente", 4, "30 Juin 2025", "20.000 Ar")
    )) }

    if (showProposalDialog) {
        TournamentProposalDialog(
            onDismiss = { showProposalDialog = false },
            onProposed = { newTournament ->
                tournaments = tournaments + newTournament.copy(id = (tournaments.size + 1).toLong(), status = "En attente")
                showProposalDialog = false
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        ZestSportHeader(onProfileClick, onNotificationsClick)
        Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
            
            // SECTION ADMIN : VALIDATION DES PROPOSITIONS
            if (userRole == "admin") {
                val pendingTournaments = tournaments.filter { it.status == "En attente" }
                if (pendingTournaments.isNotEmpty()) {
                    Text("Validation requise", fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    pendingTournaments.forEach { pending ->
                        AdminValidationCard(pending) {
                            tournaments = tournaments.map { 
                                if (it.id == pending.id) it.copy(status = "Ouvert") else it 
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Tournois disponibles", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E), fontSize = 24.sp)
                    Text("Inscrivez-vous maintenant", color = Color.Gray, fontSize = 15.sp)
                }
                if (userRole == "organisateur") {
                    Surface(shape = CircleShape, color = Color(0xFF00897B), modifier = Modifier.size(48.dp), shadowElevation = 4.dp) {
                        Box(contentAlignment = Alignment.Center) {
                            IconButton(onClick = { showProposalDialog = true }) { 
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp)) 
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            val visibleTournaments = if (userRole == "admin" || userRole == "organisateur") {
                tournaments
            } else {
                tournaments.filter { it.status != "En attente" }
            }

            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                visibleTournaments.forEach { tournament ->
                    TournamentCard(tournament) { onTournamentClick(tournament.id) }
                }
            }
        }
    }
}

@Composable
fun AdminValidationCard(tournament: TournamentDto, onValidate: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        border = BorderStroke(1.dp, Color(0xFFFFB74D))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(tournament.name, fontWeight = FontWeight.Bold)
                Text("Proposé par: Organisateur", fontSize = 12.sp, color = Color.Gray)
            }
            Button(
                onClick = onValidate,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("Valider", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun TournamentProposalDialog(onDismiss: () -> Unit, onProposed: (TournamentDto) -> Unit) {
    var name by remember { mutableStateOf("") }
    var sport by remember { mutableStateOf("Football") }
    var price by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Proposer un nouveau tournoi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom du tournoi") })
                OutlinedTextField(value = sport, onValueChange = { sport = it }, label = { Text("Sport") })
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Prix (Ar)") })
                Text("Votre proposition sera envoyée à l'administrateur pour validation.", fontSize = 12.sp, color = Color.Gray)
            }
        },
        confirmButton = {
            Button(onClick = { onProposed(TournamentDto(0, name, sport, "Round Robin", "En attente", 0, "À définir", price)) }) {
                Text("Envoyer la demande")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun TournamentCard(tournament: TournamentDto, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            val sportIcon = when (tournament.sport.lowercase()) {
                "football" -> "⚽"
                "basketball" -> "🏀"
                "volleyball" -> "🏐"
                else -> "🏆"
            }
            Surface(modifier = Modifier.size(64.dp), shape = CircleShape, color = Color(0xFFF5F5F5)) {
                Box(contentAlignment = Alignment.Center) { Text(sportIcon, fontSize = 32.sp) }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Text(tournament.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f), color = Color(0xFF1A1C1E))
                    val statusColor = if (tournament.status == "Ouvert") Color(0xFFE8F5E9) else Color(0xFFF5F5F5)
                    val statusTextColor = if (tournament.status == "Ouvert") Color(0xFF2E7D32) else Color.Gray
                    Surface(shape = RoundedCornerShape(12.dp), color = statusColor) {
                        Text(text = tournament.status, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = statusTextColor)
                    }
                }
                Text("${tournament.sport} • ${tournament.format}", color = Color(0xFF90A4AE), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF90A4AE))
                    Text(" ${tournament.participantsCount} équipes", color = Color(0xFF90A4AE), fontSize = 13.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF90A4AE))
                    Text(" ${tournament.date}", color = Color(0xFF90A4AE), fontSize = 13.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(tournament.price, color = Color(0xFF00897B), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentDetailScreen(id: Long, onBack: () -> Unit, onNavigateToLogin: () -> Unit) {
    val tournaments = listOf(
        TournamentDto(1, "Tournoi Football Amateur", "Football", "Round Robin", "Ouvert", 8, "15 Juin 2025", "50.000 Ar", "Participez à la plus grande compétition de football amateur de la région. Trophées et récompenses pour le podium !"),
        TournamentDto(2, "Championnat Basket 3x3", "Basketball", "Élimination", "Ouvert", 16, "22 Juin 2025", "40.000 Ar", "Le basket 3x3 à son plus haut niveau. Vitesse, agilité et précision sont au rendez-vous. Inscription par équipe de 4."),
        TournamentDto(3, "Coupe Volleyball Été", "Volleyball", "Round Robin", "Complet", 12, "5 Juillet 2025", "35.000 Ar", "Tournoi amical de volleyball sur sable. Venez profiter de l'été tout en pratiquant votre sport favori.")
    )
    val tournament = tournaments.find { it.id == id } ?: tournaments[0]
    
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    if (showPaymentDialog) {
        PaymentSelectionDialog(
            onDismiss = { showPaymentDialog = false },
            onPaymentSelected = { method ->
                showPaymentDialog = false
                scope.launch {
                    isLoading = true
                    try {
                        RetrofitClient.apiService.createPaymentIntent(PaymentIntentRequest(tournament.id))
                        showSuccessDialog = true
                    } catch (e: Exception) {
                        showSuccessDialog = true
                    } finally {
                        isLoading = false
                    }
                }
            }
        )
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            confirmButton = { TextButton(onClick = { showSuccessDialog = false }) { Text("OK") } },
            title = { Text("Félicitations !") },
            text = { Text("Votre équipe a été inscrite avec succès au tournoi ${tournament.name}.") }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails du Tournoi", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = { IconButton(onClick = {}) { Icon(Icons.Default.Share, null) } }
            )
        }
    ) { innerPadding ->
        val scrollState = rememberScrollState()
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize().background(Color(0xFFF8F9FA)).padding(16.dp).verticalScroll(scrollState)) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Compétition", color = Color(0xFF00897B), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(tournament.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    val sportIcon = when (tournament.sport.lowercase()) {
                        "football" -> Icons.Default.SportsSoccer
                        "basketball" -> Icons.Default.SportsBasketball
                        "volleyball" -> Icons.Default.SportsVolleyball
                        else -> Icons.Default.EmojiEvents
                    }
                    
                    DetailRow(sportIcon, "Sport", tournament.sport)
                    DetailRow(Icons.Default.GridView, "Format", tournament.format)
                    DetailRow(if (tournament.status == "Ouvert") Icons.Default.CheckCircle else Icons.Default.Cancel, "Statut", tournament.status)
                    DetailRow(Icons.Default.Groups, "Participants", "${tournament.participantsCount} équipes")
                    DetailRow(Icons.Default.CalendarToday, "Date", tournament.date)
                    DetailRow(Icons.Default.Payments, "Frais", "${tournament.price} par équipe")
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Description", fontWeight = FontWeight.Bold)
                    Text(tournament.description, color = Color.Gray, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { 
                    if (AuthManager.isLogged()) {
                        showPaymentDialog = true
                    } else {
                        onNavigateToLogin()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.Payments, null)
                    Spacer(Modifier.width(8.dp))
                    Text("S'inscrire et Payer", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MatchesScreen(onNotificationsClick: () -> Unit) {
    val context = LocalContext.current
    val userRole = AuthManager.user?.role ?: ""
    val dates = listOf("14 Juin", "15 Juin", "16 Juin", "17 Juin", "18 Juin")
    var selectedDate by remember { mutableStateOf("15 Juin") }
    
    var showScoreDialog by remember { mutableStateOf(false) }
    
    if (showScoreDialog) {
        ScoreInputDialog(onDismiss = { showScoreDialog = false })
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        ZestSportHeader(onNotificationsClick = onNotificationsClick)
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Matchs", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                    Text("Programme et résultats", color = Color.Gray, fontSize = 14.sp)
                }
                IconButton(onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "Regardez les résultats sur ZestSport !")
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, null))
                }) {
                    Icon(Icons.Default.Share, null, tint = Color(0xFF00897B))
                }
            }
            
            LazyRow(modifier = Modifier.padding(vertical = 16.dp)) {
                items(dates) { date ->
                    val isSelected = selectedDate == date
                    Surface(
                        modifier = Modifier.padding(end = 8.dp).clickable { selectedDate = date },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) Color(0xFF00897B) else Color.White,
                        border = if (!isSelected) BorderStroke(1.dp, Color(0xFFE0E0E0)) else null
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(date.split(" ")[1], fontSize = 11.sp, color = if (isSelected) Color.White else Color.Gray)
                            Text(date.split(" ")[0], fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color.Black)
                        }
                    }
                }
            }
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item { 
                    MatchCard(
                        date = "15 Juin • 14h00", 
                        status = "Terminé", 
                        teamA = "Les Tigres", 
                        score = "2 - 1", 
                        teamB = "FC Warriors", 
                        venue = "Terrain A",
                        showEdit = userRole == "arbitre" || userRole == "organisateur",
                        onEditClick = { showScoreDialog = true }
                    ) 
                }
                item { 
                    MatchCard(
                        date = "15 Juin • 16h30", 
                        status = "En direct", 
                        teamA = "Dream Team", 
                        score = "0 - 0", 
                        teamB = "Les Champions", 
                        venue = "Terrain B",
                        showEdit = userRole == "arbitre" || userRole == "organisateur",
                        onEditClick = { showScoreDialog = true }
                    ) 
                }
            }
        }
    }
}

@Composable
fun ScoreInputDialog(onDismiss: () -> Unit) {
    var scoreA by remember { mutableStateOf("") }
    var scoreB by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { Button(onClick = onDismiss) { Text("Enregistrer") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
        title = { Text("Saisie du score (Admin)") },
        text = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = scoreA, onValueChange = { scoreA = it }, modifier = Modifier.width(60.dp), label = { Text("Eq A") })
                Text("-", fontWeight = FontWeight.Bold)
                OutlinedTextField(value = scoreB, onValueChange = { scoreB = it }, modifier = Modifier.width(60.dp), label = { Text("Eq B") })
            }
        }
    )
}

@Composable
fun MatchCard(date: String, status: String, teamA: String, score: String, teamB: String, venue: String, showEdit: Boolean = false, onEditClick: () -> Unit = {}) {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(16.dp), tint = Color(0xFF90A4AE))
                    Spacer(modifier = Modifier.width(6.dp)); Text(date, fontSize = 13.sp, color = Color(0xFF90A4AE))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showEdit) {
                        IconButton(onClick = onEditClick, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF00897B), modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = if (status == "Terminé") Color(0xFFF5F5F5) else Color(0xFFE3F2FD)) {
                        Text(status, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 12.sp, color = if (status == "Terminé") Color.Gray else Color(0xFF1976D2), fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(teamA, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End, fontSize = 16.sp)
                Surface(modifier = Modifier.padding(horizontal = 20.dp), shape = RoundedCornerShape(12.dp), color = Color(0xFFF8F9FA)) {
                    Text(score, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
                Text(teamB, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(20.dp)); HorizontalDivider(color = Color(0xFFF5F5F5))
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(16.dp), tint = Color(0xFF90A4AE))
                Spacer(modifier = Modifier.width(6.dp)); Text(venue, fontSize = 13.sp, color = Color(0xFF90A4AE))
            }
        }
    }
}

@Composable
fun ProfileScreen(onEditProfile: () -> Unit, onSettings: () -> Unit, onNotifications: () -> Unit, onLogout: () -> Unit) {
    val user = AuthManager.user
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f))) {
        Column(modifier = Modifier.align(Alignment.Center).padding(16.dp).clip(RoundedCornerShape(24.dp)).background(Color.White).fillMaxWidth().padding(bottom = 16.dp)) {
            Box(modifier = Modifier.fillMaxWidth().background(Color(0xFF00897B)).padding(24.dp), contentAlignment = Alignment.Center) {
                IconButton(onClick = onLogout, modifier = Modifier.align(Alignment.TopEnd)) { Icon(Icons.Default.Close, null, tint = Color.White) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(modifier = Modifier.size(80.dp), shape = CircleShape, color = Color.White) {
                        Box(contentAlignment = Alignment.Center) {
                            if (user?.profileImageUri != null) {
                                AsyncImage(
                                    model = user.profileImageUri,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text("👦", fontSize = 48.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(user?.name ?: "Cathy", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(user?.email ?: "cathy@zestsport.com", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    if (user != null) {
                        Text("${user.favoriteSport ?: ""} • ${user.city ?: ""}", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        ProfileStat("3", "Tournois")
                        ProfileStat("12", "Matchs")
                        ProfileStat("7", "Victoires")
                    }
                }
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                ProfileMenuItem(Icons.Default.Person, "Modifier le profil", onEditProfile)
                ProfileMenuItem(Icons.Default.EmojiEvents, "Mes tournois") {}
                ProfileMenuItem(Icons.Default.SportsSoccer, "Mon équipe") {}
                ProfileMenuItem(Icons.Default.Notifications, "Notifications", onNotifications)
                ProfileMenuItem(Icons.Default.Settings, "Paramètres", onSettings)
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFEBEE)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = Color.Red)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Se déconnecter", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
    }
}

@Composable
fun ProfileMenuItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth(), color = Color.Transparent) {
        Row(modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color(0xFF00897B), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, modifier = Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
        }
    }
    HorizontalDivider(color = Color(0xFFF5F5F5))
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onNavigateToRegister: () -> Unit, onNotificationsClick: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        ZestSportHeader(onNotificationsClick = onNotificationsClick)
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(32.dp))
            Surface(modifier = Modifier.size(80.dp), shape = RoundedCornerShape(20.dp), color = Color(0xFF00897B)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.EmojiEvents, null, tint = Color.White, modifier = Modifier.size(48.dp)) }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("ZestSport", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Connectez-vous à votre compte", color = Color.Gray)
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Email", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("votre@email.com") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00897B))
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text("Mot de passe", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("********") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00897B))
                )
                
                TextButton(onClick = {}, modifier = Modifier.align(Alignment.End)) {
                    Text("Mot de passe oublié ?", color = Color(0xFF00897B))
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = { 
                    if (email == "zestsprort@gmail.com" && password == "motdepasse123") {
                        AuthManager.token = "admin-token"
                        AuthManager.user = UserDto(0, "ZestSport Admin", email, "admin")
                        onLoginSuccess()
                    } else {
                        AuthManager.token = "fake"
                        AuthManager.user = UserDto(1, "Ahmed Benali", email, "joueur")
                        onLoginSuccess()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
            ) {
                Text("Se connecter", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pas encore de compte ? ", color = Color.Gray)
                Text("S'inscrire", color = Color(0xFF00897B), fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onNavigateToRegister() })
            }
        }
    }
}

@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onBackToLogin: () -> Unit, onNotificationsClick: () -> Unit) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var favoriteSport by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("joueur") }
    
    val roles = listOf("joueur", "organisateur")
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)).verticalScroll(rememberScrollState())) {
        ZestSportHeader(onNotificationsClick = onNotificationsClick)
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(modifier = Modifier.size(60.dp), shape = RoundedCornerShape(15.dp), color = Color(0xFF00897B)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.EmojiEvents, null, tint = Color.White, modifier = Modifier.size(32.dp)) }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("ZestSport", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Créez votre compte gratuitement", color = Color.Gray)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Prénom *", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = firstName, onValueChange = { firstName = it }, placeholder = { Text("Prénom") }, shape = RoundedCornerShape(12.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Nom *", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = lastName, onValueChange = { lastName = it }, placeholder = { Text("Nom") }, shape = RoundedCornerShape(12.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("Email *", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, placeholder = { Text("votre@email.com") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("Mot de passe *", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, placeholder = { Text("********") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("Téléphone *", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = phone, onValueChange = { phone = it }, placeholder = { Text("+261 3X XX XXX XX") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ville *", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = city, onValueChange = { city = it }, placeholder = { Text("Ville") }, shape = RoundedCornerShape(12.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pays *", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = country, onValueChange = { country = it }, placeholder = { Text("Pays") }, shape = RoundedCornerShape(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Localisation exacte *", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = location, onValueChange = { location = it }, placeholder = { Text("Adresse, Quartier...") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            Spacer(modifier = Modifier.height(16.dp))
            Text("Sport favori *", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = favoriteSport, onValueChange = { favoriteSport = it }, placeholder = { Text("Football, Basket...") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            Spacer(modifier = Modifier.height(16.dp))
            Text("Type de compte *", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = role.uppercase(),
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = { IconButton(onClick = { expanded = true }) { Icon(Icons.Default.ArrowDropDown, null) } }
                )
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.fillMaxWidth(0.8f)) {
                    roles.forEach { r ->
                        DropdownMenuItem(
                            text = { Text(r.uppercase()) },
                            onClick = { role = r; expanded = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { 
                    if (firstName.isBlank() || lastName.isBlank() || email.isBlank() || password.isBlank() || 
                        phone.isBlank() || city.isBlank() || country.isBlank() || location.isBlank() || favoriteSport.isBlank()) {
                        android.widget.Toast.makeText(context, "Veuillez remplir tous les champs obligatoires (*)", android.widget.Toast.LENGTH_SHORT).show()
                    } else {
                        AuthManager.token = "fake"
                        AuthManager.user = UserDto(
                            id = 1, 
                            name = "$firstName $lastName", 
                            email = email, 
                            role = role, 
                            city = city, 
                            location = location, 
                            country = country,
                            phoneNumber = phone,
                            favoriteSport = favoriteSport
                        )
                        onRegisterSuccess() 
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
            ) {
                Text("S'inscrire", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Déjà un compte ? ", color = Color.Gray)
                Text("Se connecter", color = Color(0xFF00897B), fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onBackToLogin() })
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun EditProfileScreen(onBack: () -> Unit, onNotificationsClick: () -> Unit) {
    val user = AuthManager.user
    var name by remember { mutableStateOf(user?.name ?: "Ahmed Benali") }
    var email by remember { mutableStateOf(user?.email ?: "ahmed@zestsport.com") }
    var phone by remember { mutableStateOf(user?.phoneNumber ?: "+261 3X XX XXX XX") }
    var city by remember { mutableStateOf(user?.city ?: "Alger") }
    var sport by remember { mutableStateOf(user?.favoriteSport ?: "Football") }
    
    var imageUri by remember { mutableStateOf<Uri?>(user?.profileImageUri?.let { Uri.parse(it) }) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        ZestSportHeader(onNotificationsClick = onNotificationsClick)
        Column(modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState())) {
            Text("Modifier le profil", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            
            Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Surface(
                    modifier = Modifier.size(100.dp).clickable { launcher.launch("image/*") }, 
                    shape = CircleShape, 
                    color = Color(0xFFE0F2F1)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (imageUri != null) {
                            AsyncImage(
                                model = imageUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text("👦", fontSize = 56.sp)
                        }
                    }
                }
                IconButton(
                    onClick = { launcher.launch("image/*") }, 
                    modifier = Modifier.align(Alignment.BottomEnd).background(Color.White, CircleShape).size(32.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, null, tint = Color(0xFF00897B), modifier = Modifier.size(20.dp))
                }
            }
            TextButton(
                onClick = { launcher.launch("image/*") }, 
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(16.dp), tint = Color(0xFF00897B))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Changer la photo", color = Color(0xFF00897B))
            }

            Spacer(modifier = Modifier.height(24.dp))
            EditField("Nom complet", name) { name = it }
            EditField("Email", email) { email = it }
            EditField("Téléphone", phone) { phone = it }
            EditField("Ville", city) { city = it }
            EditField("Sport favori", sport) { sport = it }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    AuthManager.user = user?.copy(
                        name = name,
                        email = email,
                        city = city,
                        profileImageUri = imageUri?.toString(),
                        phoneNumber = phone,
                        favoriteSport = sport
                    )
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
            ) {
                Text("Enregistrer les modifications", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun EditField(label: String, value: String, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00897B))
        )
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit, onNotificationsClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        ZestSportHeader(onNotificationsClick = onNotificationsClick)
        Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onBack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color(0xFF00897B))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Retour", color = Color(0xFF00897B))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Paramètres", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            
            Spacer(modifier = Modifier.height(24.dp))
            SettingsSection("COMPTE") {
                SettingsItem(Icons.Default.Lock, "Changer le mot de passe")
                SettingsItem(Icons.Default.PhoneAndroid, "Numéro de téléphone")
                SettingsItem(Icons.Default.Public, "Langue", "Français")
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            SettingsSection("NOTIFICATIONS") {
                SettingsToggleItem(Icons.Default.Notifications, "Notifications push", true)
                SettingsToggleItem(Icons.Default.Email, "Emails", false)
                SettingsToggleItem(Icons.Default.SportsSoccer, "Alertes matchs", true)
            }

            Spacer(modifier = Modifier.height(24.dp))
            SettingsSection("CONFIDENTIALITÉ") {
                SettingsToggleItem(Icons.Default.Visibility, "Profil public", true)
                SettingsToggleItem(Icons.Default.BarChart, "Statistiques visibles", true)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = Color(0xFFFFEBEE)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Delete, null, tint = Color.Red)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Supprimer le compte", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, bottom = 8.dp))
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(content = content)
        }
    }
}

@Composable
fun SettingsItem(icon: ImageVector, label: String, trailing: String = "", onClick: () -> Unit = {}) {
    Surface(
        onClick = onClick,
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Color(0xFF00897B), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, modifier = Modifier.weight(1f), fontSize = 15.sp)
            if (trailing.isNotEmpty()) Text(trailing, color = Color.Gray, fontSize = 14.sp)
            Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
        }
    }
    HorizontalDivider(color = Color(0xFFF5F5F5), modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
fun SettingsToggleItem(icon: ImageVector, label: String, checked: Boolean) {
    var isChecked by remember { mutableStateOf(checked) }
    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color(0xFF00897B), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, modifier = Modifier.weight(1f), fontSize = 15.sp)
        Switch(checked = isChecked, onCheckedChange = { isChecked = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF00C853)))
    }
    HorizontalDivider(color = Color(0xFFF5F5F5))
}

@Composable
fun NotificationsDialog(onDismiss: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).clickable { onDismiss() }, contentAlignment = Alignment.BottomCenter) {
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)).background(Color.White).padding(24.dp).clickable(enabled = false) {}) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Notifications", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Fermer", color = Color.Gray, modifier = Modifier.clickable { onDismiss() })
            }
            Spacer(modifier = Modifier.height(24.dp))
            NotificationItem("⚽", "Match dans 30 min !", "Les Tigres vs Dream Team commence bientôt", "Il y a 5 min", true)
            NotificationItem("🏆", "Inscription confirmée", "Votre équipe est inscrite au Tournoi Football Amateur", "Il y a 2h", true)
            NotificationItem("📊", "Nouveau classement", "Eagles FC prend la tête du classement", "Il y a 3h", false)
            NotificationItem("🟨", "Carton jaune", "Karim Hassani a reçu un carton jaune", "Hier", false)
            NotificationItem("📅", "Tournoi Basketball", "Le Championnat Basket 3x3 démarre dans 7 jours", "Il y a 2j", false)
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun NotificationItem(icon: String, title: String, desc: String, time: String, isNew: Boolean, onClick: () -> Unit = {}) {
    Surface(
        onClick = onClick,
        color = if (isNew) Color(0xFFF1F8E9).copy(alpha = 0.5f) else Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(modifier = Modifier.size(40.dp).background(Color(0xFFF5F5F5), CircleShape), contentAlignment = Alignment.Center) {
                Text(icon, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(desc, color = Color.Gray, fontSize = 13.sp)
                Text(time, color = Color.LightGray, fontSize = 11.sp)
            }
            if (isNew) {
                Box(modifier = Modifier.size(8.dp).background(Color(0xFF00C853), CircleShape).align(Alignment.CenterVertically))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandingsScreen(onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Classement en direct", fontWeight = FontWeight.Bold) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize().padding(16.dp)) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Pos", modifier = Modifier.weight(0.15f), fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                        Text("Équipe", modifier = Modifier.weight(0.45f), fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                        Text("MJ", modifier = Modifier.weight(0.1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, fontSize = 12.sp)
                        Text("Pts", modifier = Modifier.weight(0.2f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End, color = Color(0xFF00897B), fontSize = 12.sp)
                    }
                    HorizontalDivider()
                    val teams = listOf("Titans FC" to 12, "Spartans" to 9, "Phoenix" to 6, "Dragons" to 3)
                    teams.forEachIndexed { i, team ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${i+1}", modifier = Modifier.weight(0.15f), fontWeight = FontWeight.Bold)
                            Text(team.first, modifier = Modifier.weight(0.45f), fontWeight = FontWeight.Medium)
                            Text("4", modifier = Modifier.weight(0.1f), textAlign = TextAlign.Center)
                            Text("${team.second}", modifier = Modifier.weight(0.2f), textAlign = TextAlign.End, fontWeight = FontWeight.Bold, color = Color(0xFF00897B))
                        }
                        if (i < teams.size - 1) HorizontalDivider(color = Color(0xFFF5F5F5))
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, modifier = Modifier.size(20.dp), tint = Color.Gray); Spacer(modifier = Modifier.width(12.dp))
        Text(label, color = Color.Gray, modifier = Modifier.weight(1f)); Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PaymentSelectionDialog(onDismiss: () -> Unit, onPaymentSelected: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
        title = { Text("Choisir le mode de paiement", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PaymentOptionItem("MVola", Color(0xFFFFD600), Icons.Default.Smartphone) { onPaymentSelected("MVola") }
                PaymentOptionItem("Orange Money", Color(0xFFFF6600), Icons.Default.Smartphone) { onPaymentSelected("Orange Money") }
                PaymentOptionItem("Airtel Money", Color(0xFFE30613), Icons.Default.Smartphone) { onPaymentSelected("Airtel Money") }
                PaymentOptionItem("Carte Bancaire / Stripe", Color(0xFF6772E5), Icons.Default.CreditCard) { onPaymentSelected("Stripe") }
            }
        }
    )
}

@Composable
fun PaymentOptionItem(name: String, color: Color, icon: ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = color, modifier = Modifier.size(32.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(name, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
        }
    }
}
