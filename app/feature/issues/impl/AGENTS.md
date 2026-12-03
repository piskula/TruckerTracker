# feature:issues:impl

UI and logic for the issues feature. Screens: list, search, detail, create, edit.

## Screens

### Issues List (`list/`)

| File | Description |
|------|-------------|
| `IssuesScreen.kt` | Top-level screen (while `IssuesState.isChecklistButtonVisible`, a `SmallExtendedFloatingActionButton` "Checklist" using `warning`/`onWarning` colors stacked above the `+` FAB opens `ChecklistNavKey`; labelled while the list is at the top, icon-only once scrolled) + `IssueList`, `LoadingContent` (shimmering skeleton list), `ErrorContent` (`ErrorState` fed with the paging refresh error mapped to a `FailureReason`), `EmptyContent` composables |
| `IssuesViewModel.kt` | Loads issues, handles filter selection and refresh. Derives the Checklist button from `ChecklistRepository.status` (`core:checklist`): shown when `Pending`, and for drivers when the status is `Unavailable`; hidden while `Unknown`, `NotRequired` or `Completed` |
| `IssuesState.kt` | `IssuesState` (`userInfo`, `selectedFilter`, `isChecklistButtonVisible`) + `IssuesUserInfo`, `IssueFilter` |
| `IssuesAction.kt` | `SelectFilter`, `Retry`, `Refresh` |
| `IssueCard.kt` | Card composable — role-aware (driver sees assignee, mechanic sees reporter) |
| `IssueCardSkeleton.kt` | Shimmer skeleton mirroring `IssueCard`'s layout, shown by `LoadingContent` during initial/refresh load |
| `IssueCardState.kt` | `@Immutable IssueCardState(issue, role)` — passed to `IssueCard` |
| `IssueCardRole.kt` | `sealed interface IssueCardRole { Driver, Mechanic }` |

**Role logic in `IssuesScreen`:**
- `isMechanic = !isDualRole && userInfo?.isMechanic == true`
- `isDriver = !isDualRole && !isMechanic`
- Dual-role defaults to `IssueCardRole.Driver`

### Issue Search (`search/`)

Opened from the search button in the issues list toolbar (left of the profile icon), with the same
slide-from-end transition as the issue detail. Issues are looked up by their running number through
the existing `IssueRepository.getIssue(id)` call — there is no search endpoint. A 404 is distinguished
from other failures via `ApiException.isNotFound()` (`core:common/network`), not a raw status-code
check, so the ViewModel never has to know the underlying HTTP status.

| File | Description |
|------|-------------|
| `IssueSearchScreen.kt` | Toolbar with a back button + `SearchBarActive` (numeric keyboard, auto-focused), plus the blank/skeleton/result/not-found/failed content states |
| `IssueSearchViewModel.kt` | Filters the query down to digits, debounces it by 300 ms and looks the issue up; `flatMapLatest` cancels an in-flight lookup whenever the query changes. Caches `Found`/`NotFound` results per issue id in-memory for the ViewModel's lifetime, so re-typing an id already resolved this visit (e.g. backspacing then retyping) skips the network call; `Error` results are never cached, so a failed lookup is retried on the next visit |
| `IssueSearchState.kt` | `IssueSearchState(query, content)` + `IssueSearchContent` (`Blank`, `Loading`, `NotFound`, `Error`, `Found`) |
| `IssueSearchAction.kt` | `ChangeQuery` |

A 404 from the lookup maps to `IssueSearchContent.NotFound`; any other failure maps to
`IssueSearchContent.Error`. Results reuse `IssueCard`/`IssueCardSkeleton` from the list screen, so a
found issue opens its detail exactly like a list row does.

### Issue Detail (`detail/`)

| File | Description |
|------|-------------|
| `IssueDetailScreen.kt` | Shows full issue: status, priority, description, history, photos, action buttons. The toolbar's Share button (every role, every load state) shares `issueAppLinkUrl(issueId)` from `:core:app-links` through `rememberTextSharer()` |
| `IssueDetailSkeleton.kt` | Shimmer skeleton mirroring the loaded layout (people strip, header, history, photos), shown while `content` is `Loading` |
| `IssueDetailViewModel.kt` | Loads issue + history + attachments, handles status transitions |
| `IssueDetailState.kt` | Sealed state with loading/error/content variants; `IssueDetailContent.Error` carries a `FailureReason` so the screen's `ErrorState` can tell "no internet connection" apart from other failures |
| `IssueDetailAction.kt` | `StartIssue`, `ResolveIssue`, `AssignIssue`, `AddComment`, `UploadPhoto`, `DeletePhoto`, `ResolveConfirmDismiss` |

#### Start Working (`detail/startworking/`)

