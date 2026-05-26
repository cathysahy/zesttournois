@extends('layout')

@section('title', 'Équipes')

@section('content')
<div class="mb-8">
    <h1 class="text-4xl font-bold text-gray-900 mb-2">Équipes</h1>
    <p class="text-gray-600">Consultez toutes les équipes</p>
</div>

<div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
    @foreach($teams as $team)
        <div class="bg-white rounded-lg shadow hover:shadow-lg transition p-6">
            <h3 class="text-xl font-bold text-gray-900 mb-4">{{ $team->name }}</h3>

            <div class="space-y-2 mb-4">
                <div class="flex justify-between">
                    <span class="text-gray-600">Joueurs:</span>
                    <span class="font-semibold">{{ $team->users->count() }}</span>
                </div>
                <div class="flex justify-between">
                    <span class="text-gray-600">Matchs joués:</span>
                    <span class="font-semibold">{{ $team->gamesAsHome->count() + $team->gamesAsAway->count() }}</span>
                </div>
                <div class="flex justify-between">
                    <span class="text-gray-600">Tournois:</span>
                    <span class="font-semibold">{{ $team->standings->count() }}</span>
                </div>
            </div>

            <a href="{{ route('teams.show', $team) }}" 
               class="block text-center bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700 transition">
                Voir détails
            </a>
        </div>
    @endforeach
</div>
@endsection
