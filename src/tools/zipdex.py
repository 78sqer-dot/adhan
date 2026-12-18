import zipfile, sys, os
out = sys.argv[1] if len(sys.argv) > 1 else '/workspace/build'
z = zipfile.ZipFile(os.path.join(out, 'base.apk'), 'a', zipfile.ZIP_DEFLATED)
z.write(os.path.join(out, 'dex', 'classes.dex'), 'classes.dex')
z.close()
