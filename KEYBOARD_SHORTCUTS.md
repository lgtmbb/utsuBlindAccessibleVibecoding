# Utsu2 keyboard shortcuts

This is a complete, source-verified list of every keyboard shortcut in this fork -- the ones
that already existed in upstream Utsu 0.4.5, and the ones added by this fork. It was compiled by
reading every `setAccelerator(...)` call and every `KeyCodeCombination(...)` check in the
codebase (`UtsuController.java`, `SongController.java`, `VoicebankController.java`,
`UtsuApp.java`), specifically to confirm none of this fork's additions collide with anything
already bound -- see "Added by this fork" below for the one collision that was caught and fixed
(Ctrl+N) before it shipped.

## Global (all tabs)

| Shortcut | Action |
|---|---|
| Ctrl+N | New Song |
| Ctrl+Shift+N | New Voicebank |
| Ctrl+O | Open Song |
| Ctrl+Shift+O | Open Voicebank |
| Ctrl+S | Save |
| Ctrl+Shift+S | Save As |
| Ctrl+W | Export to WAV |
| Ctrl+, | Preferences (Ctrl+Comma on Windows/Linux; Cmd+Comma on macOS) |
| Ctrl+Z | Undo |
| Ctrl+Shift+Z | Redo |
| Ctrl+X | Cut |
| Ctrl+C | Copy |
| Ctrl+V | Paste |
| Ctrl+D | Delete |
| Ctrl+A | Select All |
| Ctrl+R | Refresh Editor |
| Ctrl+E | Note Properties |
| Ctrl+= | Zoom In (horizontal) |
| Ctrl+- | Zoom Out (horizontal) |
| Ctrl+Shift+= | Zoom In (vertical) |
| Ctrl+Shift+- | Zoom Out (vertical) |
| Ctrl+P | Properties |
| Ctrl+Shift+P | Portamento Editor |
| Ctrl+Shift+V | Vibrato Editor |
| Ctrl+Shift+E | Envelope Editor |
| Ctrl+Shift+I | Insert Lyrics |
| Ctrl+Shift+X | Prefix/Suffix |
| Ctrl+Shift+C | Reclist Converter |
| Ctrl+Shift+/ | Help |
| Tab | Switch tabs (a non-accelerator global filter behavior, distinct from Song-tab note navigation below) |

## Song tab

| Shortcut | Action |
|---|---|
| Space | Play/pause |
| Ctrl+Space | Play/pause from selection start |
| V | Paste at cursor |
| W | Paste at cursor (alternate) |
| B | Open Note Properties for current note |
| Backspace | Delete selected note(s) |
| Enter | Edit lyric of the focused note |
| Tab / Right Arrow | Focus next note |
| Shift+Tab / Left Arrow | Focus previous note |

### Added by this fork (all newly checked against the table above, plus Windows-reserved and NVDA-reserved combinations, before being picked)

