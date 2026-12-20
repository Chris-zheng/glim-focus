#!/usr/bin/env python3
"""Procedural studio-grade cozy soundscape & micro-SFX synthesizer for Glim Focus.

Generates 100% original, CC0 / zero-copyright-risk, seamless-loop M4A (AAC-LC)
audio tracks directly into shared/src/commonMain/composeResources/files/audio/:

  1. sfx_rain_window.m4a   (18s loop, Free)  - Muffled rain on wooden windowpane
  2. sfx_study_quiet.m4a   (18s loop, Free)  - Warm quiet study air & soft warmth
  3. sfx_fireplace.m4a     (18s loop, Glim+) - Warm hearth rumble & soft wood crackles
  4. sfx_snow_wind.m4a     (18s loop, Glim+) - Slow silky winter night breeze
  5. sfx_night_courtyard.m4a (18s loop, Glim+) - Summer night air, soft crickets & distant chime
  6. bgm_felt_piano.m4a    (32s loop, Glim+) - Slow ~60 BPM warm felt-piano ambient chords
  7. sfx_cat_purr.m4a      (1.4s one-shot, Free) - Authentic warm 26Hz feline purr
  8. sfx_settle_chime.m4a  (1.8s one-shot, Free) - Gentle pentatonic porcelain chime

Requires only numpy + ffmpeg (no external Python audio libs).
"""

import subprocess
import sys
import tempfile
import wave
from pathlib import Path

import numpy as np

ROOT = Path(__file__).resolve().parent.parent
OUT_DIR = ROOT / "shared/src/commonMain/composeResources/files/audio"
SR = 44100


def lowpass_1pole(x: np.ndarray, cutoff_hz: float) -> np.ndarray:
    """Fast FFT brick-wall-smooth gentle lowpass filter (zero-phase, super clean)."""
    n = len(x)
    freqs = np.fft.rfftfreq(n, d=1.0 / SR)
    # 2nd-order Butterworth-like smooth rolloff
    h = 1.0 / (1.0 + (freqs / max(1.0, cutoff_hz)) ** 2)
    return np.fft.irfft(np.fft.rfft(x) * h, n=n)


def bandpass(x: np.ndarray, low_hz: float, high_hz: float) -> np.ndarray:
    n = len(x)
    freqs = np.fft.rfftfreq(n, d=1.0 / SR)
    h_lp = 1.0 / (1.0 + (freqs / max(1.0, high_hz)) ** 2)
    h_hp = 1.0 / (1.0 + (max(1.0, low_hz) / np.maximum(freqs, 1e-6)) ** 2)
    return np.fft.irfft(np.fft.rfft(x) * h_lp * h_hp, n=n)


def pink_noise(n: int, rng: np.random.Generator) -> np.ndarray:
    white = rng.standard_normal(n)
    freqs = np.fft.rfftfreq(n, d=1.0 / SR)
    scale = 1.0 / np.maximum(freqs, 20.0) ** 0.55
    scale[0] = 0.0
    pink = np.fft.irfft(np.fft.rfft(white) * scale, n=n)
    return pink / (np.std(pink) + 1e-8)


def seamless_loop(stereo: np.ndarray, loop_sec: float, xfade_sec: float = 2.0) -> np.ndarray:
    """Overlap-add crossfade tail onto head with equal-power sin/cos law for click-free loops."""
    n_loop = int(round(loop_sec * SR))
    n_xf = int(round(xfade_sec * SR))
    assert stereo.shape[0] >= n_loop + n_xf
    head = stereo[:n_loop].copy()
    tail = stereo[n_loop : n_loop + n_xf]
    t = np.linspace(0.0, np.pi * 0.5, n_xf, dtype=np.float64)[:, None]
    head[:n_xf] = head[:n_xf] * np.sin(t) + tail * np.cos(t)
    return head


def add_stereo_reverb(stereo: np.ndarray, wet: float = 0.28) -> np.ndarray:
    """Simple lush multi-tap warm stereo reverb."""
    out = stereo.copy()
    delays_ms = [37, 67, 103, 149, 211, 283]
    gains = [0.36, 0.28, 0.22, 0.17, 0.12, 0.08]
    rev = np.zeros_like(stereo)
    for idx, (dms, g) in enumerate(zip(delays_ms, gains)):
        d = int(round(dms * SR / 1000.0))
        if d >= len(stereo):
            continue
        ch_l = stereo[:-d, idx % 2]
        ch_r = stereo[:-d, (idx + 1) % 2]
        rev[d:, 0] += ch_l * g
        rev[d:, 1] += ch_r * g
    rev[:, 0] = lowpass_1pole(rev[:, 0], 2400.0)
    rev[:, 1] = lowpass_1pole(rev[:, 1], 2400.0)
    return out * (1.0 - wet) + rev * wet


