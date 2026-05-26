@extends('layout')

@section('title', 'Matchs')

@section('content')
<div class="mb-8">
    <h1 class="text-4xl font-bold text-gray-900 mb-2">Matchs</h1>
    <p class="text-gray-600">Tous les matchs des tournois</p>
</div>

<div class="bg-white rounded-lg shadow overflow-hidden">
    <table class="w-full">
        <thead class="bg-gray-100 border-b">
            <tr>
                <th class="px-6 py-3 text-left">Tournoi</th>
                <th class="px-6 py-3 text-left">Équipe domicile</th>
                <th class="px-6 py-3 text-center">Score</th>
                <th class="px-6 py-3 text-right">Équipe extérieure</th>
                <th class="px-6 py-3 text-center">Statut</th>
                <th class="px-6 py-3 text-center">Action</th>
            </tr>
        </thead>
        <tbody class="divide-y">
            @foreach($games as $game)
                <tr class="hover:bg-gray-50 transition">
                    <td class="px-6 py-4 text-sm text-gray-900">{{ $game->tournament->name }}</td>
                    <td class="px-6 py-4 font-semibold">{{ $game->homeTeam->name }}</td>
                    <td class="px-6 py-4 text-center text-lg font-bold">{{ $game->home_score }} - {{ $game->away_score }}</td>
                    <td class="px-6 py-4 font-semibold text-right">{{ $game->awayTeam->name }}</td>
                    <td class="px-6 py-4 text-center">
                        <span class="px-3 py-1 rounded text-xs font-semibold
                            @if($game->status === 'finished') bg-gray-200 text-gray-800
                            @elseif($game->status === 'live') bg-red-200 text-red-800
                            @else bg-yellow-200 text-yellow-800
                            @endif">
                            {{ ucfirst($game->status) }}
                        </span>
                    </td>
                    <td class="px-6 py-4 text-center">
                        <a href="{{ route('games.show', $game) }}" class="text-blue-600 hover:text-blue-800 font-semibold">
                            Détails
                        </a>
                    </td>
                </tr>
            @endforeach
        </tbody>
    </table>
</div>
@endsection
