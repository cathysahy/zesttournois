@extends('layout')

@section('title', 'Détail du match')

@section('content')
<div class="mb-8">
    <a href="/games" class="text-blue-600 hover:text-blue-800 mb-4 inline-block">← Retour</a>
    <h1 class="text-4xl font-bold text-gray-900">{{ $game->homeTeam->name }} vs {{ $game->awayTeam->name }}</h1>
    <p class="text-gray-600">{{ $game->tournament->name }}</p>
</div>

<div class="grid grid-cols-1 md:grid-cols-3 gap-6">
    <div class="md:col-span-2 bg-white rounded-lg shadow p-8">
        <div class="text-center mb-8">
            <h2 class="text-6xl font-bold mb-4">
                <span class="text-blue-600">{{ $game->home_score }}</span>
                <span class="text-gray-600">-</span>
                <span class="text-red-600">{{ $game->away_score }}</span>
            </h2>
        </div>

        <div class="grid grid-cols-2 gap-8 mb-8">
            <div class="text-center">
                <h3 class="text-2xl font-bold text-gray-900">{{ $game->homeTeam->name }}</h3>
                <p class="text-gray-600">Domicile</p>
            </div>
            <div class="text-center">
                <h3 class="text-2xl font-bold text-gray-900">{{ $game->awayTeam->name }}</h3>
                <p class="text-gray-600">Extérieur</p>
            </div>
        </div>

        <div class="border-t pt-6">
            <h3 class="text-lg font-bold text-gray-900 mb-4">Informations</h3>
            <div class="grid grid-cols-2 gap-4">
                <div>
                    <span class="text-gray-600">Statut:</span>
                    <p class="font-semibold">
                        <span class="px-3 py-1 rounded text-sm font-semibold
                            @if($game->status === 'finished') bg-gray-200 text-gray-800
                            @elseif($game->status === 'live') bg-red-200 text-red-800
                            @else bg-yellow-200 text-yellow-800
                            @endif">
                            {{ ucfirst($game->status) }}
                        </span>
                    </p>
                </div>
                <div>
                    <span class="text-gray-600">Journée:</span>
                    <p class="font-semibold">{{ $game->round }}</p>
                </div>
                @if($game->referee)
                    <div class="col-span-2">
                        <span class="text-gray-600">Arbitre:</span>
                        <p class="font-semibold">{{ $game->referee->name }}</p>
                    </div>
                @endif
                <div class="col-span-2">
                    <span class="text-gray-600">Créé le:</span>
                    <p class="font-semibold">{{ $game->created_at->format('d/m/Y H:i') }}</p>
                </div>
            </div>
        </div>
    </div>

    <div class="bg-white rounded-lg shadow p-6">
        <h3 class="text-lg font-bold text-gray-900 mb-4">Résumé</h3>
        <div class="space-y-3">
            <div class="p-3 bg-blue-50 rounded">
                <p class="text-sm text-gray-600">But(s) domicile</p>
                <p class="text-2xl font-bold text-blue-600">{{ $game->home_score }}</p>
            </div>
            <div class="p-3 bg-red-50 rounded">
                <p class="text-sm text-gray-600">But(s) extérieur</p>
                <p class="text-2xl font-bold text-red-600">{{ $game->away_score }}</p>
            </div>
            <div class="p-3 bg-gray-50 rounded">
                <p class="text-sm text-gray-600">Différence</p>
                <p class="text-2xl font-bold text-gray-600">
                    @if($game->home_score > $game->away_score)
                        +{{ $game->home_score - $game->away_score }}
                    @elseif($game->home_score < $game->away_score)
                        -{{ $game->away_score - $game->home_score }}
                    @else
                        Égalité
                    @endif
                </p>
            </div>
        </div>
    </div>
</div>
@endsection
