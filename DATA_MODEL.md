# Data model and derived calculations

Standings: wins, losses, pointsFor, pointsAgainst are stored on team documents and should be updated by a trusted Cloud Function when a game becomes `finished`. `pointDiff = pointsFor - pointsAgainst`; `winPct = wins / (wins + losses)`.

Recommended indexes: games by tournamentId+date, teams by tournamentId+division, players by tournamentId+teamId, and tournament-wide player statistic fields for leaderboards.

Each scoring event has the actor UID and timestamp. For reversible scoring, add `reversedAt`, `reversedBy`, and `reversalOf`; never delete audit events.
