path = 'app/src/main/java/com/example/tool/tools/notes/NotesActivity.java'
with open(path, 'r', encoding='utf-8', errors='ignore') as f:
    lines = f.readlines()

new_method = [
    '    private void showNoteContextMenu(Note note) {\n',
    '        String[] opts = {\"Edit\", \"Delete\", \"Pin/Unpin\", \"Share\", \"Copy\"};\n',
    '        new android.app.AlertDialog.Builder(this).setTitle(note.getTitle()).setItems(opts, (d, w) -> {\n',
    '            if (w == 0) {\n',
    '                android.content.Intent it = new android.content.Intent(this, NoteEditorActivity.class);\n',
    '                it.putExtra(\"note_id\", note.getId()); startActivity(it);\n',
    '            } else if (w == 1) {\n',
    '                new android.app.AlertDialog.Builder(this).setTitle(\"Delete Note\")\n',
    '                    .setMessage(\"Delete this note? This cannot be undone.\")\n',
    '                    .setPositiveButton(\"Delete\", (d2, w2) -> {\n',
    '                        viewModel.deleteNote(note);\n',
    '                        android.widget.Toast.makeText(this, \"Note deleted\", android.widget.Toast.LENGTH_SHORT).show();\n',
    '                    }).setNegativeButton(\"Cancel\", null).show();\n',
    '            } else if (w == 2) {\n',
    '                note.setPinned(!note.isPinned()); viewModel.updateNote(note);\n',
    '                android.widget.Toast.makeText(this, note.isPinned() ? \"Pinned\" : \"Unpinned\", android.widget.Toast.LENGTH_SHORT).show();\n',
    '            } else if (w == 3) {\n',
    '                android.content.Intent sh = new android.content.Intent(android.content.Intent.ACTION_SEND);\n',
    '                sh.setType(\"text/plain\"); sh.putExtra(android.content.Intent.EXTRA_TEXT, note.getTitle() + \"\\n\\n\" + note.getContent());\n',
    '                startActivity(android.content.Intent.createChooser(sh, \"Share\"));\n',
    '            } else if (w == 4) {\n',
    '                android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);\n',
    '                cm.setPrimaryClip(android.content.ClipData.newPlainText(\"note\", note.getTitle() + \"\\n\" + note.getContent()));\n',
    '                android.widget.Toast.makeText(this, \"Copied\", android.widget.Toast.LENGTH_SHORT).show();\n',
    '            }\n',
    '        }).show();\n',
    '    }\n',
    '}\n'
]

out = []
i = 0
while i < len(lines):
    if 'private void showNoteContextMenu' in lines[i]:
        out.extend(new_method)
        # skip old method body
        while i < len(lines) and not (lines[i].strip() == '}' and i > 0 and 'showNoteContextMenu' not in lines[i]):
            i += 1
        i += 1  # skip closing }
        i += 1  # skip final }
        break
    else:
        out.append(lines[i])
    i += 1

with open(path, 'w', encoding='utf-8') as f:
    f.writelines(out)

with open(path, 'r', encoding='utf-8', errors='ignore') as f:
    v = f.read()
print('Delete added:', 'deleteNote' in v)
print('Last 300 chars:', v[-300:])