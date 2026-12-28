# Playing the alpha
Press J after the first server report. Change the binding in Controls. The Journal shows local time, comfort, wallet, bank, sales, population, leader, local news and food stocks. Theme, HUD position and scale cycle on click and persist in config/everworld-hud.txt. The HUD is hidden while a screen is open.

* Hold wheat and sell one for two copper. Buy bread at the displayed market price with an empty inventory slot. Markets have finite budgets and stock.
* Deposit or withdraw ten copper. In survival, convert wallet funds into coins worth 1, 100 or 10,000. Hold one to redeem. No coin recipes are registered.
* Hold ordinary white wool and toggle the coat. Keep a free slot to remove it. The coat influences comfort separately from armor. Water and rain cool you. Shelter moderates the effect. Extreme temperatures do no damage.
* In wilderness hold 16 oak logs and found a camp. This records a founder and creates a regional market. No buildings or land protections appear.
* Hold a furnace and run `/everworld bakery` with 20 copper to open a local bakery. One is allowed per town. A worker buys grain, bakes, and sells into local demand. Surplus above 20 returns to your wallet. Inspect with `/everworld business`.
* Crouch and interact with a villager empty-handed for a local remark. Vanilla behavior continues.

Operators can run `/everworld admin status`, `audit`, `pause`, `step`, `resume` and `length 30` under the same admin prefix. Step advances one simulation day while paused. Status shows cumulative day, town count, issued funds, ledger difference, clock and daily work time in nanoseconds and pause state.

## Contracts
In survival, use Contracts & bakery in the Journal. Post reserves 20 copper for eight wheat. A different player holding eight plain wheat can deliver in the same region and receive the escrow and one reputation point. Collect with a free slot. Unfilled orders refund at the seven-day deadline. Towns can request grain during shortages. Each town has one order slot. Creative players can inspect accounts but cannot transact.
