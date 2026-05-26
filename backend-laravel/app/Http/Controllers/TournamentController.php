<?php

namespace App\Http\Controllers;

use App\Models\Tournament;
use App\Models\Standing;
use Illuminate\Http\Request;

class TournamentController extends Controller
{
    public function index()
    {
        $tournaments = Tournament::with('games', 'standings.team')->get();
        return view('tournaments.index', compact('tournaments'));
    }

    public function show(Tournament $tournament)
    {
        $tournament->load('games.homeTeam', 'games.awayTeam', 'standings.team');
        $standings = $tournament->standings()->orderByDesc('points')->get();
        return view('tournaments.show', compact('tournament', 'standings'));
    }

    public function api()
    {
        return response()->json(Tournament::all());
    }

    public function apiShow(Tournament $tournament)
    {
        return response()->json(
            $tournament->load('games.homeTeam', 'games.awayTeam', 'standings.team')
        );
    }
}
