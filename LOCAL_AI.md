# PROTOTIP Local

Native Android on-device inference module using Google's LiteRT-LM.

- Imports a user-selected `.litertlm` model into app-private storage.
- Runs the model with the LiteRT-LM CPU backend on the same phone.
- Streams generated text into a native chat screen.
- Optionally reads the completed answer aloud with Android TextToSpeech.
- This screen does not send prompts to the PROTOTIP Worker.

The model is not bundled into the APK because local language models are hundreds of megabytes or larger. Import a compatible LiteRT-LM model file. Google's documented Gemma 3 1B IT model page is:
https://huggingface.co/litert-community/Gemma3-1B-IT

Model support and speed depend on the exact model build and phone hardware. Redmi 12 is an entry-level target; choose a small quantized model and expect slower generation than cloud models.

Not implemented yet: automatic model catalogue/downloads, device benchmarking and recommendations, GPU/NPU auto-selection, local tools/web search, and animated step-by-step explanation mode. Those need separate implementation and real-device testing.
