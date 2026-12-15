#!/usr/bin/env python3
"""Exact-input native engine cache. No application data, signing material or Gradle outputs."""
import argparse
import hashlib
import json
import os
import platform
from pathlib import Path
import shutil
import struct
import subprocess
import tempfile
import time
import zipfile

ROOT = Path(__file__).resolve().parents[1]
CPP = ROOT / 'app/src/main/cpp'
NDK = '27.2.12479018'
CMAKE = '3.22.1'
WHISPER = 'a8d002cfd879315632a579e73f0148d06959de36'
ABIS = {'arm64-v8a': (2, 183), 'x86_64': (2, 62), 'armeabi-v7a': (1, 40), 'x86': (1, 3)}
MIN_SDK = 26
JNI = b'Java_com_masterpro_app_MagicVoiceText491_nativeDecode'

def sha(data):
    return hashlib.sha256(data).hexdigest()

def key():
    h = hashlib.sha256()
    for p in [Path(__file__).resolve(), *sorted(x for x in CPP.rglob('*') if x.is_file())]:
        h.update(str(p.relative_to(ROOT)).encode() + b'\0' + p.read_bytes() + b'\0')
    h.update(json.dumps([platform.system(), platform.machine(), NDK, CMAKE, WHISPER, MIN_SDK, ABIS], sort_keys=True).encode())
    return h.hexdigest()

def verify_elf(data, abi):
    elfclass, machine = ABIS[abi]
    if len(data) < 64 or data[:6] != b'\x7fELF' + bytes([elfclass, 1]):
        raise ValueError(f'{abi}: invalid ELF class or byte order')
    typ, mach = struct.unpack_from('<HH', data, 16)
    if typ != 3 or mach != machine or JNI not in data:
        raise ValueError(f'{abi}: incorrect shared object or missing JNI entry')
    if elfclass == 2:
        offset = struct.unpack_from('<Q', data, 32)[0]
        size, count = struct.unpack_from('<HH', data, 54)
        if size < 56 or not count or offset + size * count > len(data):
            raise ValueError(f'{abi}: invalid program headers')
        loads = 0
        for n in range(count):
            i = offset + n * size
            if struct.unpack_from('<I', data, i)[0] == 1:
                loads += 1
                align = struct.unpack_from('<Q', data, i + 48)[0]
                if align < 16384:
                    raise ValueError(f'{abi}: missing 16 KiB ELF alignment')
        if not loads:
            raise ValueError(f'{abi}: no loadable segments')

def inventory(path):
    required = {f'jniLibs/{abi}/libmpvoice.so' for abi in ABIS}
    required.add('assets/licenses/whisper-cpp.txt')
    allowed = required | {'assets/licenses/ggml.txt'}
    entries = list(path.rglob('*'))
    if any(p.is_symlink() for p in entries):
        raise ValueError('Unexpected symbolic link in cache')
    files = {p.relative_to(path).as_posix(): p for p in entries if p.is_file() and p != path / 'manifest.json'}
    if not required <= files.keys() or not files.keys() <= allowed:
        raise ValueError('Unexpected or missing native cache files')
    for abi in ABIS:
        verify_elf(files[f'jniLibs/{abi}/libmpvoice.so'].read_bytes(), abi)
    for rel, p in files.items():
        if rel.startswith('assets/') and not p.stat().st_size:
            raise ValueError('Empty license')
    return {rel: sha(p.read_bytes()) for rel, p in sorted(files.items())}

def valid(path):
    try:
        manifest = json.loads((path / 'manifest.json').read_text())
        return manifest == {'key': key(), 'files': inventory(path)}
    except (OSError, ValueError, KeyError, struct.error):
        return False

def run(*args):
    subprocess.run([str(x) for x in args], check=True)

