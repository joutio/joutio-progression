# AGENTS.md — joutio-progression

Ce qu'un joueur gagne en jouant ([ADR 0003](../../docs/backend/decisions/0003-decoupage-joueur-progression.md)) : XP
et maîtrise par sujet, Elo et bilan des duels humains, badges, titres datés, récompenses, activité, récompense d'un
duel. Package `com.joutio.progression`, base `joutio_progression`, port local 8089 (gRPC 18089). Service headless.

Lire : `../../AGENTS.md`, [`docs/backend/`](../../docs/backend/hexagonal.md), règles produit dans
[`docs/produit/engagement.md`](../../docs/produit/engagement.md), exposition dans
[`docs/api/joueurs.md`](../../docs/api/joueurs.md).

## Agrégats

Un agrégat par notion, ids préfixés, chaque événement porte l'**état entier** après le changement ; chaque agrégat
compte un fait une seule fois (partie, abonné, défi).

| Agrégat (id) | Porte | Commande → événements |
|---|---|---|
| `TopicProgressAggregate` (`topic-progress:<userId>:<topicId>`) | `TopicProgress` : XP et parties humaines dans le sujet | `AwardTopicXpCommand` → `TopicProgressChangedEvent` (XP de la partie + état), `MasteryTierReachedEvent` par palier franchi au-delà du Fer |
| `DuelProgressAggregate` (`duel-progress:<userId>`) | `DuelProgress` : Elo, meilleur Elo, duels classés, V/N/D, séries, meilleur score | `RecordDuelCommand` → `DuelProgressChangedEvent` (état, variation, classé ou non) |
| `BadgeProgressAggregate` (`badge-progress:<userId>`) | `BadgeProgress` : compteurs des badges et badges acquis | `RecordDuelForBadgesCommand`, `RecordBadgeCounterCommand` → `BadgeProgressChangedEvent`, `BadgeEarnedEvent` par badge |
| `RewardProgressAggregate` (`reward-progress:<userId>`) | récompenses définitives | `GrantRewardCommand` → `RewardGrantedEvent` |

Règles (domaine, pures) :
- XP : `ProgressionRules.xpFor` (score + 50 si victoire), **0 pour un entraînement bot**, qui ne compte pas non plus
  comme partie humaine ni pour les badges.
- Elo : `EloRules` (départ 200, K fixe 20). Plafond anti-farm : au-delà de 2 duels classés contre le même adversaire le
  même jour local, le duel compte au bilan sans faire évoluer l'Elo.
- Badges : `BadgeRules`, générique par métrique (ajouter un palier au catalogue `Badge` l'active), `COLLECTION` en
  cascade, Maîtrise Fer dès la première partie humaine d'un sujet.
- Récompenses : `RewardRules` (`ASSIDUITY_BRONZE` → `MICAH_AVATAR`).

## Flux

- `DuelEndedHandler` sur `GameEndedEvent` (game) : pour chaque joueur humain `AwardTopicXpCommand` ; pour un duel entre
  humains, en plus, `RecordDuelCommand` (Elo de l'adversaire avant le duel lu dans `duel_progress`, jour local
  `app.activity.zone`) et `RecordDuelForBadgesCommand`. Sans attente.
- `FollowBadgeHandler` sur `PlayerFollowedEvent` (player, badge Social, une fois par suiveur) ;
  `ChallengeBadgeHandler` sur `RoomCompletedEvent` d'origine `CHALLENGE`/`REMATCH` (matchmaking, badge Défis, une fois
  par salle) → `RecordBadgeCounterCommand`.
- `BadgeRewardHandler` (`reward-grant`) : un badge qui débloque une récompense l'accorde.
- Plus aucune saga : tous les handlers sont sans état.

## Read models et ressources

Ressources ([ADR 0002](../../docs/backend/decisions/0002-vues-servies-bff-passerelle.md), avenant du 2026-12-03) : le
`@QueryHandler` renvoie le record du domaine tel qu'il est stocké (version = séquence de l'agrégat, -1 avant tout
événement), puis la projection émet chaque événement du domaine en `EventEnvelope`.

| Projection (groupe) | Table | Ressource |
|---|---|---|
| `TopicProgressProjection` | `topic_progress` | `topic-progress` (`joueur:sujet`) : `TopicProgress`, puis `TopicProgressEvent` |
| `DuelProgressProjection` | `duel_progress` | `duel-progress` : `DuelProgress` (Elo, bilan), puis `DuelProgressEvent` |
| `BadgeProgressProjection` | `badge_progress` (état en JSON) | `badge-progress` : `BadgeProgress` (compteurs, codes acquis), puis `BadgeProgressEvent` |
| `RewardProgressProjection` | `player_reward` | `rewards` : `PlayerRewards` (débloquées seules ; le catalogue est dans `@joutio/client`), puis `RewardProgressEvent` |
| `GameRewardProjection` | `game_reward` | `game-reward` (`joueur:partie`) : `GameReward`, `null` tant que rien n'est compté, puis `GameRewardEvent` |
| `UnlockProjection` (rejouable) | `title_unlock`, `badge_unlock` | titres et badges datés (date la plus ancienne) ; Fer à toute partie humaine du sujet |
| `ActivityProjection` | `progression_activity*` | calendrier et série de jours joués (duels humains, sur `GameEndedEvent`) |

- **`GameRewardAggregate`** (`game-reward:<userId>:<gameId>`) : ce qu'une partie a rapporté à un joueur (XP, bonus de
  victoire, Elo après la partie, XP du sujet, meilleur Elo, duels classés, badges débloqués par la partie). Nourri par
  `GameRewardPolicy` (`@DisallowReplay`, sans état) sur `TopicProgressChangedEvent`, `DuelProgressChangedEvent` et
  `BadgeEarnedEvent` d'une partie : `RecordGameXp/Duel/BadgeCommand` (chacune nomme sa source, rien n'est compté deux
  fois) → `GameRewardChangedEvent` (récompense entière). Le client lit celle de l'adversaire pour son Elo.
- Autres lectures : `GetTopicProgressionsQuery`, `GetGamesXpQuery`, `GetUnlocksQuery`, `GetTitlesQuery`,
  `GetBadgeCollectionQuery`, `GetProgressionsByIdsQuery` (`List<DuelProgress>`), `ActivityQuery`.
- Suppression de compte : tables du joueur, agrégats `topic-progress:`, `duel-progress:`, `badge-progress:`,
  `reward-progress:`, `game-reward:` effacés de l'event store.

## Contrats consommés

`joutio-identity-domain`, `joutio-game-domain`, `joutio-player-domain` (suivis), `joutio-matchmaking-domain` (défis).
Aucune requête sortante à l'exécution.

## Commandes

```bash
mvn -q -pl joutio-progression-domain test
mvn -pl joutio-progression-infrastructure test
```

## Pièges

- Les codes de badges, paliers et métriques sont des enums qui traversent le bus : les ajouter ou les renommer impose
  de déployer le BFF (consommateur) **avant** progression
  ([contrats](../../docs/backend/contrats-et-build.md#versions-et-releases)).