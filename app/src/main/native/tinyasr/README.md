# TinyASR Android bridge

`upstream/` contains the Rust library and C header from
[dkaraush/tinyasr](https://github.com/dkaraush/tinyasr/tree/e4faba513ab85def7327b09df39feb0edb06e3d6),
licensed under GPL-3.0-or-later. The dependency-free Cargo lockfile was generated
from the pinned manifest. Model weights are downloaded separately by Outspoke.

Install stable Rust and run `rustup target add aarch64-linux-android`. Install
Android NDK `29.0.14206865` from SDK Manager. The Gradle app build invokes Cargo
offline and links the static Rust library into the ARM64 JNI shared library.
The bridge uses Outspoke's minimum Android API level, 30.
