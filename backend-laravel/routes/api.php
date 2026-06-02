<?php

use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Api\GameController as ApiGameController;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\TournamentController;
use App\Http\Controllers\TeamController;
use App\Http\Controllers\StandingController;

// Auth
Route::post('/register', [AuthController::class, 'register']);
Route::post('/login', [AuthController::class, 'login']);
Route::post('/logout', [AuthController::class, 'logout'])->middleware('auth:sanctum');

// Public API endpoints
Route::get('/tournaments', [TournamentController::class, 'api']);
Route::get('/tournaments/{tournament}', [TournamentController::class, 'apiShow']);
Route::get('/matches', [ApiGameController::class, 'index']);
Route::get('/games', [ApiGameController::class, 'index']);
Route::get('/games/{game}', [ApiGameController::class, 'apiShow']);
Route::get('/teams', [TeamController::class, 'api']);
Route::get('/teams/{team}', [TeamController::class, 'apiShow']);
Route::get('/standings', [StandingController::class, 'api']);
Route::get('/standings/tournament/{tournament}', [StandingController::class, 'apiByTournament']);

// Protected endpoints (requires Sanctum)
Route::middleware(['auth:sanctum'])->group(function () {
    Route::post('/games/{game}/result', [ApiGameController::class, 'updateResult']);
});
