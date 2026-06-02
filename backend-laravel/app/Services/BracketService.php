<?php

namespace App\Services;

class BracketService
{
    /**
     * Build a simple single-elimination bracket from ordered teams (top seed first).
     * Returns rounds array where each round is array of matches [teamA, teamB]
     */
    public static function buildBracket(array $orderedTeamIds): array
    {
        $teams = $orderedTeamIds;
        // ensure power of two
        $count = count($teams);
        $nextPow = 1;
        while ($nextPow < $count) $nextPow <<= 1;
        // fill with byes (null)
        while (count($teams) < $nextPow) {
            $teams[] = null;
        }

        $rounds = [];
        $current = $teams;
        while (count($current) > 1) {
            $matches = [];
            $n = count($current);
            for ($i = 0; $i < $n / 2; $i++) {
                $matches[] = [$current[$i], $current[$n - 1 - $i]];
            }
            $rounds[] = $matches;
            // winners placeholder (nulls)
            $current = array_fill(0, count($matches), null);
        }

        return $rounds;
    }
}
