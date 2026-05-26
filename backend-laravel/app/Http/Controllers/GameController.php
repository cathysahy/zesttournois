<?php

namespace App\Http\Controllers;

use App\Models\Game;
use App\Models\Tournament;
use Illuminate\Http\Request;

class GameController extends Controller
{
    public function index()
    {
        $games = Game::with('tournament', 'homeTeam', 'awayTeam')->get();
        return view('games.index', compact('games'));
    }

    public function show(Game $game)
    {
        $game->load('tournament', 'homeTeam', 'awayTeam', 'referee');
        return view('games.show', compact('game'));
    }

    public function api()
    {
        return response()->json(Game::with('tournament', 'homeTeam', 'awayTeam')->get());
    }

    public function apiShow(Game $game)
    {
        return response()->json(
            $game->load('tournament', 'homeTeam', 'awayTeam', 'referee')
        );
    }

    public function update(Request $request, Game $game)
    {
        $validated = $request->validate([
            'home_score' => 'required|integer|min:0',
            'away_score' => 'required|integer|min:0',
            'status' => 'required|in:scheduled,live,finished',
        ]);

        $game->update($validated);
        return response()->json($game);
    }
}
