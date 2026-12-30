# Stellar Blade Native

Standalone Android project for the Stellar Blade Switch 2 profile. It keeps the app UI, touch controls and single-title pack flow in this repository; the shared Android runtime source is pinned as the `runtime` submodule.

## Current state

- The app has reached the game world on the tested Odin 3 setup. Rendering still has visible artifacts and measured native frame rates vary by scene and driver; this is an experimental port, not a claim of full-game compatibility or a performance target.
- No game dump, keys, imported driver, `Lossless.dll`, or generated per-game Vulkan shader library is included. The user-generated `dmsh_vk.lib` stays local and is ignored by Git.
- ARM64 runtime libraries are in `jni/arm64-v8a/`. Their source base and the local native source overlay are documented in [`runtime-source/README.md`](runtime-source/README.md).
- Third-party license notices are in [`android/NOTICE.md`](android/NOTICE.md).

## Get the source

Clone this repository with its pinned runtime source:

```sh
git clone --recurse-submodules https://github.com/noname3323/stellar-blade-native.git
```

The native library source base is FoxStream commit `d7b098f95bf9db3d65cbf80344049c58eea051c4`. Apply the standalone overlay described in [`runtime-source/README.md`](runtime-source/README.md) when rebuilding the native components.

## Build

Open `android/app` as the Gradle project. The build expects the `runtime` submodule and ARM64 libraries from `jni/arm64-v8a/`. Before rebuilding native libraries, run `powershell -ExecutionPolicy Bypass -File runtime-source/apply-overlay.ps1`. Gradle output goes to the repository's ignored `build/` and `out/` directories. A local `android/app/signing.properties` may point to a signing key; it is ignored and must not be committed. Without it, Android Gradle uses its normal debug signing setup.

## License

The combined Android build is licensed under GPL-3.0-or-later. See [`LICENSE`](LICENSE) and the component notices in [`android/NOTICE.md`](android/NOTICE.md). Individual third-party components retain their own licenses.
