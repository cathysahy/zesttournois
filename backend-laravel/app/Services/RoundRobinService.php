<?php

namespace App\Services;

class RoundRobinService
{
    /**
     * Generate pairings for round-robin schedule.
     * Returns array of [homeId, awayId] pairs in order.
     */
    public static function generate(array $teamIds): array
    {
        $teams = $teamIds;
        if (count($teams) % 2 !== 0) {
            $teams[] = null;
        }
        $n = count($teams);
        $rounds = $n - 1;
        $pairings = [];

        for ($r = 0; $r < $rounds; $r++) {
            for ($i = 0; $i < $n / 2; $i++) {
                $a = $teams[$i];
                $b = $teams[$n - 1 - $i];
                if ($a !== null && $b !== null) {
                    $pairings[] = [$a, $b];
                }
            }
            $last = array_pop($teams);
            array_splice($teams, 1, 0, [$last]);
        }

        return $pairings;
    }
}
