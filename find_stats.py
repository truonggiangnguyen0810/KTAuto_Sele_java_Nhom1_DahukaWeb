import re

with open('evidence/html-reports/TestReport_20260502_233335.html', 'r', encoding='latin-1') as f:
    c = f.read()

# Tim tat ca cho co so 103 va 21 gan nhau
print("=== Finding '103' occurrences ===")
pos = 0
count = 0
while count < 10:
    idx = c.find('103', pos)
    if idx == -1: break
    print(f"  idx={idx}: {repr(c[max(0,idx-40):idx+40])}")
    pos = idx + 1
    count += 1

print("\n=== statusGroup block ===")
sg_idx = c.find('statusGroup')
if sg_idx != -1:
    print(repr(c[sg_idx:sg_idx+300]))

print("\n=== Finding 'passParent' ===")
pp_idx = c.find('passParent')
if pp_idx != -1:
    print(repr(c[pp_idx:pp_idx+100]))

# Tim tat ca bien JS co so pass/fail
print("\n=== All JS pass/fail numbers ===")
for m in re.finditer(r'(pass\w*|fail\w*):\s*(\d+)', c[:5000]):
    print(f"  {m.group(0)}")
