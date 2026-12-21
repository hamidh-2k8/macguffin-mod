# PROJECT MACGUFFIN
This is a minecraft mod that is super cool and will DEFEAT the 2 week minecraft phase FOREVER!!!

## TODO:

- Server-Side State
  - [X] Create a DB Schema (tracking Handoffs, Stashing, and Usage/Cooldown)
  - [ ] Create a Database Adapter that interacts with the DB and provides structured data to the rest of the mod.
  - [ ] Create a static class to manage the game state in-memory (committing to DB often)
  - [ ] Figure out how to display game state and updates.
    - Bossbar display for displaying current holder name
    - Scoreboard display for cooldown time, last known coords (if applicable, with dimension).
    - Title/Subtitle alerts for events (handoffs, cooldown reset)
    - Glowing effect for current MacGuffin-holder.
  - [ ] If dropped item is despawned or otherwise destroyed, give a new one to the last holder.
  - [ ] Create a command to give the MacGuffin to a random player (to be used at the start of the game - won't work if the Handoffs table has entries)
- Client-Side Logic
  - [X] Create special type of bundle (ideally using extension of the normal bundle)
    - Should have an enchantment glint
    - Cannot be burned
    - Cannot be e-chested (attempt to catch edge-case where bundle is inside of shulker, otherwise disable shulker storage).
    - Right-click action override - instead of throwing out latest item, it should trigger a dupe
  - [X] Implement Dupe Behavior - Creates a new bundle in the inventory (or thrown as an item if full) with the same contents as the MacGuffin.
  - [X] Implement dupe-checking - A dupe cannot occur if the cooldown period is not yet over.
    - Implement a custom API for asking the server whether the item can be duped or not, implement the response server-side.
    - Handle dupe attempt during cooldown - When used, the MacGuffin either behaves like a normal bundle OR emits a particle effect to signal that it is unable to dupe.