def normalize_stereo(stereo: np.ndarray, target_rms: float = 0.14, peak_limit: float = 0.82) -> np.ndarray:
    rms = np.sqrt(np.mean(stereo ** 2)) + 1e-8
    out = stereo * (target_rms / rms)
    peak = np.max(np.abs(out))
    if peak > peak_limit:
        out = out * (peak_limit / peak)
    return out


def write_m4a(stereo: np.ndarray, out_path: Path, bitrate: str = "80k") -> int:
    out_path.parent.mkdir(parents=True, exist_ok=True)
    pcm = np.clip(stereo * 32767.0, -32767.0, 32767.0).astype(np.int16)
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=True) as tmp:
        with wave.open(tmp.name, "wb") as wf:
            wf.setnchannels(2)
            wf.setsampwidth(2)
            wf.setframerate(SR)
            wf.writeframes(pcm.tobytes())
        subprocess.run(
            [
                "ffmpeg",
                "-y",
                "-loglevel",
                "error",
                "-i",
                tmp.name,
                "-c:a",
                "aac",
                "-b:a",
                bitrate,
                "-movflags",
                "+faststart",
                str(out_path),
            ],
            check=True,
        )
    return out_path.stat().st_size


# ----------------------------------------------------------------- Synthesizers

def gen_rain_window() -> np.ndarray:
    rng = np.random.default_rng(101)
    loop_sec, xf = 18.0, 2.5
    n = int(round((loop_sec + xf) * SR))
    t = np.arange(n) / SR

    # Warm muffled rain bed (windowpane acts as a gentle ~850Hz lowpass)
    bed_l = lowpass_1pole(pink_noise(n, rng), 920.0) * 0.55
    bed_r = lowpass_1pole(pink_noise(n, rng), 960.0) * 0.55
    # Gentle swell modulation so rain breathes organically
    swell = 0.88 + 0.12 * np.sin(2 * np.pi * t / 9.0)
    stereo = np.stack([bed_l * swell, bed_r * swell], axis=1)

    # Soft droplets tapping glass pane
    drop_count = 135
    for _ in range(drop_count):
        pos = int(rng.integers(0, n - int(0.15 * SR)))
        dlen = int(rng.uniform(0.03, 0.09) * SR)
        dt = np.arange(dlen) / SR
        f0 = rng.uniform(520.0, 1450.0)
        drop = np.sin(2 * np.pi * f0 * dt) * np.exp(-dt * rng.uniform(45.0, 95.0))
        amp = rng.uniform(0.03, 0.11)
        pan = rng.uniform(0.15, 0.85)
        stereo[pos : pos + dlen, 0] += drop * amp * (1.0 - pan)
        stereo[pos : pos + dlen, 1] += drop * amp * pan

    return normalize_stereo(seamless_loop(stereo, loop_sec, xf), target_rms=0.14)


def gen_study_quiet() -> np.ndarray:
    rng = np.random.default_rng(202)
    loop_sec, xf = 18.0, 2.5
    n = int(round((loop_sec + xf) * SR))
    t = np.arange(n) / SR

    # Ultra-warm cozy brown/pink sunlit room tone (lowpass 420Hz)
    air_l = lowpass_1pole(pink_noise(n, rng), 420.0)
    air_r = lowpass_1pole(pink_noise(n, rng), 440.0)
    # Slow warm breeze swell
    mod = 0.82 + 0.18 * np.sin(2 * np.pi * t / 6.0)
    stereo = np.stack([air_l * mod, air_r * mod], axis=1)

    # Extremely subtle distant wooden clock warmth (1 soft tick per second, muffled)
    for sec in range(int(loop_sec + xf)):
        pos = int(sec * SR)
        tlen = int(0.025 * SR)
        if pos + tlen < n:
            dt = np.arange(tlen) / SR
            freq = 680.0 if sec % 2 == 0 else 590.0
            tick = np.sin(2 * np.pi * freq * dt) * np.exp(-dt * 190.0) * 0.045
            stereo[pos : pos + tlen, 0] += tick * 0.45
            stereo[pos : pos + tlen, 1] += tick * 0.55

    return normalize_stereo(seamless_loop(stereo, loop_sec, xf), target_rms=0.09)


