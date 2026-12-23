# AGENTS.md — joutio-progression

Ce qu'un joueur gagne en jouant ([ADR 0003](../../docs/backend/decisions/0003-decoupage-joueur-progression.md)) : XP
et maîtrise par sujet, Elo et bilan des duels humains, badges, titres datés, récompenses, activité, récompense d'un
duel. Package `com.joutio.progression`, base `joutio_progression`, port local 8089 (gRPC 18089). Service headless.

Lire : `../../AGENTS.md`, [`docs/backend/`](../../docs/backend/hexagonal.md), règles produit dans
[`docs/produit/engagement.md`](../../docs/produit/engagement.md), exposition dans
[`docs/api/joueurs.md`](../../docs/api/joueurs.md).

## Agrégats

[ADR 0004](../../docs/backend/decisions/0004-modelisation-ddd.md) : trois racines, des faits, des ids typés. Chaque
agrégat compte un fait une seule fois (`CountedOnce` : partie, suiveur, salle) ; un fait déjà compté ne produit aucun
événement. Seuls les **duels entre humains** atteignent le domaine : un entraînement contre le bot est ignoré par le
handler (ni XP, ni Elo, ni badge, ni `GameReward`).

| Racine (id) | État (invariants) | Commandes → faits |
|---|---|---|
| `TopicProgressAggregate` (`topic-progress:<joueur>:<sujet>`) | `Xp` du sujet, parties comptées | `AwardTopicXpCommand` → `TopicXpAwardedEvent(gameId, xp, victoryBonus)`, puis `MasteryTierReachedEvent(gameId, tier)` par palier atteint, dans l'ordre (`MasteryTier.reachedBy`) : le Fer au premier duel du sujet (abandon compris), puis chaque palier franchi |
| `DuelProgressAggregate` (`duel-progress:<joueur>`) | `EloRating`, duels classés par adversaire et par jour (`DailyRatedDuels`), parties comptées | `RecordDuelCommand` → `DuelRecordedEvent(gameId, opponentId, outcome, score, ratingBefore, ratingChange, rated, day)` |
| `BadgeProgressAggregate` (`badge-progress:<joueur>`) | `BadgeCounters`, `EarnedBadges`, parties, suiveurs et salles comptés | `CountDuelCommand` → `DuelCountedEvent` (`openedStreakDay` : la série de jours joués atteinte quand le duel ouvre son jour local, nulle sinon) ; `CountFollowerCommand` → `FollowerCountedEvent` ; `CountChallengeCommand` → `ChallengeCountedEvent` ; puis `BadgeEarnedEvent` par badge acquis (`gameId` nul hors duel), suivi de `RewardUnlockedEvent` quand le badge débloque une récompense |

