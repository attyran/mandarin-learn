#!/usr/bin/env python3
"""
Generate placeholder mono 64kbps AAC (.m4a) audio clips for content/words.json.
Uses macOS `say` (Meijia zh_TW Taiwanese Mandarin voice) + `ffmpeg` when available,
falling back to a short synthesized sine-wave chime if `say` fails in headless/sandboxed environments.

When real WAV recordings from your wife are ready, convert them with:
  ffmpeg -i input.wav -c:a aac -b:a 64k -ac 1 content/audio/<id>.m4a
"""

import json
import pathlib
import subprocess
import tempfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
WORDS_JSON = ROOT / "content" / "words.json"
AUDIO_DIR = ROOT / "content" / "audio"


def generate_with_say(hanzi: str, out_m4a: pathlib.Path) -> bool:
    with tempfile.NamedTemporaryFile(suffix=".aiff", delete=False) as tmp:
        aiff_path = pathlib.Path(tmp.name)
    try:
        res = subprocess.run(
            ["say", "-v", "Meijia", "-o", str(aiff_path), hanzi],
            capture_output=True,
            text=True,
        )
        if res.returncode != 0 or not aiff_path.exists() or aiff_path.stat().st_size < 8192:
            return False
        ff = subprocess.run(
            [
                "ffmpeg",
                "-y",
                "-i",
                str(aiff_path),
                "-c:a",
                "aac",
                "-b:a",
                "64k",
                "-ac",
                "1",
                str(out_m4a),
            ],
            capture_output=True,
            text=True,
        )
        return ff.returncode == 0 and out_m4a.exists() and out_m4a.stat().st_size > 0
    finally:
        aiff_path.unlink(missing_ok=True)


def generate_fallback_tone(index: int, out_m4a: pathlib.Path) -> None:
    freq = 400 + (index * 20)
    subprocess.run(
        [
            "ffmpeg",
            "-y",
            "-f",
            "lavfi",
            "-i",
            f"sine=frequency={freq}:duration=0.6",
            "-af",
            "afade=t=in:st=0:d=0.05,afade=t=out:st=0.45:d=0.15",
            "-c:a",
            "aac",
            "-b:a",
            "64k",
            "-ac",
            "1",
            str(out_m4a),
        ],
        check=True,
        capture_output=True,
        text=True,
    )


def main() -> None:
    AUDIO_DIR.mkdir(parents=True, exist_ok=True)
    words = json.loads(WORDS_JSON.read_text(encoding="utf-8"))
    for idx, word in enumerate(words):
        out_path = AUDIO_DIR / word["audio"]
        used_tts = generate_with_say(word["hanzi"], out_path)
        if not used_tts:
            generate_fallback_tone(idx, out_path)
        mode = "TTS (Meijia zh_TW)" if used_tts else "Fallback tone"
        print(f"Generated {out_path.name} ({out_path.stat().st_size} bytes) [{mode}]")


if __name__ == "__main__":
    main()
