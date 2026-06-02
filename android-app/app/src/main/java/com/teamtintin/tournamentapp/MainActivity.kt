package com.teamtintin.tournamentapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet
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
    object Login : Screen("login", "Connexion", Icons.Default.Login)
    object Register : Screen("register", "Inscription", Icons.Default.AppRegistration)
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    var isLoggedIn by remember { mutableStateOf(AuthManager.isLogged()) }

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
                    onProfileClick = { navController.navigate(Screen.Profile.route) }
                )
            }
            composable(Screen.Matches.route) { MatchesScreen() }
            composable(Screen.Profile.route) {
                if (isLoggedIn) ProfileScreen()
                else LoginScreen(
                    onLoginSuccess = { isLoggedIn = true; navController.navigate(Screen.Profile.route) },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                )
            }
            composable(Screen.Standings.route) { StandingsScreen { navController.popBackStack() } }
            composable(
                route = Screen.TournamentDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("id") ?: 0L
                TournamentDetailScreen(id) { navController.popBackStack() }
            }
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { isLoggedIn = true; navController.popBackStack() },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = { isLoggedIn = true; navController.navigate(Screen.Tournaments.route) },
                    onBackToLogin = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun ZestSportHeader(onProfileClick: () -> Unit = {}) {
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
                    Text(if (user != null) "Salut, ${user.name}" else "Gérez vos tournois", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                }
            }
            Row {
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.15f)) {
                    IconButton(onClick = {}) { Icon(Icons.Outlined.Notifications, contentDescription = null, tint = Color.White) }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.15f), modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.clickable { onProfileClick() }) {
                        if (user != null) {
                            Text(if (user.role == "joueur") "🐯" else "👤", fontSize = 20.sp)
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
fun TournamentListScreen(onTournamentClick: (Long) -> Unit, onProfileClick: () -> Unit) {
    val userRole = AuthManager.user?.role ?: ""
    val tournaments = listOf(
        TournamentDto(1, "Tournoi Football Amateur", "Football", "Round Robin", "Ouvert", 8, "15 Juin 2025", "50€"),
        TournamentDto(2, "Championnat Basket 3x3", "Basketball", "Élimination", "Ouvert", 16, "22 Juin 2025", "40€"),
        TournamentDto(3, "Coupe Volleyball Été", "Volleyball", "Round Robin", "Complet", 12, "5 Juillet 2025", "35€")
    )

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        ZestSportHeader(onProfileClick)
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Tournois disponibles", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E), fontSize = 24.sp)
                    Text("Inscrivez-vous maintenant", color = Color.Gray, fontSize = 15.sp)
                }
                // SEUL L'ORGANISATEUR PEUT VOIR LE BOUTON AJOUTER
                if (userRole == "organisateur") {
                    Surface(shape = CircleShape, color = Color(0xFF00897B), modifier = Modifier.size(48.dp), shadowElevation = 4.dp) {
                        Box(contentAlignment = Alignment.Center) {
                            IconButton(onClick = { /* Action ajout tournoi */ }) { 
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp)) 
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                items(tournaments) { tournament ->
                    TournamentCard(tournament) { onTournamentClick(tournament.id) }
                }
            }
        }
    }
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
                    Text("${tournament.price} Ar", color = Color(0xFF00897B), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentDetailScreen(id: Long, onBack: () -> Unit) {
    var showSuccessDialog by remember { mutableStateOf(false) }
    
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            confirmButton = { TextButton(onClick = { showSuccessDialog = false }) { Text("OK") } },
            title = { Text("Félicitations !") },
            text = { Text("Votre équipe a été inscrite avec succès au tournoi.") }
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
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize().background(Color(0xFFF8F9FA)).padding(16.dp).verticalScroll(rememberScrollState())) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Compétition", color = Color(0xFF00897B), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Tournoi Football Amateur", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    DetailRow(Icons.Default.SportsSoccer, "Sport", "Football")
                    DetailRow(Icons.Default.GridView, "Format", "Round Robin")
                    DetailRow(Icons.Default.CheckCircle, "Statut", "Ouvert")
                    DetailRow(Icons.Default.Groups, "Inscrits", "8 / 12 équipes")
                    DetailRow(Icons.Default.CalendarToday, "Date", "15 Juin 2025")
                    DetailRow(Icons.Default.Payments, "Frais", "50.000 Ar par équipe")
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Description", fontWeight = FontWeight.Bold)
                    Text("Participez à la plus grande compétition de football amateur de la région. Trophées et récompenses pour le podium !", color = Color.Gray, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { if (AuthManager.isLogged()) showSuccessDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
            ) {
                Icon(Icons.Default.Payments, null)
                Spacer(Modifier.width(8.dp))
                Text("Payer l'inscription (Stripe)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MatchesScreen() {
    val context = LocalContext.current
    val userRole = AuthManager.user?.role ?: ""
    val dates = listOf("14 Juin", "15 Juin", "16 Juin", "17 Juin", "18 Juin")
    var selectedDate by remember { mutableStateOf("15 Juin") }
    
    var showScoreDialog by remember { mutableStateOf(false) }
    
    if (showScoreDialog) {
        ScoreInputDialog(onDismiss = { showScoreDialog = false })
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        ZestSportHeader()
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
            
            // Calendar strip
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
                item { 
                    Text("Galerie photos", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                    LazyRow {
                        items(3) { 
                            Card(modifier = Modifier.size(100.dp).padding(end = 8.dp), shape = RoundedCornerShape(8.dp)) {
                                Box(Modifier.fillMaxSize().background(Color.LightGray), contentAlignment = Alignment.Center) { Icon(Icons.Default.Image, null) }
                            }
                        }
                    }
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
fun ProfileScreen() {
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        ZestSportHeader()
        Column(modifier = Modifier.padding(16.dp)) {
            Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.background(Brush.verticalGradient(colors = listOf(Color(0xFFFE512E), Color(0xFFF09819)))).padding(vertical = 32.dp, horizontal = 24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(modifier = Modifier.size(90.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                        Box(contentAlignment = Alignment.Center) { Text("🐯", fontSize = 56.sp) }
                    }
                    Spacer(modifier = Modifier.height(16.dp)); Text("Les Tigres", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        TeamStatItem("2", "Victoires")
                        TeamStatItem("0", "Nuls")
                        TeamStatItem("1", "Défaites")
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Effectif (5)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                TextButton(onClick = {}) { Text("+ Ajouter", color = Color(0xFF00897B), fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Column {
                    PlayerItem("1", "Ahmed Benali", "Gardien", "0 buts", "1")
                    HorizontalDivider(color = Color(0xFFF5F5F5), modifier = Modifier.padding(horizontal = 16.dp))
                    PlayerItem("5", "Karim Hassani", "Défenseur", "2 buts", "2")
                    HorizontalDivider(color = Color(0xFFF5F5F5), modifier = Modifier.padding(horizontal = 16.dp))
                    PlayerItem("10", "Youssef Amrani", "Milieu", "5 buts", "1")
                }
            }
        }
    }
}

@Composable
fun TeamStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
    }
}

@Composable
fun PlayerItem(number: String, name: String, position: String, goals: String, cards: String) {
    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Color(0xFFE8F5E9)) {
            Box(contentAlignment = Alignment.Center) { Text(number, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color(0xFF1A1C1E))
            Text(position, color = Color.Gray, fontSize = 14.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⚽", fontSize = 14.sp); Spacer(modifier = Modifier.width(4.dp)); Text(goals, fontSize = 13.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(width = 10.dp, height = 14.dp), color = Color(0xFFFFC107), shape = RoundedCornerShape(2.dp)) {}
                Spacer(modifier = Modifier.width(4.dp)); Text(cards, fontSize = 13.sp, color = Color.Gray)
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
fun LoginScreen(onLoginSuccess: () -> Unit, onNavigateToRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFF00897B), modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(16.dp)); Text("ZestSport", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Connectez-vous pour continuer", color = Color.Gray); Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(16.dp)); OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Mot de passe") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(32.dp)); Button(onClick = { AuthManager.token = "fake"; AuthManager.user = UserDto(1, "Titans", email, "joueur"); onLoginSuccess() }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) { Text("Se connecter") }
        TextButton(onClick = onNavigateToRegister) { Text("Pas encore de compte ? S'inscrire", color = Color(0xFF00897B)) }
    }
}

@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onBackToLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("joueur") }
    val roles = listOf("joueur", "organisateur", "arbitre")
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.AppRegistration, null, tint = Color(0xFF00897B), modifier = Modifier.size(60.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("Créer un compte", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom de l'équipe / Nom") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = password, 
            onValueChange = { password = it }, 
            label = { Text("Mot de passe") }, 
            visualTransformation = PasswordVisualTransformation(), 
            modifier = Modifier.fillMaxWidth(), 
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Role Selector
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = role.replaceFirstChar { it.uppercase() },
                onValueChange = {},
                readOnly = true,
                label = { Text("Rôle") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = { IconButton(onClick = { expanded = true }) { Icon(Icons.Default.ArrowDropDown, null) } }
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.fillMaxWidth(0.8f)) {
                roles.forEach { r ->
                    DropdownMenuItem(
                        text = { Text(r.replaceFirstChar { it.uppercase() }) },
                        onClick = { role = r; expanded = false }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = { 
                AuthManager.token = "fake"
                AuthManager.user = UserDto(1, name, email, role)
                onRegisterSuccess() 
            }, 
            modifier = Modifier.fillMaxWidth().height(50.dp), 
            shape = RoundedCornerShape(12.dp)
        ) { 
            Text("S'inscrire") 
        }
        
        TextButton(onClick = onBackToLogin) { 
            Text("Déjà un compte ? Se connecter", color = Color(0xFF00897B)) 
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
