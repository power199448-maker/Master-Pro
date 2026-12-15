import json
from pathlib import Path
import struct
import tempfile
import unittest
from unittest.mock import patch
import os
import zipfile
import native_build439 as native

# Synthetic ELF fixtures: exercise validation logic, never substitute for actual Android libraries.
def fixture(abi, align=16384):
    cls, machine = native.ABIS[abi]
    data = bytearray(256)
    data[:6] = b'\x7fELF' + bytes([cls, 1])
    struct.pack_into('<HH', data, 16, 3, machine)
    if cls == 2:
        struct.pack_into('<Q', data, 32, 64)
        struct.pack_into('<HH', data, 54, 56, 1)
        struct.pack_into('<I', data, 64, 1)
        struct.pack_into('<Q', data, 112, align)
    data[144:144+len(native.JNI)] = native.JNI
    return bytes(data)

class NativeTests(unittest.TestCase):
    def make(self, root):
        for abi in native.ABIS:
            p = root / f'jniLibs/{abi}/libmpvoice.so'
            p.parent.mkdir(parents=True)
            p.write_bytes(fixture(abi))
        p = root / 'assets/licenses/whisper-cpp.txt'
        p.parent.mkdir(parents=True)
        p.write_text('fixture license')
        (root / 'manifest.json').write_text(json.dumps({'key': native.key(), 'files': native.inventory(root)}))

    def test_elf_abi(self):
        for abi in native.ABIS:
            native.verify_elf(fixture(abi), abi)
            for other in native.ABIS:
                if abi != other:
                    with self.assertRaises(ValueError): native.verify_elf(fixture(abi), other)

    def test_alignment(self):
        for abi in ['arm64-v8a', 'x86_64']:
            with self.assertRaises(ValueError): native.verify_elf(fixture(abi,4096), abi)

    def test_missing_jni(self):
        with self.assertRaises(ValueError): native.verify_elf(fixture('arm64-v8a').replace(native.JNI, b'X'*len(native.JNI)), 'arm64-v8a')

    def test_cache_integrity(self):
        with tempfile.TemporaryDirectory() as t:
            root=Path(t);self.make(root);self.assertTrue(native.valid(root))
            p=root/'jniLibs/arm64-v8a/libmpvoice.so'; original=p.read_bytes();p.write_bytes(original+b'change');self.assertFalse(native.valid(root));p.write_bytes(original);self.assertTrue(native.valid(root))
            (root/'unexpected').write_text('x');self.assertFalse(native.valid(root));(root/'unexpected').unlink();self.assertTrue(native.valid(root))
            p.unlink();self.assertFalse(native.valid(root))

    def test_cache_key_mismatch(self):
        with tempfile.TemporaryDirectory() as t:
            root=Path(t);self.make(root);p=root/'manifest.json';m=json.loads(p.read_text());m['key']='old';p.write_text(json.dumps(m));self.assertFalse(native.valid(root))

    def test_hit_skips_build(self):
        with tempfile.TemporaryDirectory() as t:
            root=Path(t);self.make(root)
            with patch.dict(os.environ, {}, clear=True), patch.object(native, 'build') as build:
                native.prepare(root);build.assert_not_called()

    def test_key_only_tracks_native_inputs(self):
        with tempfile.TemporaryDirectory() as t:
            root=Path(t);cpp=root/'cpp';cpp.mkdir();src=cpp/'voice.cpp';src.write_text('old')
            script=root/'native_build.py';script.write_text('script')
            with patch.object(native,'ROOT',root),patch.object(native,'CPP',cpp),patch.object(native,'__file__',str(script)):
                old=native.key();(root/'ui.java').write_text('change');self.assertEqual(old,native.key())
                src.write_text('new');self.assertNotEqual(old,native.key())
                changed=native.key();script.write_text('new script');self.assertNotEqual(changed,native.key())

    def test_apk_inventory(self):
        with tempfile.TemporaryDirectory() as t:
            p=Path(t)/'sample.apk'
            with zipfile.ZipFile(p,'w') as z:
                for abi in native.ABIS:z.writestr(f'lib/{abi}/libmpvoice.so',fixture(abi))
                z.writestr('assets/licenses/whisper-cpp.txt','fixture license')
            native.verify_apk(p)
            with zipfile.ZipFile(p,'w') as z:z.writestr('lib/arm64-v8a/libmpvoice.so',fixture('arm64-v8a'))
            with self.assertRaises(KeyError):native.verify_apk(p)

if __name__ == '__main__': unittest.main()