def gen_fireplace() -> np.ndarray:
    rng = np.random.default_rng(303)
    loop_sec, xf = 18.0, 2.5
    n = int(round((loop_sec + xf) * SR))
    t = np.arange(n) / SR

    # Deep warm hearth flame rumble
    rumble_l = lowpass_1pole(pink_noise(n, rng), 210.0)
    rumble_r = lowpass_1pole(pink_noise(n, rng), 220.0)
    flicker = 0.78 + 0.14 * np.sin(2 * np.pi * t / 1.7) + 0.08 * np.sin(2 * np.pi * t / 0.73)
    mid_l = bandpass(pink_noise(n, rng), 180.0, 620.0) * 0.35
    mid_r = bandpass(pink_noise(n, rng), 180.0, 620.0) * 0.35
    stereo = np.stack([(rumble_l + mid_l) * flicker, (rumble_r + mid_r) * flicker], axis=1)

    # Organic soft woodfire crackles & ember pops
    for _ in range(95):
        pos = int(rng.integers(0, n - int(0.08 * SR)))
        clen = int(rng.uniform(0.006, 0.028) * SR)
        dt = np.arange(clen) / SR
        burst = rng.standard_normal(clen) * np.exp(-dt * rng.uniform(160.0, 420.0))
        burst = bandpass(burst, 900.0, 4600.0)
        amp = rng.uniform(0.06, 0.26)
        pan = rng.uniform(0.25, 0.75)
        stereo[pos : pos + clen, 0] += burst * amp * (1.0 - pan)
        stereo[pos : pos + clen, 1] += burst * amp * pan

    return normalize_stereo(seamless_loop(stereo, loop_sec, xf), target_rms=0.14)


def gen_snow_wind() -> np.ndarray:
    rng = np.random.default_rng(404)
    loop_sec, xf = 18.0, 2.5
    n = int(round((loop_sec + xf) * SR))
    t = np.arange(n) / SR

    # Layered soft winter breeze with slow breathing harmonic waves
    low_l = lowpass_1pole(pink_noise(n, rng), 380.0)
    low_r = lowpass_1pole(pink_noise(n, rng), 400.0)
    whistle_l = bandpass(pink_noise(n, rng), 340.0, 720.0) * (0.35 + 0.25 * np.sin(2 * np.pi * t / 9.0))
    whistle_r = bandpass(pink_noise(n, rng), 360.0, 760.0) * (0.35 + 0.25 * np.sin(2 * np.pi * t / 9.0 + 0.9))
    stereo = np.stack([low_l * 0.75 + whistle_l * 0.45, low_r * 0.75 + whistle_r * 0.45], axis=1)
    return normalize_stereo(seamless_loop(stereo, loop_sec, xf), target_rms=0.12)


def gen_night_courtyard() -> np.ndarray:
    rng = np.random.default_rng(505)
    loop_sec, xf = 18.0, 2.5
    n = int(round((loop_sec + xf) * SR))
    t = np.arange(n) / SR

    # Soft summer night air bed
    air_l = lowpass_1pole(pink_noise(n, rng), 520.0) * 0.45
    air_r = lowpass_1pole(pink_noise(n, rng), 540.0) * 0.45
    stereo = np.stack([air_l, air_r], axis=1)

    # Gentle distant rhythmic cricket pulses (very soft, musical)
    for cricket_f, rate_hz, pan, phase in [(3850.0, 1.4, 0.22, 0.0), (4120.0, 1.15, 0.78, 1.3)]:
        pulse_env = np.maximum(0.0, np.sin(2 * np.pi * rate_hz * t + phase)) ** 6
        trill = 0.5 + 0.5 * np.sin(2 * np.pi * 24.0 * t)
        sig = np.sin(2 * np.pi * cricket_f * t) * pulse_env * trill * 0.032
        stereo[:, 0] += sig * (1.0 - pan)
        stereo[:, 1] += sig * pan

    # 4 sparse delicate distant glass wind chimes (pentatonic)
    chime_notes = [1046.5, 1174.66, 1318.5, 1567.98]
    for idx, start_s in enumerate([2.5, 7.2, 12.1, 15.8]):
        pos = int(start_s * SR)
        clen = int(1.6 * SR)
        if pos + clen < n:
            dt = np.arange(clen) / SR
            f = chime_notes[idx % len(chime_notes)]
            note = (np.sin(2 * np.pi * f * dt) + 0.25 * np.sin(2 * np.pi * f * 2.01 * dt)) * np.exp(-dt * 2.6)
            attack = np.minimum(1.0, dt / 0.015)
            sig = note * attack * 0.055
            pan = 0.35 if idx % 2 == 0 else 0.65
            stereo[pos : pos + clen, 0] += sig * (1.0 - pan)
            stereo[pos : pos + clen, 1] += sig * pan

    stereo = add_stereo_reverb(stereo, wet=0.25)
    return normalize_stereo(seamless_loop(stereo, loop_sec, xf), target_rms=0.11)


