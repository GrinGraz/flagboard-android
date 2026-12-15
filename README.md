# flagboard-android [![](https://jitpack.io/v/GrinGraz/flagboard-android.svg)](https://jitpack.io/#GrinGraz/flagboard-android)
**The Feature Flag Dashboard**

Flagboard has a small and familiar API that allows you to use "local" remote configurations (AKA Feature Flags) inside your app.
It could be loaded from services like Firebase Remote Config or Apptimize. Also, custom feature flags can be loaded on demand.

## Usage
Add Flagboard to your project in the module level `build.gradle`

```groovy
dependencies {
    implementation 'com.github.GrinGraz:flagboard-android:Tag'
}
```

First, initialize Flagboard in your `Application` file.

```kotlin
Flagboard.init(applicationContext)
```

Then, load your feature flags into Flagboard. There is a `ConflicStrategy` to keep or replace when feature flags are loaded.
```kotlin
val mapOfFlags: Map<String, Any> = mapOf()
Flagboard.loadFlags(mapOfFlags, ConflictStrategy.Keep)
```

Afterward, the feature flags can be retrieved in your app with functions by value type.

```kotlin
val isFeatureEnabled: Boolean = Flagboard.getBoolean(stringKey)

if (isFeatureEnabled) {
    doSomethingGreat()
}
```

To display the Flagboards dashboard with the list of your loaded remote configuration call
```kotlin
Flagboard.open(context)
```

Then you will see this.

![image](https://github.com/GrinGraz/flagboard-android/assets/6061374/b12116f6-b714-493f-884e-492c19332476)

Here, you can modify the feature flags that will persist after a full restart of the app.

Also, Flagboard can be reset anywhere.

```kotlin
Flagboard.reset()
```

To retrieve the current status
```kotlin
Flagboard.getState()
```

## Local development (Maven Local)
To debug Flagboard inside a consumer app without publishing a release, publish it to your local Maven repository (`~/.m2`). Requires JDK 17:

```bash
APP_VERSION_NAME=1.3.0 APP_BUILD_NUMBER=TEST ./gradlew :flagboard-android:publishToMavenLocal
```

This publishes `com.github.GrinGraz:flagboard-android:1.3.0-TEST` (AAR + sources). Without the env vars, the default release version is used.

In the consumer project:
1. Make sure `mavenLocal()` is declared as a repository (ideally first).
2. Point the dependency to the local version, e.g. in `libs.versions.toml`: `flagboard_version = "1.3.0-TEST"`.
3. Sync Gradle. After re-publishing the same version, use `--refresh-dependencies` or bump `APP_BUILD_NUMBER` (e.g. `TEST2`). Using `APP_BUILD_NUMBER=SNAPSHOT` makes Gradle always re-resolve it.
4. Revert the version before committing, and optionally clean up `~/.m2/repository/com/github/GrinGraz/flagboard-android/<version>`.

> ⚠️ Never publish locally using a real release version (e.g. `1.2.0`): `mavenLocal()` would shadow the JitPack artifact in your local builds.


