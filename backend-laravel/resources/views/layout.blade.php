<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>@yield('title', 'ZestSport')</title>
    @vite('resources/css/app.css')
</head>
<body class="bg-gray-50">
    <nav class="bg-white shadow">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
            <div class="flex justify-between items-center h-16">
                <div>
                    <a href="/" class="text-2xl font-bold text-blue-600">⚽ ZestSport</a>
                    <p class="text-xs text-gray-500 italic">L'étincelle de la victoire</p>
                </div>
                <div class="space-x-4">
                    <a href="/tournaments" class="text-gray-600 hover:text-gray-900">Tournois</a>
                    <a href="/games" class="text-gray-600 hover:text-gray-900">Matchs</a>
                    <a href="/teams" class="text-gray-600 hover:text-gray-900">Équipes</a>
                    <a href="/standings" class="text-gray-600 hover:text-gray-900">Classement</a>
                </div>
            </div>
        </div>
    </nav>

    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        @yield('content')
    </div>

    <footer class="bg-white border-t mt-12">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
            <div class="grid grid-cols-1 md:grid-cols-3 gap-8 mb-8">
                <div>
                    <h3 class="font-bold text-gray-900 mb-2">ZestSport</h3>
                    <p class="text-gray-600 text-sm">L'étincelle de la victoire</p>
                </div>
                <div>
                    <h3 class="font-bold text-gray-900 mb-2">Navigation</h3>
                    <ul class="space-y-1 text-sm text-gray-600">
                        <li><a href="/tournaments" class="hover:text-gray-900">Tournois</a></li>
                        <li><a href="/games" class="hover:text-gray-900">Matchs</a></li>
                        <li><a href="/teams" class="hover:text-gray-900">Équipes</a></li>
                        <li><a href="/standings" class="hover:text-gray-900">Classement</a></li>
                    </ul>
                </div>
                <div>
                    <h3 class="font-bold text-gray-900 mb-2">Crédits</h3>
                    <p class="text-gray-600 text-sm">Développé par <strong>Anjara</strong> et <strong>Cathy</strong></p>
                    <p class="text-gray-600 text-sm mt-2">&copy; 2026 ZestSport. Tous droits réservés.</p>
                </div>
            </div>
            <div class="border-t pt-4 text-center text-gray-600 text-xs">
                <p>ZestSport - Votre plateforme de gestion de tournois sportifs</p>
            </div>
        </div>
    </footer>
</body>
</html>
