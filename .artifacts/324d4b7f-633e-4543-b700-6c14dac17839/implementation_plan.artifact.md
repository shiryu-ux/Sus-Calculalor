# Implementation Plan - Project Cleanup

This plan involves removing unused resources (drawables, strings, colors), deleting redundant folders, and cleaning the build environment.

## User Review Required

> [!IMPORTANT]
> I will be deleting the `.android/` folder from the project root as it is typically misplaced there. I will also delete `bg_display_card.xml` as it is not referenced in any layout or code.

## Proposed Changes

### [Component] Resources

#### [DELETE] [bg_display_card.xml](file:///X:/Project/App/Calculator/app/src/main/res/drawable/bg_display_card.xml)
- Unused drawable.

#### [MODIFY] [strings.xml](file:///X:/Project/App/Calculator/app/src/main/res/values/strings.xml)
- Remove unused strings: `tap_to_unlock`, `restore_purchase`.

#### [MODIFY] [colors.xml](file:///X:/Project/App/Calculator/app/src/main/res/values/colors.xml)
- Remove unused colors: `accent_teal_start`, `accent_teal_end`, `success_green`.

### [Component] Source Code

#### [MODIFY] [MainActivity.java](file:///X:/Project/App/Calculator/app/src/main/java/com/example/coolcalc/MainActivity.java)
- Revert the `switch` statement in `onEqualsPressed` to an `if` statement to avoid the "too few case labels" warning and maintain idiomatic Java for guard clauses.

### [Component] File System

#### [DELETE] `.android/`
- Remove the empty `.android/` directory from the project root.

## Verification Plan

### Automated Verification
- Run `./gradlew clean` to ensure a clean build state.
- Use `grep` to verify that deleted resources are indeed unreferenced.
- Use `analyze_file` to ensure `MainActivity.java` is warning-free (except for `R` resolution).

### Manual Verification
- None required for cleanup.