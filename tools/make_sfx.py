"""Synthesises the launcher's UI sounds (same recipes as the mockup) into WAV files.
usage: python make_sfx.py <out_dir>"""
import sys, os, wave
import numpy as np

SR = 44100
out = sys.argv[1]
os.makedirs(out, exist_ok=True)


def t_(d):
    return np.arange(int(SR * d)) / SR


def place(buf, x, at):
    i = int(at * SR)
    end = min(len(buf), i + len(x))
    buf[i:end] += x[: end - i]


def mt(m):
    return 440.0 * 2 ** ((m - 69) / 12)


def blip(m, d, fm=1.5, vol=0.12):
    tt = t_(d + 0.05)
    f = mt(m)
    modenv = fm * np.exp(-tt / 0.008)
    x = np.sin(2 * np.pi * f * tt + modenv * np.sin(2 * np.pi * 2 * f * tt))
    return x * vol * np.exp(-tt / (d / 4))


def tone(f0, d, vol, f1=None, k=0.25):
    tt = t_(d + 0.05)
    if f1 is None:
        ph = 2 * np.pi * f0 * tt
    else:
        f = f1 + (f0 - f1) * np.exp(-tt / (k / 3))
        ph = 2 * np.pi * np.cumsum(f) / SR
    return np.sin(ph) * vol * np.exp(-tt / (d / 4))


def hiss(d, vol, center):
    n = int(SR * d)
    x = np.random.default_rng(7).standard_normal(n)
    spec = np.fft.rfft(x)
    fr = np.fft.rfftfreq(n, 1 / SR)
    spec *= np.exp(-0.5 * ((fr - center) / (center * 0.6)) ** 2)
    x = np.fft.irfft(spec, n)
    x /= np.max(np.abs(x)) + 1e-9
    tt = t_(d)
    env = (1 - np.exp(-tt / 0.02)) * np.exp(-tt / (d / 3))
    return x * env * vol


def write(name, buf):
    buf = buf / max(1.0, np.max(np.abs(buf)) / 0.9)
    pcm = (buf * 32767).astype(np.int16)
    with wave.open(os.path.join(out, name + '.wav'), 'wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes(pcm.tobytes())


b = np.zeros(int(SR * 0.2)); place(b, blip(81, 0.09, 1.2, 0.25), 0); write('move', b)

b = np.zeros(int(SR * 1.1))
place(b, tone(137, 0.3, 0.6, f1=42), 0)
for f, a in [(1210, .5), (2717, .3), (4430, .18)]:
    place(b, tone(f, 0.25, 0.09 * a), 0)
place(b, blip(98, 0.12, 1.5, 0.15), 0.06); place(b, blip(93, 0.14, 1.5, 0.15), 0.12)
for i, m in enumerate([86, 93, 100]):
    place(b, tone(mt(m), 0.7, 0.08), 0.2 + i * 0.04)
write('lock', b)

b = np.zeros(int(SR * 1.0))
place(b, hiss(0.35, 0.09, 2600), 0)
for i, m in enumerate([86, 93, 100]):
    place(b, tone(mt(m), 0.8, 0.09), 0.05 + i * 0.07)
write('notice', b)

b = np.zeros(int(SR * 1.0))
place(b, hiss(0.45, 0.12, 3200), 0)
place(b, blip(74, 0.2, 2, 0.22), 0.02); place(b, blip(70, 0.3, 2, 0.22), 0.22); place(b, blip(74, 0.2, 2, 0.18), 0.55)
place(b, tone(90, 0.35, 0.45, f1=40), 0)
write('warn', b)

b = np.zeros(int(SR * 1.6))
place(b, tone(91, 1.3, 0.5, f1=36, k=1.2), 0)
place(b, hiss(1.0, 0.08, 6000), 0)
for i, m in enumerate([62, 69, 74, 81]):
    place(b, blip(m + 12, 0.18, 1.5, 0.14), 0.5 + i * 0.12)
write('boot', b)
print('ok')
