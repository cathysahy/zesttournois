<?php
use App\Http\Controllers\TournamentController;
use App\Http\Controllers\GameController;
use App\Http\Controllers\TeamController;
use App\Http\Controllers\StandingController;
use Illuminate\Support\Facades\Route;

// Page d'accueil
Route::get('/', function () {
    return view('welcome');
});

// Routes web (vues)
Route::get('/tournaments', [TournamentController::class, 'index'])->name('tournaments.index');
Route::get('/tournaments/{tournament}', [TournamentController::class, 'show'])->name('tournaments.show');

Route::get('/games', [GameController::class, 'index'])->name('games.index');
Route::get('/games/{game}', [GameController::class, 'show'])->name('games.show');

Route::get('/teams', [TeamController::class, 'index'])->name('teams.index');
Route::get('/teams/{team}', [TeamController::class, 'show'])->name('teams.show');

Route::get('/standings', [StandingController::class, 'index'])->name('standings.index');
Route::get('/standings/tournament/{tournament}', [StandingController::class, 'byTournament'])->name('standings.tournament');

// Organizer dashboard
Route::get('/organizer/dashboard', function () {
    return view('dashboard.organizer');
})->name('organizer.dashboard');

// PDF export route (podium)
use App\Http\Controllers\TournamentPdfController;
Route::get('/tournaments/{tournament}/podium.pdf', [TournamentPdfController::class, 'podium'])->name('tournaments.podium');

