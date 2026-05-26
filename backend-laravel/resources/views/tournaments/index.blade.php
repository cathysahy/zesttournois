@extends('layout')

@section('title', 'Tournois')

@section('content')
<div class="mb-8">
    <h1 class="text-4xl font-bold text-gray-900 mb-2">Tournois</h1>
    <p class="text-gray-600">Consultez tous les tournois disponibles</p>
</div>

<div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
    @foreach($tournaments as $tournament)
        <div class="bg-white rounded-lg shadow hover:shadow-lg transition p-6">
            <div class="mb-4">
                <h3 class="text-xl font-bold text-gray-900">{{ $tournament->name }}</h3>
                <p class="text-gray-600 text-sm">{{ $tournament->sport }}</p>
            </div>

            <div class="space-y-2 mb-4">
                <div class="flex justify-between">
                    <span class="text-gray-600">Format:</span>
                    <span class="font-semibold">{{ $tournament->format }}</span>
                </div>
                <div class="flex justify-between">
                    <span class="text-gray-600">Statut:</span>
                    <span class="px-2 py-1 bg-blue-100 text-blue-800 rounded text-sm font-semibold">
                        {{ ucfirst($tournament->status) }}
                    </span>
                </div>
                <div class="flex justify-between">
                    <span class="text-gray-600">Matchs:</span>
                    <span class="font-semibold">{{ $tournament->games->count() }}</span>
                </div>
            </div>

            <a href="{{ route('tournaments.show', $tournament) }}" 
               class="block text-center bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700 transition">
                Voir détails
            </a>
        </div>
    @endforeach
</div>
@endsection
