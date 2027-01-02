# Pocket

The transactions of the last month, with the balance and a search. Built in about 3.5 hours.

**Start:** open in Android Studio, and run. **Tests:** `./gradlew test`. No keys needed, the API is a fake that fails each second time.

## What to look at first

`PocketViewModel.kt` (60 lines) and `PocketTest.kt`. Everything that can go wrong with money is there.

## Decisions

| Decision | Why | What it costs |
|---|---|---|
| `BigDecimal` from the text that the API sends | `Double` can't represent 0.10 | A little more to write |
| One ViewModel, no use cases, no modules | One screen, and nothing is shared | With a second screen that needs the balance, I'd extract the calculation |
| The balance counts everything, also while searching | A balance that depends on a search would frighten me | I'd ask you whether you see it that way, too |
| The search is in `SavedStateHandle`, the transactions aren't | Typed text can't be loaded again, transactions can | After process death, they're loaded again |

## What's missing, in the order in which I'd do it

1. Offline: Room as the source of truth. That was the first thing I cut, about two hours.
2. Formatting amounts with the currency and the user's language.
3. A screenshot test, and a pass with TalkBack. So far, I've only checked the labels in the code.

## AI

I had the test data and the first version of the screen generated, and changed both. I wrote the ViewModel and the tests myself.
