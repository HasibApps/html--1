import sys, zipfile
z = zipfile.ZipFile(sys.argv[1])
n = z.namelist()
print("entries:", len(n))
print("dex:", [x for x in n if x.startswith("classes")])
print("font:", [x for x in n if "kalpurush" in x.lower()])
print("layout:", [x for x in n if x.startswith("res/layout")])
print("mipmaps:", [x for x in n if "ic_launcher" in x][:5])