def felt_piano_note(freq: float, dur_sec: float, amp: float = 0.25) -> np.ndarray:
    """Warm muffled felt-piano tone: soft attack, rich low harmonics, gentle felt damping."""
    n = int(round(dur_sec * SR))
    t = np.arange(n) / SR
    # Soft felt hammer attack (~22ms)
    attack = 1.0 - np.exp(-t / 0.018)
    # Fundamental + soft 2nd & 3rd harmonics (upper harmonics decay faster like wool felt)
    tone = (
        1.00 * np.sin(2 * np.pi * freq * t) * np.exp(-t * 0.72)
        + 0.36 * np.sin(2 * np.pi * freq * 2.001 * t) * np.exp(-t * 1.45)
        + 0.11 * np.sin(2 * np.pi * freq * 3.002 * t) * np.exp(-t * 2.60)
        + 0.03 * np.sin(2 * np.pi * freq * 4.004 * t) * np.exp(-t * 4.20)
    )
    # Smooth release fade-out on final 120ms
    rel = np.ones(n)
    rlen = min(n, int(0.12 * SR))
    rel[-rlen:] = np.linspace(1.0, 0.0, rlen)
    return tone * attack * rel * amp


def gen_felt_piano_bgm() -> np.ndarray:
    """32-second seamless ~60 BPM warm felt-piano ambient focus loop (Cmaj9 -> Am9 -> Fmaj7 -> G6/9)."""
    loop_sec, xf = 32.0, 3.0
    n = int(round((loop_sec + xf) * SR))
    stereo = np.zeros((n, 2), dtype=np.float64)

    # Musical chord voicings in Hz (low bass + warm mid-range felt chords + sparse tender melody)
    # 4 bars × 8 seconds = 32 seconds (exact loop!)
    events = [
        # Bar 1 (0–8s): Cmaj9
        (0.0, 130.81, 6.5, 0.26, 0.44),   # C3
        (0.25, 196.00, 6.0, 0.20, 0.48),  # G3
        (0.60, 246.94, 5.5, 0.18, 0.54),  # B3
        (1.10, 293.66, 5.0, 0.16, 0.58),  # D4
        (2.80, 329.63, 4.5, 0.15, 0.62),  # E4
        (5.20, 293.66, 3.8, 0.13, 0.55),  # D4
        # Bar 2 (8–16s): Am9
        (8.0, 110.00, 6.5, 0.26, 0.44),   # A2
        (8.30, 164.81, 6.0, 0.20, 0.48),  # E3
        (8.65, 246.94, 5.5, 0.18, 0.54),  # B3
        (9.20, 261.63, 5.0, 0.17, 0.58),  # C4
        (11.4, 329.63, 4.5, 0.15, 0.62),  # E4
        (13.6, 392.00, 3.8, 0.13, 0.64),  # G4
        # Bar 3 (16–24s): Fmaj7
        (16.0, 87.31, 6.5, 0.24, 0.42),   # F2
        (16.25, 174.61, 6.0, 0.21, 0.48), # F3
        (16.60, 220.00, 5.5, 0.18, 0.54), # A3
        (17.15, 261.63, 5.0, 0.16, 0.58), # C4
        (19.20, 329.63, 4.5, 0.15, 0.60), # E4
        (21.80, 293.66, 3.8, 0.13, 0.56), # D4
        # Bar 4 (24–32s): G6/9 resolving gently back to Cmaj9
        (24.0, 98.00, 6.5, 0.25, 0.44),   # G2
        (24.30, 196.00, 6.0, 0.20, 0.48), # G3
        (24.65, 220.00, 5.5, 0.17, 0.54), # A3
        (25.20, 246.94, 5.0, 0.17, 0.58), # B3
        (27.40, 293.66, 4.5, 0.15, 0.60), # D4
        (29.80, 329.63, 4.0, 0.12, 0.56), # E4
        # Tail chord into crossfade for seamless loop wrap
        (32.0, 130.81, 3.0, 0.26, 0.44),
        (32.25, 196.00, 2.7, 0.20, 0.48),
    ]

    for start_s, freq, dur, amp, pan in events:
        pos = int(round(start_s * SR))
        note = felt_piano_note(freq, dur, amp)
        end = min(n, pos + len(note))
        seg = note[: end - pos]
        stereo[pos:end, 0] += seg * (1.0 - pan)
        stereo[pos:end, 1] += seg * pan

    # Gentle felt warmth lowpass + lush stereo room reverb
    stereo[:, 0] = lowpass_1pole(stereo[:, 0], 1800.0)
    stereo[:, 1] = lowpass_1pole(stereo[:, 1], 1800.0)
    stereo = add_stereo_reverb(stereo, wet=0.36)
    return normalize_stereo(seamless_loop(stereo, loop_sec, xf), target_rms=0.13)


