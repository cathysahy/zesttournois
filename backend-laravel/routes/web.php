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

// Routes API (JSON)
Route::prefix('/api')->group(function () {
    Route::get('/tournaments', [TournamentController::class, 'api']);
    Route::get('/tournaments/{tournament}', [TournamentController::class, 'apiShow']);

    Route::get('/games', [GameController::class, 'api']);
    Route::get('/games/{game}', [GameController::class, 'apiShow']);
    Route::put('/games/{game}', [GameController::class, 'update']);

    Route::get('/teams', [TeamController::class, 'api']);
    Route::get('/teams/{team}', [TeamController::class, 'apiShow']);

    Route::get('/standings', [StandingController::class, 'api']);
    Route::get('/standings/tournament/{tournament}', [StandingController::class, 'apiByTournament']);
});