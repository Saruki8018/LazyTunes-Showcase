# LazyTunes

An Android app for playing and managing the music already on your phone: no ads, customizable look.

> This is a **showcase repository**: a description and a selection of representative code. The full source lives in a private repository.

| Library | Now Playing | Color editor |
|---|---|---|
| ![Library](docs/library.png) | ![Now Playing with synced lyrics](docs/nowplaying.png) | ![Theme color settings](docs/colors.png) |

| Library in landscape | Tags in landscape |
|---|---|
| ![Library in landscape](docs/library-landscape.png) | ![Tags in landscape](docs/tags-landscape.png) |

## Features

- **Playback:** persistent queue, weighted shuffle, sleep timer, widget, Android Auto.
- **Library:** MediaStore scanning, search, folders, tags, playlists, favorites, history and statistics.
- **Lyrics and metadata:** synced LRC lyrics, lyrics editor, metadata and cover art editing.
- **Appearance:** 8 theme packs, seasonal decorations, several visualizer styles; Vietnamese, English and Japanese UI.
- **Utilities:** data backup, duplicate finder, batch lyrics download.
- **Mini games:** Beat Tap, Beat Pad, Beat Dash, Beat Echo, Beat Order.

## Tech stack

Kotlin, Jetpack Compose, Material 3, Media3 (ExoPlayer), Room, Koin, Coroutines/Flow. Min SDK 26.

## Design decisions (with code)

**Shuffle that repeats less.** Songs played often or recently get a lower weight. A square root of the play count and a minimum weight keep favorites from always sinking to the bottom.

**Pressing shuffle must change the order.** If the result matches the previous order, one pair of neighboring songs is swapped. The change is small, so the weighting is almost untouched.

**M3U import does not guess.** Entries are matched by full path, then relative path, and only then by file name. A file name found in several places is reported as unmatched. Files that are not UTF-8 are read as Latin-1.

**Fault-tolerant LRC parsing.** Several timestamps per line are supported, word-level time tags are stripped, and malformed lines are skipped.

**Identifying a music file without reading all of it.** A hash of the first MB, the last MB and the file size is enough for a personal library.

## Code excerpts

| File (under `src/main/kotlin/com/wondertunes`) | What it does |
|---|---|
| `domain/usecase/SmartShuffleUseCase.kt` | Weighted random shuffle without repeats |
| `domain/usecase/ShuffleQueueUseCase.kt`, `ShuffleGuard.kt` | Plain shuffle that guarantees a new order |
| `domain/usecase/M3uMatching.kt` | Decodes M3U and matches entries to the library |
| `util/LrcParser.kt` | Parses synced lyrics |
| `util/SmartHash.kt` | Identifies music files |
| `domain/model/Song.kt` | Trimmed model so the excerpts build |

Run the tests (JDK 17 or newer):

```bash
./gradlew test
```

## How it was built

Developed with AI assistance. I own the requirements, the testing and the design decisions.
