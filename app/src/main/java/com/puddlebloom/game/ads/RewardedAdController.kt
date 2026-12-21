package com.puddlebloom.game.ads

/**
 * Rewarded ad placements defined by Puddle Bloom's fair, zero-energy monetization model:
 * - Extra Undos after the 1 free undo per level
 * - Extra Hints after the 1 free hint per day
 * - Fail Rescue (+3 raindrops) on running out of drops, always alongside free Retry
 */
enum class RewardedAdPlacement(
    val title: String,
    val rewardDescription: String
) {
    EXTRA_UNDO(
        title = "Extra Raindrop Undo",
        rewardDescription = "Rewind your last move & refund 1 drop"
    ),
    EXTRA_HINT(
        title = "Botanical Compass Hint",
        rewardDescription = "Reveal the solver's optimal next colour"
    ),
    FAIL_RESCUE_DROPS(
        title = "Cloudburst Rescue",
        rewardDescription = "Add +3 raindrops to finish this bloom"
    )
}

/**
 * Clean abstraction for rewarded ads.
 *
 * Ships with an in-app simulated sponsor boost so every rewarded flow works offline out of the box.
 * To connect Google AdMob in production, replace the ViewModel's ad trigger with
 * `RewardedAd.load(...)` and invoke `onRewardEarned()` inside `OnUserEarnedRewardListener`.
 */
data class ActiveRewardedAd(
    val placement: RewardedAdPlacement
)
