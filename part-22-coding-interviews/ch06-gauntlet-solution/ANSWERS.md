# Answers

| PR | What happens to the user | The comment that we'd write | Chapter |
|---|---|---|---|
| 1 | Types "tea", and sees the hits for "te", because that answer came later | Request changes. "If the answer for `te` takes longer, it overwrites `tea`. Cancel the old job, or use `mapLatest`." | 2.4 |
| 2 | The first screen stays in memory as long as the app lives | Request changes. "`instance` holds an Activity. `context.applicationContext`, please." | 1.6, 14.4 |
| 3 | The screen freezes while the file is being read | Request changes. "`suspend` doesn't change the thread. `io` is there, but isn't used." | 2.1 |
| 4 | Leaves the screen, and gets "Upload failed" | Request changes. "This also catches the cancellation. Only catch `IOException`." | 2.2 |
| 5 | The name appears, and disappears again when the picture comes | Request changes. "`_state.value` is read before waiting. Load first, and then `update`." | 2.6 |
| 6 | Pays, rotates, and never sees the thank-you. So they pay again | Request changes. "Without a collector, the event is lost. Can `paid` be a state?" | 2.5, 9.3 |
| 7 | Answers a call while writing, comes back, and the text is gone | Request changes. "Rotation isn't process death. `SavedStateHandle` is already there." | 4.2 |
| 8 | The music is paused twice, and with each return once more | Request changes. "Registered in `onStart`, so unregister in `onStop`." | 4.5 |
| 9 | Sees 17.991 as a price | Request changes. "`Double`, and no rounding. Which rounding do we want?" | 10.10 |
| 10 | The list crashes, as the same key comes twice. And after an error, a page is missing | Request changes. "Two things: duplicates when something new is on top, and `page++` before the answer." | 6.4, 21.3 |
| 11 | Sees the old price, and pays the new one | Request changes. "`remember` needs `cents` as a key." | 6.2 |
| 12 | Pays up to three times | Request changes, and a call. "Each try has its own key, so the server can't recognize it. And I'd like a test for it." | 10.10, 21.7 |
| 13 | In India, an order from yesterday afternoon is from "today" until 5:30 in the morning | Request changes. "That's the day in UTC. `zone` is there, but isn't used." | 10.10 |
| 14 | Opens a stranger's page, and it gets our bridge to the app | Request changes, high priority. "`contains` finds our name in any address. Compare the host." | 15.5 |
| 15 | Nothing | **Approve.** "Nice. I first thought of a race, but everything runs on the main thread. Could you put that into an annotation such as `@MainThread`? And a small thing: if everybody leaves before the picture's there, it stays in the map until somebody asks again." | 2.6 |

**Count like this:** one point for the right place, and one more if you've said what happens *to the user*. For PR 15, two points if you approved.
25 or more out of 30: you're ready for this round. Less than 15: read the chapters of the ones you missed, and come back in a week.
