# Klick Local AI

Native Android on-device inference using Google's LiteRT-LM.

## Included
- Downloads the public LiteRT-LM Qwen2-0.5B-Instruct artifact from Hugging Face after explicit user confirmation (about 647 MB).
- Shows total device RAM and free internal storage, with conservative compatibility advice.
- Checks for sufficient free storage before downloading.
- Downloads to a temporary file with a progress indicator; promotes the file to the active model only after transfer completes.
- Supports importing another compatible .litertlm model.
- Runs inference with the LiteRT-LM CPU backend on the same phone; prompts are not sent to the PROTOTIP Worker.
- Streams generated text, shows user-facing activity stages (not hidden chain-of-thought), and optionally reads the answer aloud using Android TextToSpeech.

## Model
Qwen2-0.5B-Instruct LiteRT-LM artifact:
https://huggingface.co/litert-community/Qwen2-0.5B-Instruct
Direct file:
https://huggingface.co/litert-community/Qwen2-0.5B-Instruct/resolve/main/Qwen2_0.5B_Instruct.litertlm
Published file size is about 647.4 MB and its model card lists Apache-2.0.

## Hardware and limitations
The app reports total RAM and free storage. Compatibility advice is heuristic, not a guarantee: model loading and speed depend on Android version, available memory, thermal state, and device variant. Qwen 0.5B may still be slow or fail on some phones, including some Redmi 12 variants.

The current implementation deliberately uses CPU as the dependable baseline. It does not claim GPU/NPU acceleration or automatically switch backends because that must be validated against the installed LiteRT-LM runtime and device drivers. Proprietary ChatGPT, Claude, and Gemini weights are not downloadable for local embedding; this app runs open-weight models converted for LiteRT-LM.

## Not yet verified
- A successful Android APK build and runtime test on a physical Redmi 12.
- GPU/NPU backend selection and performance benchmarking.
- Additional model catalogue entries, multilingual quality evaluation, and local web search/tools.
