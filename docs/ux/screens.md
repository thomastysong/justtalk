# Screens

Every screen in the design, in the order of the canvas: 60 still screens and one you can use. Images are in [`design/screens/`](../design/screens/) and their sources in [`design/canvas/`](../design/canvas/). The words on them follow [Copy](copy.md), the paths between them follow [Flows](flows.md), and the Bead is specified in [The Bead](bead-spec.md).

The screens show a phone that is already set up, with example people, messages and figures. Numbers such as "0.5 s" or "10 s of speech in 1.1 s" are examples of what the screen would show, not measurements. No screen has been built or tested on a phone.

## The Bead

### Dictate

| | |
|---|---|
| <a href="../design/screens/BeadReady.png"><img src="../design/screens/BeadReady.png" width="150" alt="Ready beside your keyboard"></a> | **Ready beside your keyboard**<br>A text box is active and the Bead waits beside the keyboard you already use. The small chip names the Mode and language in use. The "Tap to talk" label shows only until you have used it.<br><sub>Brief [§6.2](../00-design-brief.md#62-the-five-looks) · [§6.4](../00-design-brief.md#64-when-and-where-it-shows)</sub> |
| <a href="../design/screens/Main.png"><img src="../design/screens/Main.png" width="150" alt="Hold to talk"></a> | **Hold to talk**<br>You are holding the Bead. Orange means the microphone is open, and its edge moves with your voice. Let go to insert, slide left to cancel, slide up to keep listening.<br><sub>Brief [§6.2](../00-design-brief.md#62-the-five-looks) · [§6.3](../00-design-brief.md#63-default-gestures) · JT-CAP-02</sub> |
| <a href="../design/screens/BeadHandsFree.png"><img src="../design/screens/BeadHandsFree.png" width="150" alt="Hands-free, with live text"></a> | **Hands-free, with live text**<br>One tap starts hands-free dictation. Live text shows what has been heard, with words still settling in grey. The Done button sits where the Bead was, so the same spot starts and finishes.<br><sub>Brief [§6.3](../00-design-brief.md#63-default-gestures) · [§6.5](../00-design-brief.md#65-panels) · JT-ENG-02</sub> |
| <a href="../design/screens/BeadWorking.png"><img src="../design/screens/BeadWorking.png" width="150" alt="Working, and never stuck"></a> | **Working, and never stuck**<br>The microphone is closed and a remote engine is slow. The strip says who is slow and offers the result already made on the phone, so waiting always has a way out.<br><sub>Brief [§6.2](../00-design-brief.md#62-the-five-looks) · [§7.2](../00-design-brief.md#72-engines-jt-eng) · JT-ENG-02</sub> |
| <a href="../design/screens/BeadDone.png"><img src="../design/screens/BeadDone.png" width="150" alt="Inserted, with Undo"></a> | **Inserted, with Undo**<br>The app showed the text, so this is *Inserted*. Undo stays until your next touch or 10 seconds, and one line says where the speech was handled.<br><sub>Brief [§6.2](../00-design-brief.md#62-the-five-looks) · [§7.4](../00-design-brief.md#74-insertion-jt-ins) · JT-INS-01 · JT-INS-06 · JT-QUIET</sub> |
| <a href="../design/screens/BeadFix.png"><img src="../design/screens/BeadFix.png" width="150" alt="Tap a doubtful word to fix it"></a> | **Tap a doubtful word to fix it**<br>More opens what was written. Struck-through words were taken out and come back with a tap. A doubtful word can be heard again, swapped, respoken or spelled, then saved for next time.<br><sub>Brief [§7.5](../00-design-brief.md#75-fix-it-once-jt-fix) · JT-FIX-01 to 03</sub> |
| <a href="../design/screens/BeadReview.png"><img src="../design/screens/BeadReview.png" width="150" alt="Ready to insert, if you want to check first"></a> | **Ready to insert, if you want to check first**<br>The optional review step. It is off from the start and switches on by itself where a rule presses send. It names the app, shows the text, and lets you keep talking before anything is typed.<br><sub>Brief [§6.5](../00-design-brief.md#65-panels) · [§7.4](../00-design-brief.md#74-insertion-jt-ins) · JT-QUIET</sub> |

### Nothing is lost, and you always know

| | |
|---|---|
| <a href="../design/screens/BeadCheckIt.png"><img src="../design/screens/BeadCheckIt.png" width="150" alt="Sent, but the app will not confirm"></a> | **Sent, but the app will not confirm**<br>The text was sent but the app gave no sign of it. Just Talk says so and lets you decide. It never sends the text a second time by itself.<br><sub>Brief [§7.4](../00-design-brief.md#74-insertion-jt-ins) · JT-INS-01 · JT-INS-09</sub> |
| <a href="../design/screens/BeadKept.png"><img src="../design/screens/BeadKept.png" width="150" alt="Kept when an app refuses the text"></a> | **Kept when an app refuses the text**<br>The page refused the text, so it is kept with Insert here, Copy and Retry. It is in History too.<br><sub>Brief [§7.4](../00-design-brief.md#74-insertion-jt-ins) · JT-INS-01</sub> |
| <a href="../design/screens/BeadWillKeep.png"><img src="../design/screens/BeadWillKeep.png" width="150" alt="It warns you before you speak"></a> | **It warns you before you speak**<br>In an app known to refuse text, the badge and card say so before you speak, and offer the Just Talk keyboard instead.<br><sub>Brief [§7.4](../00-design-brief.md#74-insertion-jt-ins) · JT-INS-08 · JT-INS-10</sub> |
| <a href="../design/screens/BeadCancelled.png"><img src="../design/screens/BeadCancelled.png" width="150" alt="Cancel can be undone"></a> | **Cancel can be undone**<br>Cancelling nearly two minutes of speech by mistake is not the end of it: Recover stays on the Bead, and the recording stays in History for 24 hours.<br><sub>Brief [§7.1](../00-design-brief.md#71-capture-jt-cap) · JT-CAP-09</sub> |
| <a href="../design/screens/BeadNeedsYou.png"><img src="../design/screens/BeadNeedsYou.png" width="150" alt="It says what is wrong, in plain words"></a> | **It says what is wrong, in plain words**<br>Something stopped the dictation. One sentence names the cause, one button goes to the fix, and the card says whether anything was recorded.<br><sub>Brief [§6.2](../00-design-brief.md#62-the-five-looks) · JT-CAP-08 · JT-SUP</sub> |
| [Source](../design/canvas/BeadTry.dc.html) | **Try it (interactive)**<br>A working model of the Bead: tap, hold, slide to cancel or keep listening, More, pause, Undo. Open it on the design canvas and press Play, or use the [prototype](../../prototype/bead-lab/index.html).<br><sub>Brief [§6.3](../00-design-brief.md#63-default-gestures) · [§6.5](../00-design-brief.md#65-panels)</sub> |

### Switch, edit, move, hide

| | |
|---|---|
| <a href="../design/screens/BeadModes.png"><img src="../design/screens/BeadModes.png" width="150" alt="Switch Mode or language"></a> | **Switch Mode or language**<br>Switch Mode or language without leaving the app, and say how long the choice should last: this once, while you are here, or always here.<br><sub>Brief [§8](../00-design-brief.md#8-modes-and-rules-jt-mode) · [§9](../00-design-brief.md#9-words-languages-context-history) · JT-MODE-02 · JT-LANG-01</sub> |
| <a href="../design/screens/BeadMore.png"><img src="../design/screens/BeadMore.png" width="150" alt="More, for everything else"></a> | **More, for everything else**<br>Everything else the Bead can do, as a plain list, including moving it without dragging. The same actions are offered to TalkBack and Switch Access.<br><sub>Brief [§6.1](../00-design-brief.md#61-principles) · [§6.3](../00-design-brief.md#63-default-gestures) · JT-ACC</sub> |
| <a href="../design/screens/BeadEdit.png"><img src="../design/screens/BeadEdit.png" width="150" alt="Edit by voice"></a> | **Edit by voice**<br>Select text, say the change, and compare before and after. Nothing is replaced until you choose Apply.<br><sub>Brief [§8](../00-design-brief.md#edit-by-voice-and-ask-jt-edit) · JT-EDIT-01 · JT-EDIT-06</sub> |
| <a href="../design/screens/BeadMove.png"><img src="../design/screens/BeadMove.png" width="150" alt="Moving it"></a> | **Moving it**<br>Drag the Bead anywhere along an edge and it stays there in every app. Dropping it on Hide… opens the choices on the next screen.<br><sub>Brief [§6.3](../00-design-brief.md#63-default-gestures) · [§6.4](../00-design-brief.md#64-when-and-where-it-shows)</sub> |
| <a href="../design/screens/BeadHide.png"><img src="../design/screens/BeadHide.png" width="150" alt="Hide it, your way"></a> | **Hide it, your way**<br>Hide it for an hour, in this app, or until you turn it back on. The sheet lists the ways to bring it back.<br><sub>Brief [§6.2](../00-design-brief.md#62-the-five-looks) · [§6.4](../00-design-brief.md#64-when-and-where-it-shows)</sub> |
| <a href="../design/screens/BeadTab.png"><img src="../design/screens/BeadTab.png" width="150" alt="It gets out of the way"></a> | **It gets out of the way**<br>In search boxes the Bead waits as a small tab at the edge, so it is not in the way of short typing.<br><sub>Brief [§6.4](../00-design-brief.md#64-when-and-where-it-shows) · JT-MODE-06</sub> |

### The system

| | |
|---|---|
| <a href="../design/screens/BeadStates.png"><img src="../design/screens/BeadStates.png" width="300" alt="Five looks, one hue"></a> | **Five looks, one hue**<br>The whole system on one sheet: five looks, their variants, dark screens, and the same shapes with colour taken away.<br><sub>Brief [§6.1](../00-design-brief.md#61-principles) · [§6.2](../00-design-brief.md#62-the-five-looks) · JT-ACC</sub> |
| <a href="../design/screens/BeadOff.png"><img src="../design/screens/BeadOff.png" width="150" alt="When the phone switches the Bead off"></a> | **When the phone switches the Bead off**<br>What you see if Android or the phone maker switches the Bead off: a notification or the tile where they still run, and the app itself every time.<br><sub>Brief [§6.2](../00-design-brief.md#62-the-five-looks) · JT-REL-02 · JT-REL-04 · JT-REL-07</sub> |

## The app

### Home, History and Words

| | |
|---|---|
| <a href="../design/screens/Home.png"><img src="../design/screens/Home.png" width="150" alt="Home"></a> | **Home**<br>Whether it is ready, a microphone that makes a real note, the latest dictations with their outcomes, and the Health summary.<br><sub>Brief [§5.1](../00-design-brief.md#51-app-structure) · JT-REL-01</sub> |
| <a href="../design/screens/History.png"><img src="../design/screens/History.png" width="150" alt="History"></a> | **History**<br>Every dictation with its outcome, including the ones that were kept or cancelled. Anything can be searched, recovered or inserted again.<br><sub>Brief [§9](../00-design-brief.md#9-words-languages-context-history) · JT-HIST · JT-CAP-03</sub> |
| <a href="../design/screens/HistoryDetail.png"><img src="../design/screens/HistoryDetail.png" width="150" alt="History · One dictation and its Receipt"></a> | **History · One dictation and its Receipt**<br>One dictation: the audio, what you said, what was written and exactly what changed. The Receipt lists the engine, where audio went, what was read and how the text got in.<br><sub>Brief [§9](../00-design-brief.md#9-words-languages-context-history) · [§7.3](../00-design-brief.md#73-text-stages-jt-txt) · JT-PRIV-03 · JT-TXT-02</sub> |
| <a href="../design/screens/Notes.png"><img src="../design/screens/Notes.png" width="150" alt="History · A note"></a> | **History · A note**<br>Notes opens over any app and keeps longer thoughts on the phone, with sharing and "Send to…".<br><sub>Brief [§9](../00-design-brief.md#9-words-languages-context-history) · JT-NOTE-01 · JT-NOTE-02</sub> |
| <a href="../design/screens/Words.png"><img src="../design/screens/Words.png" width="150" alt="Words · Dictionary and snippets"></a> | **Words · Dictionary and snippets**<br>Names, terms and replacements, with no limit on entries. A word you have fixed twice is offered here, not in a pop-up.<br><sub>Brief [§9](../00-design-brief.md#9-words-languages-context-history) · JT-DICT-01 · JT-SNIP · JT-QUIET</sub> |
| <a href="../design/screens/TeachFromText.png"><img src="../design/screens/TeachFromText.png" width="150" alt="Words · Teach it your names from any text"></a> | **Words · Teach it your names from any text**<br>Open a document and tick the names and terms worth learning. The file is read on the phone.<br><sub>Brief [§9](../00-design-brief.md#9-words-languages-context-history) · JT-DICT-05</sub> |

### Modes, rules, languages, engines

| | |
|---|---|
| <a href="../design/screens/Modes.png"><img src="../design/screens/Modes.png" width="150" alt="Modes"></a> | **Modes**<br>The nine built-in Modes and one of your own. Each says what it does to your words and whether anything leaves the phone.<br><sub>Brief [§8](../00-design-brief.md#8-modes-and-rules-jt-mode) · JT-MODE-01</sub> |
| <a href="../design/screens/ModeEditor.png"><img src="../design/screens/ModeEditor.png" width="150" alt="Modes · Your own Mode, made from Email"></a> | **Modes · Your own Mode, made from Email**<br>Your own Mode, copied from a built-in one. The example at the top changes as you change the settings, so every setting has a visible effect.<br><sub>Brief [§8](../00-design-brief.md#8-modes-and-rules-jt-mode) · [§7.3](../00-design-brief.md#73-text-stages-jt-txt) · JT-MODE-01 · JT-TXT-01</sub> |
| <a href="../design/screens/AppRules.png"><img src="../design/screens/AppRules.png" width="150" alt="Modes · App Rules that explain themselves"></a> | **Modes · App Rules that explain themselves**<br>Which Mode each kind of app, text box or single app gets. A rule Just Talk has noticed is proposed once, with its reason, and never switched on by itself.<br><sub>Brief [§8](../00-design-brief.md#8-modes-and-rules-jt-mode) · JT-MODE-06 · JT-MODE-08</sub> |
| <a href="../design/screens/RuleEditor.png"><img src="../design/screens/RuleEditor.png" width="150" alt="App Rules · One page for each app"></a> | **App Rules · One page for each app**<br>Everything for one app on one page. Each value says whether it was changed here or comes from the Mode or the global setting, and the rule says why it exists.<br><sub>Brief [§8](../00-design-brief.md#8-modes-and-rules-jt-mode) · JT-MODE-07</sub> |
| <a href="../design/screens/Languages.png"><img src="../design/screens/Languages.png" width="150" alt="Settings · Languages, told straight"></a> | **Settings · Languages, told straight**<br>Per language: what works on this phone, what needs a download, and what needs an engine elsewhere.<br><sub>Brief [§9](../00-design-brief.md#9-words-languages-context-history) · JT-LANG-01 to 03 · JT-QA-02</sub> |
| <a href="../design/screens/Engines.png"><img src="../design/screens/Engines.png" width="150" alt="Settings · Engines"></a> | **Settings · Engines**<br>Speech and clean-up engines with size, measured speed on this phone and where your words go. Your own keys and your own server are first-class choices.<br><sub>Brief [§7.2](../00-design-brief.md#72-engines-jt-eng) · JT-ENG-01 to 09</sub> |

### Make it yours

| | |
|---|---|
| <a href="../design/screens/Bead.png"><img src="../design/screens/Bead.png" width="150" alt="Bead · Make it yours"></a> | **Bead · Make it yours**<br>Start from a preset, then tune. The last change can always be undone.<br><sub>Brief [§11](../00-design-brief.md#11-customisation) · JT-STU-10</sub> |
| <a href="../design/screens/BeadLook.png"><img src="../design/screens/BeadLook.png" width="150" alt="Bead · Look, with a live preview"></a> | **Bead · Look, with a live preview**<br>Skin, size, opacity, idle behaviour and meter, with a live preview you can drag and pinch.<br><sub>Brief [§11.3](../00-design-brief.md#113-skins-jt-stu-01) · JT-STU-01</sub> |
| <a href="../design/screens/BeadBehaviour.png"><img src="../design/screens/BeadBehaviour.png" width="150" alt="Bead · Behaviour"></a> | **Bead · Behaviour**<br>When the Bead shows, where it rests, how hiding works, Live text and automatic finish.<br><sub>Brief [§6.4](../00-design-brief.md#64-when-and-where-it-shows) · [§11](../00-design-brief.md#11-customisation) · JT-STU-11</sub> |
| <a href="../design/screens/BeadGestures.png"><img src="../design/screens/BeadGestures.png" width="150" alt="Bead · Gestures and keys"></a> | **Bead · Gestures and keys**<br>Three gestures are on from the start. Every other one says what it costs before you switch it on.<br><sub>Brief [§11.2](../00-design-brief.md#112-bindings-jt-stu-04) · JT-STU-04</sub> |
| <a href="../design/screens/SkinEditor.png"><img src="../design/screens/SkinEditor.png" width="150" alt="Bead · Your own skin, checked as you make it"></a> | **Bead · Your own skin, checked as you make it**<br>Change shapes, colours and sounds. A skin that would hide a look or fail contrast cannot be saved.<br><sub>Brief [§11.3](../00-design-brief.md#113-skins-jt-stu-01) · JT-STU-01</sub> |
| <a href="../design/screens/Automation.png"><img src="../design/screens/Automation.png" width="150" alt="Settings · Automation, one permission at a time"></a> | **Settings · Automation, one permission at a time**<br>Let other apps start a dictation or receive the result, one permission at a time.<br><sub>Brief [§11](../00-design-brief.md#11-customisation) · JT-AUTO</sub> |
| <a href="../design/screens/ImportReview.png"><img src="../design/screens/ImportReview.png" width="150" alt="Sharing · Nothing risky switches itself on"></a> | **Sharing · Nothing risky switches itself on**<br>A shared pack is opened item by item. Anything that sends text, presses send or reads the screen arrives unticked.<br><sub>Brief [§11.4](../00-design-brief.md#114-sharing-contract-jt-stu-09) · JT-STU-09 · JT-STU-10</sub> |

### Trust you can check

| | |
|---|---|
| <a href="../design/screens/Settings.png"><img src="../design/screens/Settings.png" width="150" alt="Settings"></a> | **Settings**<br>The whole app in one short list, with search over every setting.<br><sub>Brief [§5.1](../00-design-brief.md#51-app-structure) · JT-STU-11</sub> |
| <a href="../design/screens/Surfaces.png"><img src="../design/screens/Surfaces.png" width="150" alt="Settings · Ways in"></a> | **Settings · Ways in**<br>Every way in, whether it is on, and what each one needs.<br><sub>Brief [§5](../00-design-brief.md#5-surfaces-many-ways-in-one-core) · JT-SRF</sub> |
| <a href="../design/screens/Health.png"><img src="../design/screens/Health.png" width="150" alt="Settings · Health"></a> | **Settings · Health**<br>Live checks, the phone-specific steps, your own counts of Inserted, Check it and Kept, and a test that runs the whole path.<br><sub>Brief [§2](../00-design-brief.md#2-the-six-promises) · JT-REL-01 · JT-REL-08 · JT-REL-11 · JT-QA-03</sub> |
| <a href="../design/screens/Privacy.png"><img src="../design/screens/Privacy.png" width="150" alt="Settings · Privacy and data"></a> | **Settings · Privacy and data**<br>What has left the phone, what Just Talk notices, how long things are kept, and a pause that stops it noticing anything.<br><sub>Brief [§9](../00-design-brief.md#9-words-languages-context-history) · JT-PRIV-02 · JT-PRIV-08 · JT-PRIV-10</sub> |
| <a href="../design/screens/AccessLog.png"><img src="../design/screens/AccessLog.png" width="150" alt="Settings · Access log"></a> | **Settings · Access log**<br>Every time Just Talk looked at a text box: when, in which app, what kind of look, and why.<br><sub>Brief [§9](../00-design-brief.md#9-words-languages-context-history) · JT-PRIV-04</sub> |
| <a href="../design/screens/Stats.png"><img src="../design/screens/Stats.png" width="150" alt="Settings · Stats, kept on this phone"></a> | **Settings · Stats, kept on this phone**<br>Words, speed and time saved, counted on the phone and never uploaded.<br><sub>Brief [§9](../00-design-brief.md#9-words-languages-context-history) · JT-STAT</sub> |
| <a href="../design/screens/HomeDark.png"><img src="../design/screens/HomeDark.png" width="150" alt="Home in the dark theme"></a> | **Home in the dark theme**<br>The same screen in the dark theme.<br><sub>Brief [§5.1](../00-design-brief.md#51-app-structure) · JT-ACC</sub> |

## First run

### First run: talking inside a minute

| | |
|---|---|
| <a href="../design/screens/Welcome.png"><img src="../design/screens/Welcome.png" width="150" alt="Welcome"></a> | **Welcome**<br>One promise, one example of what the clean-up does, and two ways forward. No account, no carousel.<br><sub>Brief [§5.2](../00-design-brief.md#52-first-run-jt-onb) · JT-ONB-01</sub> |
| <a href="../design/screens/TryFirst.png"><img src="../design/screens/TryFirst.png" width="150" alt="Your first dictation, inside a minute"></a> | **Your first dictation, inside a minute**<br>The first dictation needs only the microphone. The better model downloads while you carry on.<br><sub>Brief [§5.2](../00-design-brief.md#52-first-run-jt-onb) · JT-ONB-01</sub> |
| <a href="../design/screens/WaysIn.png"><img src="../design/screens/WaysIn.png" width="150" alt="Choose your way in"></a> | **Choose your way in**<br>The Bead or the Just Talk keyboard, with what each one needs. People who use strict bank apps are told here, before they choose.<br><sub>Brief [§5](../00-design-brief.md#5-surfaces-many-ways-in-one-core) · [§5.2](../00-design-brief.md#52-first-run-jt-onb) · JT-ONB-03 · JT-REL-09</sub> |
| <a href="../design/screens/Disclosure.png"><img src="../design/screens/Disclosure.png" width="150" alt="What accessibility access is used for"></a> | **What accessibility access is used for**<br>What accessibility access is used for, what is read each time, and what it never does. The keyboard is an equal way out.<br><sub>Brief [§9](../00-design-brief.md#9-words-languages-context-history) · [§5.2](../00-design-brief.md#52-first-run-jt-onb) · JT-PRIV-09 · JT-PRIV-12</sub> |
| <a href="../design/screens/FindSwitch.png"><img src="../design/screens/FindSwitch.png" width="150" alt="Finding the right switch"></a> | **Finding the right switch**<br>A picture of the two switches Android will show, and which one to leave for later.<br><sub>Brief [§5.2](../00-design-brief.md#52-first-run-jt-onb) · JT-ONB-05</sub> |
| <a href="../design/screens/Practice.png"><img src="../design/screens/Practice.png" width="150" alt="Practise once"></a> | **Practise once**<br>Try hold, release and cancel once, in a safe box.<br><sub>Brief [§5.2](../00-design-brief.md#52-first-run-jt-onb) · [§6.3](../00-design-brief.md#63-default-gestures) · JT-ONB-04</sub> |
| <a href="../design/screens/HowTidy.png"><img src="../design/screens/HowTidy.png" width="150" alt="How tidy?"></a> | **How tidy?**<br>The same sentence under Tidy and Rewrite, so the choice is made by looking.<br><sub>Brief [§5.2](../00-design-brief.md#52-first-run-jt-onb) · [§7.3](../00-design-brief.md#73-text-stages-jt-txt) · JT-TXT-01</sub> |
| <a href="../design/screens/KeepAwake.png"><img src="../design/screens/KeepAwake.png" width="150" alt="One more thing for this phone"></a> | **One more thing for this phone**<br>The settings this maker's phones need, one at a time, each checked and marked done.<br><sub>Brief [§5.2](../00-design-brief.md#52-first-run-jt-onb) · JT-REL-08</sub> |

## More ways in

| | |
|---|---|
| <a href="../design/screens/Keyboard.png"><img src="../design/screens/Keyboard.png" width="150" alt="The Just Talk keyboard · No accessibility access needed"></a> | **The Just Talk keyboard · No accessibility access needed**<br>A voice keyboard that needs no accessibility access. It switches back to your own keyboard when you finish.<br><sub>Brief [§5](../00-design-brief.md#5-surfaces-many-ways-in-one-core) · JT-SRF · JT-REL-06</sub> |
| <a href="../design/screens/SystemSurfaces.png"><img src="../design/screens/SystemSurfaces.png" width="150" alt="Other ways in · Tile and notifications first, widget and live update later"></a> | **Other ways in · Tile and notifications first, widget and live update later**<br>The tile, the notifications, the live update and the widget.<br><sub>Brief [§5](../00-design-brief.md#5-surfaces-many-ways-in-one-core) · JT-SRF</sub> |
| <a href="../design/screens/BankMode.png"><img src="../design/screens/BankMode.png" width="150" alt="Bank mode · For bank apps that refuse to open"></a> | **Bank mode · For bank apps that refuse to open**<br>Some bank apps will not open while any accessibility service is on. Bank mode switches Just Talk's off and shows two ways to bring it back.<br><sub>Brief [§6.4](../00-design-brief.md#64-when-and-where-it-shows) · JT-REL-09</sub> |
| <a href="../design/screens/Tablet.png"><img src="../design/screens/Tablet.png" width="300" alt="Tablet with a hardware keyboard"></a> | **Tablet with a hardware keyboard**<br>On a tablet with a keyboard, Live text sits beside the Bead and one key combination starts and finishes.<br><sub>Brief [§6.4](../00-design-brief.md#64-when-and-where-it-shows) · [§6.5](../00-design-brief.md#65-panels) · JT-STU-04</sub> |

### Skins: the same five looks

| | |
|---|---|
| <a href="../design/screens/SkinTally.png"><img src="../design/screens/SkinTally.png" width="150" alt="Skin · Tally Light"></a> | **Skin · Tally Light**<br>The same five looks as a mixing desk, for people who want every readout.<br><sub>Brief [§11.3](../00-design-brief.md#113-skins-jt-stu-01) · JT-STU-01</sub> |
| <a href="../design/screens/SkinBlend.png"><img src="../design/screens/SkinBlend.png" width="150" alt="Skin · Blend"></a> | **Skin · Blend**<br>The same five looks tinted from the wallpaper.<br><sub>Brief [§11.3](../00-design-brief.md#113-skins-jt-stu-01) · JT-STU-01</sub> |
