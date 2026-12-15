# Klick Local AI

Native Android on-device inference using Google's LiteRT-LM.

## Model catalogue
- Qwen2-0.5B-Instruct, LiteRT-LM artifact, about 647 MB, Apache-2.0.
- Qwen3-0.6B, LiteRT-LM artifact, about 614 MB, Apache-2.0.
Both can be selected and downloaded in the app after a size/storage confirmation. The user can also import another compatible .litertlm artifact.

## Runtime
- Prompts in this screen are processed on the phone and are not sent to the PROTOTIP Worker.
- The app tries LiteRT-LM GPU first and falls back to CPU if GPU initialization reports an exception.
- Android manifest declares the optional OpenCL and vndksupport libraries required by LiteRT-LM's GPU backend.
- NPU is not auto-selected: Android NPU use may require device-vendor libraries and a device-specific backend setup. A generic NPU fallback would be unsafe to claim.
- The screen records time-to-first-stream-fragment, total response time, and approximate generated characters/second. This is a lightweight on-device measurement, not a standardized tokens/second benchmark.
- User-facing progress stages are status indicators, not hidden model reasoning. Answers can be read aloud using Android TextToSpeech.

## Hardware
The app displays total RAM and free internal storage and gives conservative compatibility guidance. This is a heuristic, not a guarantee. Model loading and speed depend on Android version, available RAM, thermal state, device variant, and driver support. Qwen 0.5B/0.6B may still be slow or fail on some phones, including some Redmi 12 variants.

## References
- LiteRT-LM Kotlin API: https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md
- Qwen2-0.5B-Instruct: https://huggingface.co/litert-community/Qwen2-0.5B-Instruct
- Qwen3-0.6B: https://huggingface.co/litert-community/Qwen3-0.6B

## Not verified yet
- Successful runtime test on a physical Redmi 12.
- GPU acceleration on the user's exact device.
- NPU acceleration, which needs device-specific libraries and validation.
