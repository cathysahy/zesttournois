@extends('layout')

@section('title', 'Accueil - Tournament Manager')

@section('content')
    <div class="bg-white rounded-3xl shadow-lg overflow-hidden">
        <div class="bg-gradient-to-r from-blue-600 to-indigo-600 text-white px-8 py-12">
            <div class="max-w-4xl mx-auto text-center">
                <h1 class="text-4xl font-bold mb-4">Bienvenue sur Tournament Manager</h1>
                <p class="text-lg text-blue-100">Gérez vos tournois, équipes et matchs en un seul endroit.</p>
            </div>
        </div>

        <div class="max-w-6xl mx-auto px-6 py-10 grid gap-8 lg:grid-cols-2">
            <div class="rounded-3xl bg-gray-50 p-8 shadow-sm">
                <h2 class="text-2xl font-semibold text-gray-900 mb-4">Statistiques rapides</h2>
                <div class="grid grid-cols-1 gap-4 sm:grid-cols-2">
                    <div class="rounded-2xl bg-white p-5 border border-gray-200">
                        <p class="text-sm uppercase tracking-[0.2em] text-gray-500">Tournois</p>
                        <p class="mt-3 text-4xl font-bold text-blue-600">{{ App\Models\Tournament::count() }}</p>
                    </div>
                    <div class="rounded-2xl bg-white p-5 border border-gray-200">
                        <p class="text-sm uppercase tracking-[0.2em] text-gray-500">Équipes</p>
                        <p class="mt-3 text-4xl font-bold text-green-600">{{ App\Models\Team::count() }}</p>
                    </div>
                    <div class="rounded-2xl bg-white p-5 border border-gray-200">
                        <p class="text-sm uppercase tracking-[0.2em] text-gray-500">Matchs</p>
                        <p class="mt-3 text-4xl font-bold text-orange-600">{{ App\Models\Game::count() }}</p>
                    </div>
                    <div class="rounded-2xl bg-white p-5 border border-gray-200">
                        <p class="text-sm uppercase tracking-[0.2em] text-gray-500">Matchs terminés</p>
                        <p class="mt-3 text-4xl font-bold text-red-600">{{ App\Models\Game::where('status', 'finished')->count() }}</p>
                    </div>
                </div>
            </div>

            <div class="rounded-3xl bg-gradient-to-br from-slate-950 via-slate-900 to-slate-800 text-white p-8 shadow-lg">
                <h2 class="text-2xl font-semibold mb-4">Commencez maintenant</h2>
                <p class="text-gray-300 leading-7 mb-6">Accédez aux pages des tournois, équipes, matchs et classements pour gérer votre tournoi de A à Z.</p>
                <div class="space-y-3 text-sm text-gray-300">
                    <p>• Ajoutez des tournois avec des équipes et des calendriers de matchs.</p>
                    <p>• Suivez les résultats en temps réel et consultez les classements.</p>
                    <p>• Exportez des podiums PDF et partagez les performances.</p>
                </div>
                <div class="mt-8 flex flex-col gap-3 sm:flex-row sm:items-center">
                    <a href="/tournaments" class="inline-flex items-center justify-center rounded-2xl bg-white px-6 py-3 text-sm font-semibold text-slate-900 shadow hover:bg-slate-100">Voir les tournois</a>
                    <a href="/games" class="inline-flex items-center justify-center rounded-2xl border border-white/20 px-6 py-3 text-sm font-semibold text-white hover:bg-white/10">Voir les matchs</a>
                </div>
            </div>
        </div>

        <div class="border-t border-gray-200 px-6 py-8 bg-gray-50">
            <h2 class="text-xl font-semibold text-gray-900 mb-4">Derniers matchs</h2>
            <div class="space-y-4">
                @forelse(App\Models\Game::with(['homeTeam', 'awayTeam', 'tournament'])->orderBy('id', 'desc')->limit(5)->get() as $game)
                    <div class="rounded-3xl bg-white p-5 border border-gray-200 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
                        <div>
                            <p class="text-sm text-gray-500">{{ $game->tournament->name }}</p>
                            <p class="text-lg font-semibold text-gray-900">{{ $game->homeTeam->name }} vs {{ $game->awayTeam->name }}</p>
                        </div>
                        <div class="text-right">
                            <p class="text-2xl font-bold text-slate-900">{{ $game->home_score ?? '-' }} - {{ $game->away_score ?? '-' }}</p>
                            <span class="inline-flex items-center rounded-full px-3 py-1 text-xs font-semibold {{ $game->status === 'finished' ? 'bg-green-100 text-green-800' : ($game->status === 'live' ? 'bg-red-100 text-red-800' : 'bg-gray-100 text-gray-800') }}">
                                {{ ucfirst($game->status) }}
                            </span>
                        </div>
                    </div>
                @empty
                    <p class="text-gray-500">Aucun match disponible pour le moment.</p>
                @endforelse
            </div>
        </div>
    </div>
@endsection
