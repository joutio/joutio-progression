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

| Projection (groupe) | Table | Effet |
|---|---|---|
| `TopicProgressProjection` | `topic_progress` | ressource `topic-progress` (`joueur:sujet`), version = séquence + 1 |
| `DuelProgressProjection` | `duel_progress` | ressource `progression` réémise |
| `BadgeProgressProjection` | `badge_progress` (état en JSON) | ressource `progression` réémise |
| `GameRewardProjection` | `game_reward` | ressource `game-reward` (`lecteur:partie`), version `game_reward_version` |
| `UnlockProjection` (rejouable) | `title_unlock`, `badge_unlock` | titres et badges datés (date la plus ancienne) ; Fer à toute partie humaine du sujet |
| `RewardProgressProjection` | `player_reward` | ressource `rewards` réémise |
| `ActivityProjection` | `progression_activity*` | calendrier et série de jours joués (duels humains, sur `GameEndedEvent`) |

- **`progression`** (`ProgressionResponse` : Elo, badges, bilan) et **`rewards`** mêlent plusieurs read models :
  version = compteur `live_version`, incrémenté dans la transaction qui écrit, puis valeur entière émise par
  `PlayerLiveViews` à la ressource.
- **`game-reward`** : XP de la partie, bonus de victoire, Elo après la partie des deux joueurs, XP du sujet, meilleur
  Elo, duels classés, badges débloqués par la partie ; émise à chaque joueur récompensé, jamais à un tiers.
- Autres lectures : `GetTopicProgressionsQuery`, `GetGamesXpQuery`, `GetUnlocksQuery`, `GetTitlesQuery`,
  `GetBadgeCollectionQuery`, `GetProgressionsByIdsQuery`, `ActivityQuery`, `RewardQuery`.
- Suppression de compte : tables du joueur, agrégats `topic-progress:`, `duel-progress:`, `badge-progress:`,
  `reward-progress:` effacés de l'event store.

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
- Toute écriture qui change une ressource calculée appelle son `*Changed`, sinon l'écran reste sur l'ancienne valeur.
