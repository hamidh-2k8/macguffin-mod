package com.emcraft.macguffin.api;

import java.util.Objects;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/**
 * Shared contract between the MacGuffin item code and the authoritative game-state
 * implementation. There is one implementation per logical Minecraft server.
 *
 * This interface deliberately does not depend on Minecraft, Fabric, a database,
 * or custom network packets.
 */
public interface MacGuffinGameState {

    /**
     * Authorizes and records one duplication attempt.
     *
     * Both this method and the delivery callback must run synchronously on the
     * logical server's main thread, never on the physical client.
     *
     * The implementation must:
     * 1. Verify authoritative holder/game state and the global cooldown.
     * 2. Reject ineligible attempts without invoking deliver.
     * 3. Reserve the attempt before invoking deliver, preventing overlapping
     *    or reentrant attempts.
     * 4. Invoke deliver exactly once if authorized.
     * 5. On true, start the global cooldown and record a successful use.
     *    On false (guaranteed no output delivered), release the reservation
     *    without starting the cooldown.
     *
     * The caller validates the actual held MacGuffin and its nonempty contents
     * before calling this method. The delivery callback may only deliver one
     * freshly created normal bundle to the player's inventory or the world.
     * It must return true once that delivery succeeds, and false only when
     * it can guarantee no item was delivered.
     *
     * An exception or an ambiguous delivery must not be treated as a safe
     * failure: fail closed, prevent an immediate repeat grant, and log/reconcile
     * the uncertain operation. A completed delivery must not be granted again
     * just because persistence fails.
     *
     * Cooldown state belongs to the server/game, not to an individual holder,
     * and must not reset on handoff, death, reconnect, or world change.
     *
     * @param playerId UUID of the actual server-side player using the item
     * @param deliver synchronous, at-most-once item delivery operation
     * @return result suitable for server-triggered player feedback
     */
    Result tryDuplicate(UUID playerId, BooleanSupplier deliver);

    enum Status {
        SUCCESS,
        COOLDOWN_ACTIVE,
        NOT_HOLDER,
        DELIVERY_FAILED,
        UNAVAILABLE
    }

    /**
     * remainingCooldownMillis is strictly positive only for COOLDOWN_ACTIVE;
     * it is zero for every other status.
     */
    record Result(Status status, long remainingCooldownMillis) {
        public Result {
            Objects.requireNonNull(status, "status");

            if (status == Status.COOLDOWN_ACTIVE) {
                if (remainingCooldownMillis <= 0) {
                    throw new IllegalArgumentException(
                            "Active cooldown requires a positive remaining duration");
                }
            } else if (remainingCooldownMillis != 0) {
                throw new IllegalArgumentException(
                        "Remaining duration must be zero unless cooldown is active");
            }
        }
    }

    /**
     * Safe fallback until the production game-state implementation is installed.
     * Never grants duplication and never invokes the callback.
     */
    static MacGuffinGameState unavailable() {
        return (playerId, deliver) -> new Result(Status.UNAVAILABLE, 0);
    }
}