def build(path):
    sdk = Path(os.environ['ANDROID_HOME'])
    cmake = sdk / 'cmake' / CMAKE / 'bin/cmake'
    ninja = cmake.parent / 'ninja'
    ndk = sdk / 'ndk' / NDK
    toolchain = ndk / 'build/cmake/android.toolchain.cmake'
    if not (cmake.is_file() and ninja.is_file() and toolchain.is_file()):
        run('sdkmanager', f'ndk;{NDK}', f'cmake;{CMAKE}')
    workers = max(1, min(4, len(os.sched_getaffinity(0)) if hasattr(os, 'sched_getaffinity') else os.cpu_count() or 2))
    # Separate build tree and final cache: never cache native object files or .git.
    path.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix='mp-native-build-', dir=path.parent) as tmp:
        tmp = Path(tmp)
        source, stage = tmp / 'whisper', tmp / 'stage'
        run('git', 'init', '-q', source)
        run('git', '-C', source, 'remote', 'add', 'origin', 'https://github.com/ggml-org/whisper.cpp.git')
        run('git', '-C', source, 'fetch', '--depth=1', 'origin', WHISPER)
        run('git', '-C', source, 'checkout', '--detach', 'FETCH_HEAD')
        actual = subprocess.check_output(['git', '-C', str(source), 'rev-parse', 'HEAD'], text=True).strip()
        if actual != WHISPER:
            raise RuntimeError('Whisper revision mismatch')
        licenses = stage / 'assets/licenses'
        licenses.mkdir(parents=True)
        shutil.copy2(source / 'LICENSE', licenses / 'whisper-cpp.txt')
        if (source / 'ggml/LICENSE').is_file():
            shutil.copy2(source / 'ggml/LICENSE', licenses / 'ggml.txt')
        for abi in ABIS:
            started = time.monotonic()
            binary = tmp / f'build-{abi}'
            dest = stage / 'jniLibs' / abi
            dest.mkdir(parents=True)
            run(cmake, '-S', CPP, '-B', binary, '-G', 'Ninja',
                f'-DCMAKE_MAKE_PROGRAM={ninja}', f'-DCMAKE_TOOLCHAIN_FILE={toolchain}',
                f'-DANDROID_ABI={abi}', f'-DANDROID_PLATFORM=android-{MIN_SDK}',
                '-DANDROID_STL=c++_static', '-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON',
                '-DCMAKE_BUILD_TYPE=Release', f'-DFETCHCONTENT_SOURCE_DIR_WHISPER_SRC={source}')
            run(cmake, '--build', binary, '--target', 'mpvoice', '--parallel', str(workers))
            lib = binary / 'libmpvoice.so'
            verify_elf(lib.read_bytes(), abi)
            # JNI shared library is self-contained (no bundled C++ shared runtime).
            readelf = ndk / 'toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-readelf'
            dynamic = subprocess.check_output([str(readelf), '-d', str(lib)], text=True)
            import re
            needed = set(re.findall(r'\(NEEDED\).*?\[(.*?)\]', dynamic))
            if not needed <= {'libc.so', 'libm.so', 'libdl.so', 'liblog.so', 'libandroid.so'}:
                raise RuntimeError(f'Unexpected shared dependency for {abi}: {needed}')
            # Strip only debug symbols; retain JNI export and unwind information.
            strip = readelf.with_name('llvm-strip')
            run(strip, '--strip-debug', '-o', dest / lib.name, lib)
            print(f'{abi}: {time.monotonic()-started:.1f}s', flush=True)
        (stage / 'manifest.json').write_text(json.dumps({'key': key(), 'files': inventory(stage)}, indent=2))
        if path.exists():
            shutil.rmtree(path)
        shutil.move(stage, path)
    if not valid(path):
        raise RuntimeError('Generated native cache did not validate')

def prepare(path):
    started = time.monotonic()
    hit = valid(path)
    if not hit:
        build(path)
    result = f'Whisper native cache: {"HIT — reused .so" if hit else "MISS — rebuilt .so"}; {time.monotonic()-started:.1f}s'
    print(result, flush=True)
    if os.environ.get('GITHUB_STEP_SUMMARY'):
        with open(os.environ['GITHUB_STEP_SUMMARY'], 'a') as f:
            f.write(f'\n- {result}\n')
    if os.environ.get('GITHUB_ENV'):
        with open(os.environ['GITHUB_ENV'], 'a') as f:
            f.write(f'MP_NATIVE_DIR={path.resolve()}\n')

def verify_apk(path):
    with zipfile.ZipFile(path) as z:
        for abi in ABIS:
            verify_elf(z.read(f'lib/{abi}/libmpvoice.so'), abi)
        assert z.read('assets/licenses/whisper-cpp.txt')
    print(f'APK native engine verified: {path.name} ({len(ABIS)} ABIs)')

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('mode', choices=['key', 'prepare', 'verify-apk'])
    parser.add_argument('path', type=Path, nargs='?')
    args = parser.parse_args()
    if args.mode == 'key': print(key())
    elif args.mode == 'prepare': prepare(args.path.resolve())
    else: verify_apk(args.path)

if __name__ == '__main__':
    main()
