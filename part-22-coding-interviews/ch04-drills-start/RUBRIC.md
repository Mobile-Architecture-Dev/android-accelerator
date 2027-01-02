# Grading sheet for a drill

Ask somebody else to fill it in. If nobody's there: wait a day, and grade your own work like a stranger's.
Two points per line. Zero: missing. One: there, but shaky. Two: good.

| | What you check | How you check it |
|---|---|---|
| 1 | It compiles, and the main path works | Run it once, without explaining anything |
| 2 | Loading, empty, error, and a way out of the error | Turn on airplane mode, and search for "xyz" |
| 3 | Nothing is lost with rotation | Rotate in the middle of typing |
| 4 | Nothing important is lost with process death | Home, `adb shell am kill <package>`, back over Recents |
| 5 | One immutable state, changed in one place | Search for `var` and `Mutable` in everything that's public |
| 6 | The screen knows no API, and the ViewModel knows no View | Read the imports |
| 7 | Old answers never win | Type fast, with a slow fake |
| 8 | Names, small functions, no dead code | Read it aloud |
| 9 | At least two tests for the part where the thinking is | Break that part. Is a test red? |
| 10 | Usable with TalkBack and large text | Turn on both, and do the main path |
| 11 | The change in the middle fit in, without a rewrite | Count the files that you had to touch |
| 12 | You explained trade-offs while you were coding | Listen to the recording |

**20 or more:** ready. **14 to 19:** practice the lines with a zero. **Less than 14, but line 1 has two points:** normal for the first drill.
**Line 1 has zero points:** nothing else counts. Next time, build less.
