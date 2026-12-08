"""Adds app/assets/** to an APK with forward-slash paths (aapt2 on Windows writes backslashes).
Media and fonts are STORED (uncompressed) so AssetManager.openFd() works. Usage: add_assets.py <apk> <assets dir>"""
import os, sys, zipfile
apk, root = sys.argv[1], sys.argv[2]
STORE = {'.ogg', '.mp4', '.jpg', '.png', '.ttf', '.otf'}
with zipfile.ZipFile(apk, 'a') as z:
    have = set(z.namelist())
    for d, _, files in os.walk(root):
        for f in sorted(files):
            full = os.path.join(d, f)
            name = 'assets/' + os.path.relpath(full, root).replace(os.sep, '/')
            if name in have: continue
            ext = os.path.splitext(f)[1].lower()
            z.write(full, name, zipfile.ZIP_STORED if ext in STORE else zipfile.ZIP_DEFLATED)
print('assets added')