A `BottomSheet` for picking the mandatory repair type + vehicle system, shown from `IssueDetailScreen`
when the mechanic taps "Start Working" — decomposed into its own screen-shaped unit (own ViewModel,
State, Action, Event) rather than folded into `IssueDetailViewModel`, since it owns its own submit
call independent of the rest of the issue detail screen's concerns. `RepairType`/`VehicleSystem` are
fixed enums (`core:issue/model`), so the sheet has no options to fetch — it renders `RepairType.entries`/
`VehicleSystem.entries` directly and only makes one network call, on confirm.

| File | Description |
|------|-------------|
| `StartWorkingSheet.kt` | `BottomSheet` content + a generic `RadioOptionList<T>` (always-visible vertical list, `CheckCircle`/`RadioButtonUnchecked` per row — explicit single-choice semantics, unlike a chip row) and the `displayName()` string-resource mapping (all private to this file) |
| `StartWorkingViewModel.kt` | Holds the two selections, calls `IssueRepository.startIssue(...)` on confirm |
| `StartWorkingState.kt` | `StartWorkingState` (selections, `isSubmitting`, `canConfirm`) |
| `StartWorkingAction.kt` | `SelectRepairType`, `SelectVehicleSystem`, `Confirm` |
| `StartWorkingEvent.kt` | `Started(issue: Issue)` — one-shot event `IssueDetailScreen` collects to dismiss the sheet and forward the updated `Issue` to `IssueDetailViewModel` via `IssueDetailAction.IssueStarted` |

Note: `koinViewModel()` scopes `StartWorkingViewModel` to the issue detail screen's own
`ViewModelStoreOwner`, so the same instance (and its last selections) persists across dismiss/reopen
within one visit to the issue — intentional, not a bug, since nothing about the issue changes between
opens.

### Create Issue (`create/`)

| File | Description |
|------|-------------|
| `CreateIssueScreen.kt` | Form for title, description, vehicle, priority, photos |
| `CreateIssueViewModel.kt` | Validates + submits new issue; preselects `VehicleRepository.getVehicles()`'s `defaultVehicle` (the driver's remembered truck, or trailer if no truck is remembered) and records the used vehicle on successful submit (`recordVehicleUsage`) |
| `CreateIssueState.kt` | Form state with field values and validation. `vehicles` is `VehiclesContent` from `:core:ui-library` |
| `CreateIssueAction.kt` | Field changes + submit |
| `CreateIssueEvent.kt` | `NavigateBack(issueId)` on success |

### Shared Form Building Blocks

| File | Description |
|------|-------------|
| `SubmitStatus.kt` | `SubmitStatus` state definition, shared by create and edit |
| `IssueFormFields.kt` | `Card`, `InputField`, `PrioritySelector`. The vehicle picker (`VehicleSelector`, `VehiclesContent`, `toVehiclesContent()`) lives in `:core:ui-library`'s `vehicle` package because the checklist feature uses it too |
| `PhotoSourceSheet.kt` | `BottomSheet` offering "Take photo" or "Choose from gallery", shown by the create and detail screens' add-photo buttons. The screens own FileKit's `rememberCameraPickerLauncher` and `rememberFilePickerLauncher`; both deliver a `PlatformFile` through the existing photo actions, and cancellation or a denied camera permission returns `null` and is ignored |

### Full Screen Photo (`FullScreenPhoto.kt`)

Standalone composable to display a single attachment full-screen.

## Navigation (`navigation/`)

| File | Description |
|------|-------------|
| `IssuesEntryProvider.kt` | Registers all screen entries for `IssuesNavKey`, `IssueSearchNavKey`, `IssueDetailNavKey`, `CreateIssueNavKey`, `FullScreenPhotoNavKey` |
| `IssueDetailNavKey.kt` | Internal nav key carrying `issueId: Long` |
| `IssueSearchNavKey.kt` | Internal nav key for the search screen |
| `CreateIssueNavKey.kt` | Internal nav key |
| `FullScreenPhotoNavKey.kt` | Internal nav key carrying photo URL |

## Depends On

- `:feature:issues:api`
- `:feature:checklist:api` — `ChecklistNavKey`, the navigation target of the toolbar checklist icon
- `:core:issue` — `IssueRepository`, `IssueAttachmentRepository`, all domain models
- `:core:user` — `AuthManager`, `UserRepository`, `UserRole`
- `:core:vehicle` — `VehicleRepository`, `Vehicle`, `VehicleType`
- `:core:checklist` — `ChecklistRepository.status`, which drives the Checklist button
- `:core:app-links` — `issueAppLinkUrl`, the link the issue detail Share button sends
- `:core:navigation` — `Navigator`
- `:core:ui-library` — all UI components
- `:core:common` — `Logger`, `DispatcherProvider`

