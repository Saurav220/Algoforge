# v0.2 implementation

One Android application module and an optional isolated development probe. Compose renders screens from a ViewModel. The ViewModel reads the bundled arrays.json file and restores a serialized Progress snapshot from Room on startup. A single writer persists snapshots in order. The current build saves completed steps on Continue, wrong attempts on selection and review state on rating. Unsubmitted selections, hint visibility and partially played Arena rounds are transient.

Study.kt contains the answer rules and sorted pair game. A target always has two distinct positions. Values are unique and sorted, so an extreme sum eliminates one endpoint. The accepted move is derived from that sum. No input generator can end in a single-position answer if the learner follows the accepted moves.

ReviewScheduler.kt adapts KanjiForge FSRS-5 for cards. A lesson unlocks its own questions in Library. Never-reviewed cards appear first. A lapse schedules another review in ten minutes. A correct response during the lesson is separate from rating delayed recall. Completed IDs are a set, so replaying does not add XP. The current profile is a small local snapshot. Before expanding, introduce explicit question IDs, schema migrations, portable backup validation, a preference store and indexed history tables. Keep review times and existing card IDs intact.

## Visual system
Midnight background #0D1117, graphite panels, orange primary actions, cyan active cells and green completion. Paper, OLED and system options are available. Plus Jakarta Sans for prose and JetBrains Mono for code. Byte is an original Android vector. Buttons, index labels, pointer letters and sum feedback work together to explain the active positions.
