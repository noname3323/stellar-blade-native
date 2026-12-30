# Native runtime source

The native source baseline is the public FoxStream repository pinned in the `runtime` submodule at commit `d7b098f95bf9db3d65cbf80344049c58eea051c4`:

<https://github.com/tuandoan2812/foxstream/tree/d7b098f95bf9db3d65cbf80344049c58eea051c4>

The ARM64 libraries in `jni/arm64-v8a/` were copied byte-for-byte from the Stellar RE test APK. The source workspace contains local edits to the native files listed in `overlay/`; those complete file copies are preserved here. To reconstruct that source tree, check out the pinned `runtime` submodule, then copy each file under `overlay/` into `runtime/` at the same relative path.

This records the source baseline and local overlay without claiming that this repository has rebuilt or byte-compared every native library from that source. The existing `.so` files remain included for the APK build. No game shader library is part of this source overlay.
