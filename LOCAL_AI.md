# Klick Local AI

Native Android on-device inference using Google's LiteRT-LM.

## Model catalogue
- Qwen2-0.5B-Instruct, LiteRT-LM artifact, about 647 MB, Apache-2.0.
- Qwen3-0.6B, LiteRT-LM artifact, about 614 MB, Apache-2.0.
Both can be selected and downloaded in the app after a size/storage confirmation. The user can also import another compatible .litertlm artifact.

## Runtime
- Prompts in this screen are processed on the phone and are not sent to the PROTOTIP Worker.
- The app checks for a visible OpenCL runtime before attempting the LiteRT-LM GPU backend; if it is absent, it selects CPU. If GPU initialization throws a normal exception, it falls back to CPU. A native driver crash can still terminate the process and cannot be caught by Kotlin.
- Android manifest declares the optional OpenCL and vndksupport libraries required by LiteRT-LM's GPU backend.
- NPU is not auto-selected: the diagnostics scan common vendor library names as hints only. Android NPU use still requires a supported device-specific backend and vendor configuration; finding a library does not prove that LiteRT-LM can use it.
- The screen records time-to-first-stream-fragment, total response time, approximate generated characters/second, available RAM after generation, and Android thermal status. These are lightweight diagnostics, not a standardized tokens/second benchmark.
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
