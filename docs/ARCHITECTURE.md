# v0.3 implementation

One Android application module and an optional isolated development probe. Compose renders screens from a ViewModel. The ViewModel reads the bundled arrays.json file and restores a serialized Progress snapshot from Room on startup. A single writer persists snapshots in order. The current build saves completed steps on Continue, wrong attempts on selection and review state on rating. Unsubmitted selections, hint visibility (the highest level requested is recorded) and partially played Arena rounds are transient.

Study.kt contains the answer rules and sorted pair game. A target always has two distinct positions. Values are unique and sorted, so an extreme sum eliminates one endpoint. The accepted move is derived from that sum. No input generator can end in a single-position answer if the learner follows the accepted moves.

ReviewScheduler.kt adapts KanjiForge FSRS-5 for cards. A lesson unlocks its own questions in Library. Never-reviewed cards appear first. A lapse schedules another review in ten minutes. A correct response during the lesson is separate from rating delayed recall. Completed IDs are a set, so replaying does not add XP. The current profile is a small local snapshot. Portability.kt maps v0.2 ordinal positions to explicit question IDs. Existing review and mistake keys already match those IDs. Local progress remains a Room snapshot. Profile uses Android document pickers for schema 1 JSON. The SHA-256 checksum covers the Kotlin-serialized progress data in field order with default values omitted. Backup loading validates its shape, known IDs, cursor ranges, review state and dates. It rejects files over 2 MB. A private AtomicFile holds one prior profile. Preferences and indexed history can be separated as the catalogue grows.

## Traversal and assessment
Traversal.kt builds immutable visits over a bounded input. The moving index, sum, extrema, frequency, first match and second distinct maximum come from the same prefix. Search stops on its first hit. LoopLab.kt presents the variables relevant to the selected mode. Playback state survives rotation on the same screen, while lesson progress persists across restarts.

Progress.boss defaults to an untouched run. Default values are omitted when serialising, preserving the checksum of v0.3 backups. The ordered merge favours the highest run, then the furthest cleared stage. Every correct submission advances one stage. Incorrect attempts increment the miss count. On the fifth success or any subsequent run, the single 250 XP reward is included in the computed total. A rematch advances the run and resets the stage and miss counters. The first set of scores is fixed for reproducibility. Later runs use seeded inputs, with a repeated maximum and at least two distinct values.

## Pointer playback and Shift Sentinel
Pointers.kt records snapshots for each comparison, swap or compaction decision. PointerLab.kt animates the identity of each swapped cell, including equal values. The teaching player stores history to support stepping backwards. Space complexity notes describe the algorithm itself. For comparable results, both pair search methods take the same sorted input. Their check counts include the successful comparison and exclude the final no-match annotation.

The second encounter uses the same stage rules as the Guardian and a separate defaulted sentinel field. Old JSON checksums remain readable because default state is omitted. Merge selects the furthest run and stage separately for each boss. Independent victories contribute 250 XP each. Rematches use seeded inputs.

## Visual system
Midnight background #0D1117, graphite panels, orange primary actions, cyan active cells and green completion. Paper, OLED and system options are available. Plus Jakarta Sans for prose and JetBrains Mono for code. Byte is an original Android vector. Buttons, index labels, pointer letters and sum feedback work together to explain the active positions.
