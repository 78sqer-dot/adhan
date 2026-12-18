import zipfile, sys, os
out = sys.argv[1] if len(sys.argv) > 1 else '/workspace/build'
d = zipfile.ZipFile(os.path.join(out, 'base.apk')).read('classes.dex')
need = ['حان وقت صلاة', 'الأذان', 'ذكر الساعة', 'الإمساك', 'الإفطار', 'إشعار الصلاة']
missing = [s for s in need if s.encode('utf-8') not in d]
if missing:
    sys.exit('ARABIC MANGLED IN DEX: ' + repr(missing))
print('arabic strings OK')