def gen_cat_purr() -> np.ndarray:
    """1.4s authentic warm feline purr micro-SFX (26Hz resonant motor + breath envelope)."""
    rng = np.random.default_rng(707)
    dur = 1.4
    n = int(round(dur * SR))
    t = np.arange(n) / SR

    # 26Hz soft feline purr pulse train with subtle organic pitch drift
    f_purr = 25.5 + 1.2 * np.sin(2 * np.pi * t / 1.4)
    phase = np.cumsum(2 * np.pi * f_purr / SR)
    pulse = np.maximum(0.0, np.sin(phase)) ** 2.2
    # Warm chest resonance (78Hz + 156Hz + soft filtered breath noise)
    chest = (
        0.70 * np.sin(phase * 3.0)
        + 0.35 * np.sin(phase * 6.0)
        + 0.22 * bandpass(pink_noise(n, rng), 70.0, 320.0)
    )
    purr = pulse * (0.45 + 0.55 * chest)
    purr = lowpass_1pole(purr, 380.0)
    # Smooth breath swell (fade in 250ms, gentle peak, fade out 350ms)
    env = np.sin(np.pi * t / dur) ** 1.4
    mono = purr * env
    stereo = np.stack([mono, mono], axis=1)
    return normalize_stereo(stereo, target_rms=0.16)


def gen_settle_chime() -> np.ndarray:
    """1.8s gentle warm porcelain/wood pentatonic chime when focus concludes."""
    dur = 1.8
    n = int(round(dur * SR))
    stereo = np.zeros((n, 2), dtype=np.float64)
    # Tender staggered C5 -> G5 -> D6 chime
    for start_s, freq, amp, pan in [
        (0.00, 523.25, 0.30, 0.42),
        (0.14, 783.99, 0.24, 0.58),
        (0.28, 1174.66, 0.16, 0.50),
    ]:
        pos = int(round(start_s * SR))
        rem = n - pos
        t = np.arange(rem) / SR
        attack = 1.0 - np.exp(-t / 0.010)
        sig = (
            np.sin(2 * np.pi * freq * t) * np.exp(-t * 2.4)
            + 0.22 * np.sin(2 * np.pi * freq * 2.0 * t) * np.exp(-t * 4.5)
        ) * attack * amp
        stereo[pos:, 0] += sig * (1.0 - pan)
        stereo[pos:, 1] += sig * pan
    stereo = add_stereo_reverb(stereo, wet=0.34)
    # Clean zero tail
    fade = np.linspace(1.0, 0.0, int(0.15 * SR))[:, None]
    stereo[-len(fade) :] *= fade
    return normalize_stereo(stereo, target_rms=0.14)


def main() -> int:
    jobs = [
        ("sfx_rain_window.m4a", gen_rain_window, "80k"),
        ("sfx_study_quiet.m4a", gen_study_quiet, "64k"),
        ("sfx_fireplace.m4a", gen_fireplace, "80k"),
        ("sfx_snow_wind.m4a", gen_snow_wind, "64k"),
        ("sfx_night_courtyard.m4a", gen_night_courtyard, "80k"),
        ("bgm_felt_piano.m4a", gen_felt_piano_bgm, "96k"),
        ("sfx_cat_purr.m4a", gen_cat_purr, "64k"),
        ("sfx_settle_chime.m4a", gen_settle_chime, "80k"),
    ]
    total = 0
    for fname, fn, br in jobs:
        audio = fn()
        size = write_m4a(audio, OUT_DIR / fname, bitrate=br)
        total += size
        print(f"✓ {fname:26s} {len(audio)/SR:5.1f}s  {size//1024:4d} KB")
    print(f"Total audio bundle: {total / 1024:.0f} KB ({total / 1048576:.2f} MB)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