| Shortcut | Action | Why this key was free |
|---|---|---|
| Up Arrow | Move focused note's pitch up one semitone | Not bound to anything above |
| Down Arrow | Move focused note's pitch down one semitone | Not bound to anything above |
| Ctrl+Shift+Left Arrow | Move focused note earlier in time by one quantize step | **Originally Ctrl+Left (no Shift); moved to Ctrl+Shift+Left in response to a report that Ctrl+Left/Right felt slow switching between the top-level menus (File, Edit, etc.), to rule out this shortcut as a contributing cause.** Checked: free everywhere else in the codebase, no Windows or NVDA reservation. Does **not** change duration -- see Shift+Left below for that. |
| Ctrl+Shift+Right Arrow | Move focused note later in time by one quantize step | Same as above. |
| Ctrl+Left Arrow | Shorten the focused note by one quantize step (spoken: the note's new state) | Moved from Shift+Left, which clashed with other uses of Shift+arrows; Ctrl+arrows are not used by NVDA, Windows or this app |
| Ctrl+Right Arrow | Lengthen the focused note by one quantize step | Same as above |
| Ctrl+F2 | Insert a new note right after the focused note (also in the new Note menu) | **Requested as Ctrl+Shift+N (collided with "New Voicebank"), then tried as Ctrl+Alt+N -- both wrong.** Ctrl+Alt+&lt;letter&gt; is fundamentally unsafe on Windows for any international/non-US keyboard layout (Hungarian included): Windows treats AltGr (the right-hand Alt key present on those layouts) as a synthetic Ctrl+Alt press, so any Ctrl+Alt+letter shortcut silently fires instead of the special character the user meant to type -- documented directly by Microsoft/VS Code/PowerToys/JetBrains bug trackers, including a Hungarian-layout example ("Press AltGr+B... Actual: the Ctrl+Alt+B shortcut fires"). Worse, Ctrl+Alt+N specifically is NVDA's own default shortcut to start NVDA itself, so it was a double conflict. Function keys are never remapped by AltGr on any keyboard layout, so Ctrl+F2 was used instead: not used anywhere in this codebase, not an NVDA gesture (NVDA's own commands need its Insert/Caps-Lock modifier, not plain Ctrl+F-key), and not a Windows-reserved global shortcut (Ctrl+F2 is only meaningful inside specific apps like Word/Excel, not system-wide) |
| Alt+N | Open "Create Note at Position" dialog (also in the new Note menu) | **Originally bound to Ctrl+N, which collided with the pre-existing "New Song" accelerator above -- caught and moved to Alt+N.** No accelerator in this codebase uses the Alt modifier; every `Menu`/`MenuItem` in `UtsuScene.fxml` has `mnemonicParsing="false"`, so Alt+letter cannot collide with a menu mnemonic in this app either; Windows' own global Alt-combinations (Alt+Tab, Alt+F4, Alt+Space, Alt+Esc) do not use letter keys; NVDA's own commands are bound to its modifier key (Insert, or Caps Lock if reconfigured), not plain Alt+letter, on native desktop apps |
| Alt+B | Edit the pitch bend (portamento) of the focused note: segments, lengths, curve types, pitch offsets (also in the Note menu) | Plain Alt+letter is free: no accelerator uses Alt, menu mnemonics are off, and Alt without Ctrl is not synthesized by AltGr |
| F4 | Edit Note form: pitch, start and length as exact values (also in the Note menu) | F-keys are never AltGr targets and no F4 is bound elsewhere in the app (Alt+F4 stays Windows' close) |

None of the above use the Insert key, which NVDA itself uses as its default command modifier --
using it here would conflict with NVDA's own shortcuts on any system using NVDA's default
keyboard layout.

## Voicebank tab

| Shortcut | Action |
|---|---|
| Space | Play/pause |
| Ctrl+Space | Play/pause from selection start |
| Ctrl+Shift+Space | (reserved; see VoicebankController.java) |

### Added by this fork

| Shortcut | Action |
|---|---|
| (menu only, via the new "Voicebank" menu) | Extract a Voicebank .zip File... |

## Notes

- "Ctrl" above means the JavaFX `SHORTCUT_DOWN` modifier, which is Ctrl on Windows/Linux and Cmd
  on macOS. This fork targets Windows, but the mapping is automatic if this is ever built for
  another platform.
- **Never bind Ctrl+Alt+&lt;letter/digit&gt; in this app.** Windows treats AltGr (present on
  Hungarian and most other non-US keyboard layouts) as a synthetic Ctrl+Alt press, so any
  Ctrl+Alt+letter shortcut here would silently fire instead of the special character a user on
  such a layout is trying to type. This is a Windows OS-level design decision, not something an
  app can opt out of. Ctrl+Alt combined with a non-character key (function keys, arrows,
  Home/End/PageUp/PageDown, Escape) is not affected, since AltGr only ever remaps
  character-producing keys.
- This list should be updated whenever a new shortcut is added anywhere in the codebase, and
  re-checked against this same table first.

## Every right-click option has a keyboard route

Alt, or F10, opens the menu bar. Every command below is also a menu item (the shortcut is in its
label). In the song editor the commands act on the note that has the focus (Tab / Shift+Tab).

| Right-click option | Keyboard / menu |
| --- | --- |
| Note: Cut / Copy / Delete | Ctrl+X / Ctrl+C / Ctrl+D (Edit menu) |
| Note: Vibrato (on/off) | F6 (Note menu: Toggle Vibrato) |
| Note: Vibrato Editor (the on-screen handles) | Alt+I: form with the note's eight vibrato values (Note menu: Edit Vibrato); many notes at once: Ctrl+Shift+V, "apply to selection" |
| Note: Open Lyric Config | F7 (Note menu) |
| Note: Note Properties | Ctrl+E (Edit menu) |
| Note: Clear Cache | F8 (Note menu) |
| Pitch bend control points: add / remove / curve type | Alt+B (Note menu: Edit Pitch Bend) |
| Song background: Paste / Select All | Ctrl+V / Ctrl+A (Edit menu) |
| Song background: Clear Selection | Ctrl+Shift+A (Note menu) |
| Voicebank icon on the song screen: Open / Change voicebank | Alt+V / Alt+C (Voicebank menu) |
| Voicebank entry list: Add Alias | Alt+A, or Menu key / Shift+F10 on the list |
| Voicebank entry list: Generate .frq File | Alt+G (same menu) |
| Voicebank entry list: Delete | Alt+D (same menu) |
| Frq column header: Generate Missing / Replace all .frq | Alt+M / Alt+R (Voicebank menu) |
| Voicebank lyric config: Play / with resampler / without modulation | Space / Ctrl+Space / Ctrl+Shift+Space |
| Piano key click (hear a pitch) | F9 plays the focused note's pitch (Note menu: Play Pitch of Note) |
| Lyric config: drag the offset / consonant / cutoff / preutterance / overlap bars | Alt+E opens a form with the five values in milliseconds (Voicebank menu), undoable |
| Lyric config sidebar icons: Play / Frequency / Waveform / Spectrogram | real toggle buttons (Tab to them, Space), or Space for play, Alt+Y / Alt+W / Alt+S |
| Theme gear menu in Preferences | a real button: Tab to it, Enter |

items, Open Plugin, and the Show Lyrics / Aliases / Pitchbends view toggles.

Menu-only commands (no shortcut; Alt or F10, then the arrow keys): Clear recent files, Import USTx /
VSQx / MIDI, Open Plugin, Extract a Voicebank .zip File, the Show Lyrics / Aliases / Pitchbends view
toggles, About, About This Build, Debug Log Location.
