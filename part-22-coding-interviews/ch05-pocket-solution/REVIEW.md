# What a reviewer finds in Kim's submission

| | What | Where | Weight |
|---|---|---|---|
| 1 | Money as `Double`: the balance shows 0.30000000000000004 | `show()` | High |
| 2 | No network looks like an empty account | `catch` in `load()` | High |
| 3 | The search is gone after process death, although `saved` is there | `onQuery` | High |
| 4 | No test at all | | High |
| 5 | A key in the code (here, a fake one) | `API_KEY` | High |
| 6 | Catches `Exception`, and so the cancellation, too | `load()` | Medium |
| 7 | The screen can change the state: `MutableStateFlow` and a `var` list are public | | Medium |
| 8 | A base class, an interface, and a use case that only pass something on | `BaseUseCase` and friends | Medium |
| 9 | The search is case-sensitive | `show()` | Medium |
| 10 | One commit: "final" | `GITLOG.txt` | Medium |
| 11 | Commented-out code, and "TODO clean up" | | Low |
| 12 | The README says how to start it, and nothing about why | `README.md` | Medium |

Notice number 8 next to number 4: time was spent on layers that nobody needed, and not on a test that everybody would have wanted.
