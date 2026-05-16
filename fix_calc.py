with open("app/src/main/java/com/example/tool/tools/calculator/CalculatorActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

import re

# Fix 1: illegal escape in split
content = content.replace(
    'currentInput.split("[+\\-*/^(]")',
    'currentInput.split("[+\\\\-*/^(]")'
)

# Fix 2: Complex number result string
content = re.sub(
    r'String result="a\+bi = "\+a\+\(b>=0\?"\+":""\)\+b\+"i\n\|z\| = "\+formatResult\(mod\)\+"\narg\(z\) = "\+formatResult\(isDegree\?Math\.toDegrees\(arg\):arg\)\+\(isDegree\?" deg":" rad"\);',
    'String result = "a+bi = " + a + (b>=0?"+":"") + b + "i" + "\\n|z| = " + formatResult(mod) + "\\narg(z) = " + formatResult(isDegree?Math.toDegrees(arg):arg) + (isDegree?" deg":" rad");',
    content, flags=re.DOTALL
)

# Fix 3: Integral msg
content = re.sub(
    r'String msg="Integral of "\+expr\.getText\(\)\+"\nfrom "\+a\+" to "\+b\+"\n= "\+formatResult\(result\);',
    'String msg = "Integral of " + expr.getText() + "\\nfrom " + a + " to " + b + "\\n= " + formatResult(result);',
    content
)

# Fix 4: Derivative msg
content = re.sub(
    r'String msg="d/dx \["\+expr\.getText\(\)\+"\] at x="\+x\+"\n= "\+formatResult\(result\);',
    'String msg = "d/dx [" + expr.getText() + "] at x=" + x + "\\n= " + formatResult(result);',
    content
)

# Fix 5: Quadratic msg
content = re.sub(
    r'if\(disc<0\) msg="No real solutions\nDiscriminant = "\+formatResult\(disc\);',
    'if(disc<0) msg="No real solutions\\nDiscriminant = "+formatResult(disc);',
    content
)
content = re.sub(
    r'else msg="x1 = "\+formatResult\(\(-bv\+Math\.sqrt\(disc\)\)/\(2\*av\)\)\+"\nx2 = "\+formatResult\(\(-bv-Math\.sqrt\(disc\)\)/\(2\*av\)\);',
    'else msg="x1 = "+formatResult((-bv+Math.sqrt(disc))/(2*av))+"\\nx2 = "+formatResult((-bv-Math.sqrt(disc))/(2*av));',
    content
)

# Fix 6: Statistics msg
content = re.sub(
    r'String msg="n = "\+data\.length\+"\nSum = "\+formatResult\(sum\)\+"\nMean = "\+formatResult\(mean\)\+"\nVariance = "\+formatResult\(variance\)\+"\nStd Dev = "\+formatResult\(sd\)\+"\nMin = "\+formatResult\(min\)\+"\nMax = "\+formatResult\(max\)\+"\nRange = "\+formatResult\(max-min\);',
    'String msg = "n = "+data.length+"\\nSum = "+formatResult(sum)+"\\nMean = "+formatResult(mean)+"\\nVariance = "+formatResult(variance)+"\\nStd Dev = "+formatResult(sd)+"\\nMin = "+formatResult(min)+"\\nMax = "+formatResult(max)+"\\nRange = "+formatResult(max-min);',
    content, flags=re.DOTALL
)

# Fix 7: Table StringBuilder
content = re.sub(
    r'StringBuilder sb=new StringBuilder\("x\s+f\(x\)\n"\);',
    'StringBuilder sb = new StringBuilder("x\\t\\tf(x)\\n");',
    content
)
content = re.sub(
    r'sb\.append\(formatResult\(x\)\)\.append\("[\s]+"\)\.append\(formatResult\(evalAtX\(expr\.getText\(\)\.toString\(\),x\)\)\)\.append\("\n"\);',
    'sb.append(formatResult(x)).append("\\t\\t").append(formatResult(evalAtX(expr.getText().toString(),x))).append("\\n");',
    content
)

# Fix 8: Base-N msg (long version)
content = re.sub(
    r'String msg="Decimal: "\+val\+"\nBinary:\s+"\+Long\.toBinaryString\(val\)\+"\nOctal:\s+"\+Long\.toOctalString\(val\)\+"\nHex:\s+"\+Long\.toHexString\(val\)\.toUpperCase\(\);',
    'String msg = "Decimal: "+val+"\\nBinary: "+Long.toBinaryString(val)+"\\nOctal: "+Long.toOctalString(val)+"\\nHex: "+Long.toHexString(val).toUpperCase();',
    content, flags=re.DOTALL
)

# Fix 9: Base-N short version inside try
content = re.sub(
    r'String msg="Dec: "\+n\+"\nBin: "\+Long\.toBinaryString\(n\)\+"\nOct: "\+Long\.toOctalString\(n\)\+"\nHex: "\+Long\.toHexString\(n\)\.toUpperCase\(\);',
    'String msg = "Dec: "+n+"\\nBin: "+Long.toBinaryString(n)+"\\nOct: "+Long.toOctalString(n)+"\\nHex: "+Long.toHexString(n).toUpperCase();',
    content, flags=re.DOTALL
)

with open("app/src/main/java/com/example/tool/tools/calculator/CalculatorActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done - checking for remaining issues...")

# Count unclosed string issues
lines = content.split("\n")
for i, line in enumerate(lines, 1):
    stripped = line.strip()
    if stripped and not stripped.startswith("//"):
        # rough check: odd number of unescaped quotes is bad
        count = line.count('"') - line.count('\\"')
        if count % 2 != 0:
            print(f"Line {i}: possible unclosed string: {line.strip()[:80]}")
