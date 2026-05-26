<x-app-layout>
    <div class="py-12">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8">
            @role('organisateur')
                <div class="bg-white overflow-hidden shadow-sm sm:rounded-lg p-6">
                    <h1 class="text-2xl font-bold text-gray-800 mb-4">Espace Organisateur</h1>
                    <p class="text-gray-600 mb-6">Gestion globale et génération des matchs automatisée.</p>
                    <div class="flex gap-4">
                        <button class="bg-indigo-600 text-white px-4 py-2 rounded shadow hover:bg-indigo-700">Créer un nouveau tournoi</button>
                        <button class="bg-emerald-600 text-white px-4 py-2 rounded shadow hover:bg-emerald-700">Assigner les Arbitres</button>
                    </div>
                </div>
            @else
                <div class="bg-red-50 p-6 rounded-lg text-red-700 font-semibold">
                    Accès refusé. Réservé aux comptes Organisateurs.
                </div>
            @endrole
        </div>
    </div>
</x-app-layout>