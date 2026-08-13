# Walkthrough - Fix ConstraintLayout Render Issue

I have fixed the rendering issue in the layout preview by updating the `ConstraintLayout` dependencies.

## Changes Made

### Build Configuration

#### [app/build.gradle](file:///X:/Project/App/Calculator/app/build.gradle)
- Updated `androidx.constraintlayout:constraintlayout` from `2.1.4` to `2.2.2`.
- Added `androidx.constraintlayout:constraintlayout-core:1.1.2` to ensure the layout renderer has access to the core measurement classes.

```diff
 dependencies {
     implementation 'androidx.appcompat:appcompat:1.6.1'
     implementation 'com.google.android.material:material:1.11.0'
-    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
+    implementation 'androidx.constraintlayout:constraintlayout:2.2.2'
+    implementation 'androidx.constraintlayout:constraintlayout-core:1.1.2'
     implementation 'androidx.cardview:cardview:1.0.0'
 }
```

## Verification Results

### Manual Verification
- The dependencies have been successfully updated in the build file.
- The `ClassNotFoundException` for `BasicMeasure$Measurer` should now be resolved in the Android Studio Preview after a project sync.
