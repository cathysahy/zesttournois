<?php

namespace App\Http\Controllers;

use Illuminate\Http\Request;
use App\Models\Tournament;
use Barryvdh\DomPDF\Facades\Pdf;

class TournamentPdfController extends Controller
{
    public function podium(Tournament $tournament)
    {
        $standings = $tournament->standings()->orderByDesc('points')->with('team')->get();
        $top3 = $standings->take(3);

        $pdf = Pdf::loadView('pdf.podium', compact('tournament', 'top3'));
        return $pdf->download('podium-'.$tournament->id.'.pdf');
    }
}