**Value objects** (`domain/model`), validés à leur construction (`ProgressionProblems`, sans id d'agrégat) :
- `Xp`, `GameScore` (`PERFECT` = 160), `AnswerCount`, `EloRating` : jamais négatifs ; `EloChange` (signée) ;
- `DuelPerformance(score, outcome, fastAnswers, imageCorrectAnswers)` : ce qu'un joueur a fait dans un duel, portée par
  les trois commandes ; son `xp()` vaut le score, plus `ProgressionRules.WIN_BONUS` (50) pour une victoire ;
- `DuelOutcome` (`WIN|DRAW|LOSS`), `WinStreak`, `DayStreak`, `TopicXpTally`, `DailyRatedDuels`, `CountedOnce` ;
- `BadgeCounters` (`value(BadgeMetric)`), `EarnedBadges`.

Règles :
- Elo : `EloRating.changeAgainst` (départ 200, K fixe 20, jamais sous 0). Plafond anti-farm (`EloRules`) : au-delà de
  2 duels classés contre le même adversaire le même jour local, le duel compte au bilan sans faire évoluer l'Elo.
- Badges : `BadgeRules.newlyEarned`, générique par métrique (ajouter un palier au catalogue `Badge` l'active) ;
  exploits tirés du duel ; Maîtrise Fer dès le premier duel ; `COLLECTION` en cascade.
- Récompenses : `RewardRules` (`ASSIDUITY_BRONZE` → `MICAH_AVATAR` ; `unlockingBadge` donne le badge d'une récompense), appliquées par l'agrégat, qui émet
  `RewardUnlockedEvent(playerId, reward, unlockedAt)` : player le recopie côté commande pour juger un style d'avatar.

## Flux

- `DuelEndedHandler` sur `GameEndedEvent` (game), duel entre humains seulement : pour chaque joueur
  `AwardTopicXpCommand`, `RecordDuelCommand` (Elo de l'adversaire avant le duel lu dans `duel_progress`, jour local
  `app.activity.zone`) et `CountDuelCommand`. Sans attente.
- `FollowBadgeHandler` sur `PlayerFollowedEvent` (player) → `CountFollowerCommand` ; `ChallengeBadgeHandler` sur
  `RoomCompletedEvent` d'origine `CHALLENGE`/`REMATCH` (matchmaking) → `CountChallengeCommand` pour l'initiateur.
- Aucune saga, aucune politique : tous les handlers sont sans état.

## Read models et ressources

Le `@QueryHandler` renvoie le record `@QueryModel` tel qu'il est stocké (version = séquence de l'agrégat, -1 avant
tout fait ; version de la ligne sans agrégat). Une projection ne pousse le record entier qu'aux requêtes que le BFF
écoute en abonnement : `GetDuelProgressQuery` et `GetBadgeProgressQuery` (canal du duel), et les veilles `Watch…` du
fil ; les autres lectures sont ponctuelles.

| Projection (groupe) | Table | Ressource |
|---|---|---|
| `TopicProgressProjection` | `topic_progress` | `topic-progress` (`joueur:sujet`) : `TopicProgress` (XP cumulée, duels) |
| `DuelProgressProjection` | `duel_progress` | `duel-progress` : `DuelProgress` (Elo, meilleur Elo, duels classés, bilan, `winStreak`, meilleur score) |
| `BadgeProgressProjection` | `badge_progress` (JSON, `BadgeProgressJson`) | `badge-progress` : `BadgeProgress` (compteurs, badges acquis) |
| `GameRewardProjection` (rejouable) | `game_reward` | `GetGameRewardQuery` (`joueur`, `partie`, écran de résultat du BFF) : `GameReward` (XP, bonus, Elo après, variation, classé, badges, paliers atteints `masteryTiers` recopiés de `MasteryTierReachedEvent`, `streakDay` recopié de `DuelCountedEvent`), `null` tant que rien n'est compté |
| `PlayerRewardsProjection` (rejouable) | `player_reward` | `rewards` : `PlayerRewards` (tirées de `BadgeEarnedEvent` ; le catalogue est dans `@joutio/client`) |
| `UnlockProjection` (rejouable) | `title_unlock`, `badge_unlock` | titres (`MasteryTierReachedEvent`) et badges datés (date la plus ancienne) ; chaque titre poussé à `WatchTitlesQuery(playerId)`, veille du fil du BFF (aucune valeur initiale) |
| `ActivityProjection` | `progression_activity*` | calendrier et série de jours joués (duels humains, sur `GameEndedEvent`) |

- Le BFF assemble l'écran de fin de duel : `GetGameRewardQuery` (la sienne et celle de l'adversaire, pour son Elo),
  `GetTopicProgressQuery` (palier), `GetDuelProgressQuery` (meilleur Elo). `WatchGameRewardsQuery(playerId)`, veille
  du fil du BFF : aucune valeur initiale, puis chaque `GameReward` du joueur qui change, et celle de son adversaire
  quand son duel est compté (`DuelRecordedEvent.opponentId`), émis par `GameRewardProjection`.
- Autres lectures : `SearchTopicProgressQuery(playerId, SearchRequest)` (sujets joués paginés, les plus joués
  d'abord ; `TopicProgress.tier()` donne le palier), `SearchTitlesQuery(playerId, SearchRequest)` (titres à plat,
  filtre `tier`, plus récents d'abord), `GetGamesXpQuery`, `GetBadgeCollectionQuery`,
  `ActivityQuery` (`GetActivityQuery` sur une fenêtre de dates ; `WatchActivityQuery(playerId)`, veille du fil du
  BFF : aucune valeur initiale, puis chaque `ActivityDay` changé du joueur, émis par `ActivityProjection`).
- Persistance : requêtes dérivées (`DerivedQueriesTest`) et recherche du SDK sur `topic_progress` et `title_unlock`, schéma validé sur Postgres
  (`ProgressionPersistenceTest`). Migration `V3` : read models vidés (l'event store repart de zéro). Migration `V4` : `game_reward.streak_day`. Migration `V5` : `game_reward.mastery_tiers`.
- Suppression de compte : tables du joueur, agrégats `topic-progress:`, `duel-progress:`, `badge-progress:` effacés
  de l'event store.

## Contrats consommés

`joutio-identity-domain`, `joutio-game-domain`, `joutio-player-domain` (suivis), `joutio-matchmaking-domain` (défis).
Aucune requête sortante à l'exécution. Consommateurs : le BFF (ressources) et leaderboard
(`TopicXpAwardedEvent` : l'XP gagnée, la somme est à lui).

## Commandes

```bash
mvn -q -pl joutio-progression-domain test
mvn -pl joutio-progression-infrastructure test
```

## Pièges

- Les codes de badges, paliers et métriques sont des enums qui traversent le bus : les ajouter ou les renommer impose
  de déployer le BFF (consommateur) **avant** progression
  ([contrats](../../docs/backend/contrats-et-build.md#versions-et-releases)).
- Un value object à une valeur voyage comme sa valeur (`jmolecules-jackson`) : `Xp`, `EloRating`, `EarnedBadges`…
  sont des nombres ou des listes en JSON. Aucune méthode `get*`/`is*` sans argument sur un value object.
