## What
<!-- One or two sentences on what this PR changes. -->

## Why
<!-- The problem, issue link, or motivation. Closes #123 -->

## How
<!-- Approach, notable design decisions, anything reviewers should look at first. -->

## Testing
<!-- What you ran or checked: in-game steps, runData, runServer, etc. -->

## Screenshots
<!-- Before/after for visual changes (textures, models, GUIs). Delete if not applicable. -->

## Checklist

**Build and formatting**
- [ ] Builds locally and Spotless formatting is clean
- [ ] `runData` was run and assets generated correctly
- [ ] JSON and language files are valid, and new registry entries have `en_us.json` keys

**Safety**
- [ ] No client-only classes (`net.minecraft.client`, renderers, screens) in common or server code
- [ ] Verified a dedicated server starts with this change
- [ ] New or changed packets are registered, and handlers validate input and run on the main thread
- [ ] Nullable values in AI goals and event handlers are guarded, and `@Nullable` is used where needed

**Hygiene**
- [ ] No secrets, debug output, or stray TODO/FIXME in the diff
- [ ] `CHANGELOG.md` is updated
- [ ] Version is bumped in `gradle.properties` (PRs into `main`)