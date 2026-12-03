# core:ui-library

The single source of truth for all UI — theme, icons, and every reusable Compose Multiplatform component.
Feature modules must never import `androidx.compose.material3` directly; use this module instead.
KMP module: components and their `@Preview` functions together in the same file in `commonMain`.

## Theme

| Symbol | Usage |
|--------|-------|
| `TruckTrackTheme { }` | Root theme wrapper. Use in every `@Preview`. |
| `AppTheme.colors` | Color tokens: `primary`, `onPrimary`, `surface`, `onSurface`, `onSurfaceVariant`, `negative`, `warning`, `positive`, `primaryContainer`, `warningContainer`, `positiveContainer`, etc. |
| `AppTheme.typography` | Text styles: `titleLarge`, `titleMedium`, `titleSmall`, `bodyLarge`, `bodyMedium`, `bodySmall`, `labelSmall`. |
| `Shapes.CardShape` | Standard card corner radius. |

## Icons

`TruckTrackIcons` — single object containing all icon references. Always add new icons here, never import Material icon classes directly in feature modules.

Illustrations belong in the separate `TruckTrackIllustrations` object: it exposes `DrawableResource`
values, while `TruckTrackIcons` exposes `ImageVector` icons. Use
`Image(painter = painterResource(TruckTrackIllustrations.NoConnection), ...)` without tinting.
Only `illustrations/TruckTrackIllustrations.kt` may access illustration drawables through `Res.drawable`;
name those resources with an `_illustration` suffix. `TruckTrack > UseTruckTrackIllustrations`
enforces this in Detekt, while leaving photography such as the sign-in hero alone.
This includes illustrations used by only one feature.

Key icons: `Person`, `Build`, `AccountCircle`, `Add`, `Back`, `CheckCircle`, `RadioButtonUnchecked`, `ArrowUpward`, `ArrowDownward`, `Remove`, `Truck` (custom), `Trailer` (custom), `Checklist`, `Search`, `MoreVert`, `Send`, `Share`, `ChatBubbleOutline`, `Info`, `Language`, `Error`, `NoConnection`.

## Components

| Component | File |
|-----------|------|
| `Text` | Wraps `BasicText` with `AppTheme.typography` defaults |
| `Icon` | Wraps `androidx.compose.foundation` icon |
| `Button`, `IconButton`, `TopBarIconButton` | Styled buttons |
| `FloatingActionButton`, `SmallExtendedFloatingActionButton` | Primary FAB; a 40 dp secondary FAB with configurable `containerColor`/`contentColor` (defaulting to `primaryContainer`/`onPrimaryContainer`) that shows icon + label when `expanded` and collapses to the icon only (label becomes its content description) |
| `Chip`, `FilterChipRow` | Filter chips for list screens — `FilterChipRow` scrolls horizontally in a single line (`LazyRow`), always has a non-null `selectedItem` |
| `DashboardTopBar` | Top bar with title + subtitle + actions slot. |
| `Toolbar` | Standard back-arrow toolbar |
| `BottomSheet` | Styled modal bottom sheet |
| `ConfirmationDialog` | Two-button confirmation dialog |
| `InfoDialog` | Single-dismiss-button read-only info dialog with a generic content slot |
| `LoadingSpinner` | Full-screen loading indicator |
| `ErrorState` | Full-screen load-failure state: illustration, message, Retry button, with side padding and scrolling for short windows or large text. Takes a `FailureReason` (`core:common`), never a `Throwable`: `NoConnection` shows a side-view truck with an overlapping crossed-out Wi-Fi cloud and the no-internet message, `Other` shows a front-facing truck with an overlapping amber wrench triangle and the caller's `message`. Both themes use the same illustration assets. `retryButtonModifier` carries the screen's test tag |
| `SkeletonBox` | Shimmer loading placeholder |
| `ShimmerGroup` (composable, `modifier` package) | Wraps a subtree so every `SkeletonBox`/`Modifier.shimmer()` inside shares one synchronized animation instead of pulsing independently |
| `PullToRefresh` | Pull-to-refresh wrapper |
| `SectionLabel` | Section header label |
| `Switch`, `Checkbox` | Form controls — `Switch` takes `enabled` to lock it while a change is in flight |
| `TextField` | Themed `BasicTextField` wrapper — always sets `cursorBrush` to `AppTheme.colors.onSurface` so callers can't forget it (and get an invisible black cursor in dark mode); `decorationBox` slot for per-screen chrome (labels, underlines, placeholders) |
| `SearchBarActive`, `SearchBarInactive` | Search UI — `SearchBarActive` takes `keyboardOptions` (e.g. a numeric-only keyboard) and `autoFocus` to open the keyboard as soon as the search screen appears. Tracks cursor position internally via `TextFieldValue`, resynced from `query` whenever it diverges from the field's own last-typed text (e.g. the screen is recomposed fresh after returning from a pushed destination, the caller clears `query` externally, or the caller filters/truncates what was typed) — the cursor always lands at the end of the resulting text rather than jumping to the start |
| `DateRangePickerDialog` | Date range picker |
| `NavigationBar` | Bottom navigation bar |
| `VehicleSelector`, `VehiclesContent` (`vehicle` package) | Inline expanding vehicle picker shared by issues and checklist. Lists `preferredTruck`/`preferredTrailer` under "Recently used", then `otherVehicles`. `placeholder`/`placeholderType` customize the empty state. `CategorizedVehicles.toVehiclesContent()` maps every vehicle; `toVehiclesContent(type)` keeps only one `VehicleType` for a per-type picker |

## Clipboard

`Clipboard.setText(String)` writes plain text through Compose's suspend `Clipboard.setClipEntry` API,
with native `ClipEntry` construction for Android and iOS. Use it with `LocalClipboard.current` in a
composition-scoped coroutine rather than the deprecated `LocalClipboardManager`.

## Sharing

`rememberTextSharer()` returns a `(String) -> Unit` that opens the native share sheet with plain
text — an `ACTION_SEND` chooser on Android, a `UIActivityViewController` presented from
`LocalUIViewController` on iOS (anchored to the screen centre for iPad popovers).

## Modifiers

| Modifier | Purpose |
|----------|---------|
| `Modifier.shimmer()` | Shimmer loading effect. Syncs to the nearest `ShimmerGroup` if composed within one, otherwise animates independently. |
| `Modifier.cardModifier()` | Standard card shape + background |
| `Modifier.collapsingToolbar()` | Scrolling toolbar collapse |
| `Modifier.sharedTransitionModifier()` | Shared element transitions |

## Animations

`NavEntryTransitions` — standard enter/exit transitions for Navigation 3 entries.

## Depends On

- Compose Multiplatform (`org.jetbrains.compose`): runtime, foundation, material3, icons
- `androidx.navigation3:navigation3-ui`
- `:core:common` — `FailureReason`
- `:core:vehicle` (`api`) — `Vehicle`, `VehicleType`, `CategorizedVehicles` appear in the vehicle picker's public API

## Rules

- All new reusable components go here.
- Never expose `material3` types in public function signatures — wrap them.
- Always add a `@Preview` for every new component in the same file as the composable.
- Product illustrations follow `../../../.claude/rules/illustrations.md` and the notification-permission
  artwork from PR #85. All illustrations, including that one, live in `commonMain/composeResources/drawable/`.
