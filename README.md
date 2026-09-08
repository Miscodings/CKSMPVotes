# CKSMPVotes

A modified fork (GPL-3.0, see `LICENSE`) of [Maxlego08/zVoteParty](https://github.com/Maxlego08/zVoteParty), renamed and adapted for cross-server sync with [CKSMPCore](https://github.com/CrescentKingdom-Studio/CKSMPCore).

Original project: https://groupez.dev/resources/zvoteparty.124<br>
Serveur Minecraft Vote: https://serveur-minecraft-vote.fr/

Reward your players with the VoteParty system. CKSMPVotes will encourage your players to vote for your server, which will help your community grow.

## Fork notes

Changes from upstream:

- Renamed from `zVoteParty` to `CKSMPVotes` (plugin manifest `name:`). **This changes the plugin's data folder** from `plugins/zVoteParty/` to `plugins/CKSMPVotes/` — if you're upgrading an existing zVoteParty install, copy that folder's contents over (or point your database/redis config at the same values) rather than starting fresh. The Java package/class names underneath are unchanged (`fr.maxlego08.zvoteparty.*`) — only the plugin's external identity was renamed, not its internals.
- Fixed a non-compiling `ZVotePartyManager` (duplicate `secretStart()`, missing `secretVote()`) and a couple of other latent bugs (`Optional<Integer>.orElse(0L)` type mismatch, an `Event.callEvent()` override with the wrong return type) that were merged without ever being build-verified.
- Cross-server vote/party sync now hard-depends on [CKSMPCore](https://github.com/CrescentKingdom-Studio/CKSMPCore) and reuses its Redis connection settings (host/port/password/database index/channel-prefix) instead of maintaining a separate, possibly mismatched Redis config.
- Build system ported from Maven to Gradle + Shadow, targeting Java 25 / Paper API 1.21 with a `paper-plugin.yml` manifest, matching CKSMPCore's build.

### Building

Requires CKSMPCore to be built and published to your local Maven repo first (its Gradle build does this automatically):

```
./gradlew build
```

The shaded plugin jar is produced at `build/libs/CKSMPVotes-<version>.jar`.

