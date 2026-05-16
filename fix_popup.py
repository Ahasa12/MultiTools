import os, re

with open('app/src/main/res/values/styles.xml', 'r', encoding='utf-8', errors='ignore') as f:
    styles = f.read()

new_styles = '''
    <style name="AppTheme.PopupOverlay" parent="ThemeOverlay.AppCompat.Light">
        <item name="android:textColor">#000000</item>
    </style>
    <style name="PopupMenuStyle" parent="Widget.AppCompat.PopupMenu">
        <item name="android:popupBackground">#FFFFFF</item>
    </style>
    <style name="OverflowMenuStyle" parent="Widget.AppCompat.PopupMenu.Overflow">
        <item name="android:popupBackground">#FFFFFF</item>
        <item name="overlapAnchor">true</item>
    </style>
'''

theme_items = '''        <item name="popupMenuStyle">@style/PopupMenuStyle</item>
        <item name="actionOverflowMenuStyle">@style/OverflowMenuStyle</item>
        <item name="android:popupMenuStyle">@style/PopupMenuStyle</item>
'''

if 'PopupMenuStyle' not in styles:
    styles = styles.replace('        <!-- Fonts -->', theme_items + '        <!-- Fonts -->')
    styles = styles.replace('</resources>', new_styles + '</resources>')
    with open('app/src/main/res/values/styles.xml', 'w', encoding='utf-8') as f:
        f.write(styles)
    print('Styles updated')
else:
    print('Already has popup styles - updating existing')
    styles = re.sub(r'<item name="android:popupBackground">#[0-9A-Fa-f]+</item>', '<item name="android:popupBackground">#FFFFFF</item>', styles)
    with open('app/src/main/res/values/styles.xml', 'w', encoding='utf-8') as f:
        f.write(styles)

layout_dir = 'app/src/main/res/layout'
fixed = 0
for fname in os.listdir(layout_dir):
    if not fname.endswith('.xml'): continue
    fpath = os.path.join(layout_dir, fname)
    with open(fpath, 'r', encoding='utf-8', errors='ignore') as f:
        layout = f.read()
    if 'Toolbar' in layout and 'popupTheme' not in layout:
        layout = re.sub(
            r'(app:titleTextColor="#FFFFFF")',
            r'\1\n        app:popupTheme="@style/AppTheme.PopupOverlay"',
            layout
        )
        with open(fpath, 'w', encoding='utf-8') as f:
            f.write(layout)
        fixed += 1

print('Fixed toolbars:', fixed)