#!/usr/bin/env python3
"""Exercise Hello World against the SDK without a device."""
import os
import shutil
import sys
from pathlib import Path
import subprocess
import tempfile

sys.path.insert(0, str(Path(__file__).resolve().parent))
from android_sdk import android_platform

root = Path(__file__).resolve().parents[1]
java_home = os.environ.get('JAVA_HOME')
def tool(name):
    return str(Path(java_home) / 'bin' / name) if java_home else name
# The SDK's overlay classes use Android views. The tests never draw one,
# so the platform's stub classes are enough to compile and load them.
sdk_root = Path(os.environ.get('ANDROID_HOME', os.environ.get('ANDROID_SDK_ROOT', str(Path.home() / 'android-sdk'))))
try:
    platform = str(android_platform(sdk_root))
except ValueError as error:
    raise SystemExit(str(error)) from error
sources = [*sorted((root / 'sdk/src').rglob('*.java')), *sorted((root / 'src').rglob('*.java')), *sorted((root / 'tests').rglob('*.java'))]
with tempfile.TemporaryDirectory(prefix='kiosk-plugin-test-') as directory:
    subprocess.run([tool('javac'), '--release', '8', '-cp', platform, '-d', directory, *map(str, sources)], check=True)
    for test in ['com.davidteles.ks.glassinfo.StripSizesTest', 'com.davidteles.ks.glassinfo.LangTest', 'com.davidteles.ks.glassinfo.AgendaTest']:
        subprocess.run([tool('java'), '-ea', '-cp', os.pathsep.join([directory, platform]), test], check=True)

# The night panel is a web page; its script runs in Node.js with a made-up browser.
if shutil.which('node'):
    subprocess.run(['node', '--test', str(root / 'tests/page/glass.test.js')], check=True)
elif os.environ.get('CI'):
    raise SystemExit('Node.js is missing: the night panel page was not tested')
else:
    print('Node.js not found: the night panel page was NOT tested')

subprocess.run([sys.executable, str(root / 'tools/test_android_sdk.py')], check=True)

subprocess.run([sys.executable, str(root / 'tools/test_plugin_manifest.py')], check=True)

# Kiosk Satellite refuses a plugin with more than 50 settings ("Too many settings"; a list counts as one).
import json
_count = len(json.loads((root / 'kiosk-satellite-plugin.json').read_text(encoding='utf-8'))['settings'])
assert _count <= 50, f'{_count} settings: Kiosk Satellite allows at most 50'
print(f'Settings: {_count} of 50')

subprocess.run([sys.executable, str(root / "tools/test_plugin_assets.py")], check=True)

