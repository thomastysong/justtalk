"""Write docs/ux/screens.md from the canvas index plus the notes below."""
import json, os
R=os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
idx=json.load(open(R+'/docs/design/canvas/canvas.json'))
B='../00-design-brief.md'
A={'s2':'#2-the-six-promises','s10':'#10-trust','s5':'#5-surfaces-many-ways-in-one-core','s51':'#51-app-structure','s52':'#52-first-run-jt-onb','s61':'#61-principles','s62':'#62-the-five-looks','s63':'#63-default-gestures','s64':'#64-when-and-where-it-shows','s65':'#65-panels',
'cap':'#71-capture-jt-cap','eng':'#72-engines-jt-eng','txt':'#73-text-stages-jt-txt','ins':'#74-insertion-jt-ins','fix':'#75-fix-it-once-jt-fix','mode':'#8-modes-and-rules-jt-mode','edit':'#edit-by-voice-and-ask-jt-edit','s9':'#9-words-languages-context-history','cus':'#11-customisation','bind':'#112-bindings-jt-stu-04','skin':'#113-skins-jt-stu-01','share':'#114-sharing-contract-jt-stu-09'}
N={'s2':'§2','s10':'§10','s5':'§5','s51':'§5.1','s52':'§5.2','s61':'§6.1','s62':'§6.2','s63':'§6.3','s64':'§6.4','s65':'§6.5','cap':'§7.1','eng':'§7.2','txt':'§7.3','ins':'§7.4','fix':'§7.5','mode':'§8','edit':'§8','s9':'§9','cus':'§11','bind':'§11.2','skin':'§11.3','share':'§11.4'}
E={
'BeadReady':('A text box is active and the Bead waits beside the keyboard you already use. The small chip names the Mode and language in use. The "Tap to talk" label shows the first three times only.','s62 s64',''),
'Main':('You are holding the Bead. Orange means the microphone is open, and its edge moves with your voice. Let go to insert, slide left to cancel, slide up to keep listening.','s62 s63','JT-CAP-02'),
'BeadHandsFree':('One tap starts hands-free dictation. Live text shows what has been heard, with words still settling in grey. The Done button sits where the Bead was, so the same spot starts and finishes.','s63 s65','JT-ENG-02'),
'BeadWorking':('The microphone is closed and a remote engine is slow. The strip says who is slow, offers the result already made on the phone, and gives Cancel a row of its own. Readouts are switched on here, so a line says where the words went; from the start they are off.','s62 eng','JT-ENG-02'),
'BeadDone':('The app showed the text, so this is *Inserted*. Undo stays until your next touch or 10 seconds, and one line says where the speech was handled.','s62 ins','JT-INS-01 · JT-INS-06 · JT-QUIET'),
'BeadFix':('More opens what you said. Struck-through words were taken out and come back with a tap. A doubtful word can be played back, swapped for another, said again or spelled.','fix','JT-FIX-01 to 03'),
'BeadFixed':('A word has just been put right in Messages, and Undo takes that back. One switch saves the spelling to Words, so it is written this way from then on.','fix','JT-FIX-02 · JT-FIX-03'),
'BeadReview':('The optional review step. It is off from the start and switches on by itself where a Mode or rule presses send. It names the app and shows the text tidied or as you said it. Here nothing is typed until you tap Insert; where send is pressed, a visible countdown may finish it instead.','s65 ins','JT-QUIET'),
'BeadCheckIt':('The text was sent but the app gave no sign of it. Just Talk says so and lets you decide. It never sends the text a second time by itself.','ins','JT-INS-01 · JT-INS-09'),
'BeadKept':('The page refused the text, so it is kept with Copy, Insert here and Retry. It is in History too.','ins','JT-INS-01'),
'BeadWillKeep':('In an app known to refuse text, the badge and a strip say so before you speak, and offer the Just Talk keyboard instead.','ins','JT-INS-08 · JT-INS-10'),
'BeadCancelled':('Cancelling nearly two minutes of speech by mistake is not the end of it: Recover stands beside the Bead, and the recording stays in History for 24 hours.','cap','JT-CAP-09'),
'BeadNeedsYou':('Something stopped the dictation. One sentence names the cause, one button goes to the fix, and the card says whether anything was recorded.','s62','JT-CAP-08 · JT-SUP'),
'BeadTry':('A working model of the Bead: tap, hold, slide to cancel or keep listening, More, pause, Undo. Download the file and open it in a browser.','s63 s65',''),
'BeadModes':('Switch Mode or language without leaving the app, and say how long the choice should last: this once, until you leave, or always. A Mode that sends your words off the phone carries the dot and arrow.','mode s9','JT-MODE-02 · JT-LANG-01'),
'BeadMore':('Everything else the Bead can do, as a plain list: insert the last text again, switch Mode, edit by voice, ask, open Notes or History, hide it, or move it without dragging. The same actions are offered to TalkBack and Switch Access.','s61 s63','JT-ACC'),
'BeadEdit':('Select text, say the change, and compare before and after. Nothing is replaced until you choose Apply.','edit','JT-EDIT-01 · JT-EDIT-06'),
'BeadMoveCard':('Every move without a drag: nudge it, send it to the other edge, or keep a place for this app only.','s63 s64','JT-BEAD-04'),
'BeadMove':('Drag the Bead anywhere along an edge and it stays there in every app. Dropping it on Hide… opens the ways to hide it.','s63 s64',''),
'BeadHide':('Hide it for an hour, in this app, or until you turn it back on. After the third time in one app it offers to stay hidden there. The sheet lists the ways to bring it back.','s62 s64',''),
'BeadTab':('In search boxes the Bead waits as a small tab at the edge, so it is not in the way of short typing.','s64','JT-MODE-06'),
'BeadStates':('The whole system on one sheet: five looks, their variants, dark screens, and the same shapes with colour taken away.','s61 s62','JT-ACC'),
'BeadOff':('What you see if Android or the phone maker switches the Bead off: a notification or the tile where they still run, and the app itself every time.','s62','JT-REL-02 · JT-REL-04 · JT-REL-07'),
'Home':('Whether it is ready, a large button that makes a real note, a dictation that was kept for you, the latest ones with their outcomes, and your notes.','s51','JT-REL-01'),
'HomeDark':('The same screen in the dark theme. Cards are one step lighter than the page, and only the main button is light.','s51','JT-ACC'),
'History':('Every dictation with its outcome, including the ones that were kept, cancelled or went wrong. Search them, copy one, recover one you cancelled, or try one again.','s9','JT-HIST · JT-CAP-03'),
'HistoryDetail':('One dictation: the audio, what you said, what was written and exactly what changed. The Receipt lists the engine, where audio went, what was read and how the text got in.','s9 txt','JT-PRIV-03 · JT-TXT-02'),
'Notes':('One note: longer thoughts with headings and lists, in your own words. Talk to add to it, copy it, share it or send it on. It is kept until you delete it, and stays on this phone unless you share it, export it or let Android back it up.','s9','JT-NOTE-01 · JT-NOTE-02'),
'Words':('Names, terms and replacements, with no limit on entries. A word you have fixed twice is offered here, not in a pop-up.','s9','JT-DICT-01 · JT-SNIP · JT-QUIET'),
'TeachFromText':('Open a document and tick the names and terms worth learning. The file is read on the phone.','s9','JT-DICT-05'),
'Modes':('The nine built-in Modes and one of your own. Each says what it does to your words and whether anything leaves the phone.','mode','JT-MODE-01'),
'ModeBuiltIn':('A built-in Mode can be read but not changed. The example shows exactly what Tidy may do. One button makes your own copy.','mode','JT-MODE-01'),
'ModeEditor':('Your own Mode, copied from a built-in one. The example at the top changes with the settings, so you see what they do, and you can say an example of your own.','mode txt','JT-MODE-01 · JT-TXT-01'),
'AppRules':('Which Mode each kind of app, text box or single app gets. A rule Just Talk has noticed is proposed once, with its reason, and never switched on by itself.','mode','JT-MODE-06 · JT-MODE-08'),
'RuleEditor':('Everything for one app on one page. Each value says whether it was changed here or comes from the Mode or the global setting, and the rule says why it exists.','mode','JT-MODE-07'),
'Languages':('Per language: whether it works on this phone or needs your key or the phone\'s own recogniser, whether Tidy and spoken commands work in it, and whether Just Talk notices by itself that you are speaking it.','s9','JT-LANG-01 to 03 · JT-QA-02'),
'Engines':('Speech and clean-up engines: where each one runs, its size, its measured speed on this phone, and its accuracy once that has been measured. Your own keys and your own server are on the same page.','eng','JT-ENG-01 to 09'),
'Bead':('Pick a preset, see it in the preview, then tune. The last change can always be undone.','cus','JT-STU-10'),
'BeadLook':('Place, skin, size, opacity, idle behaviour, meter and a stronger outline, with a preview you can drag.','skin','JT-STU-01'),
'BeadBehaviour':('Where the Bead shows and how long hiding lasts, when a dictation pauses or finishes by itself, and what happens as the text goes in, such as how long Undo stays.','s64 cus','JT-STU-11'),
'BeadGestures':('Three gestures are on from the start. Every other one says what it costs, or where it works, before you switch it on. Keys and buttons are here too.','bind','JT-STU-04'),
'SkinEditor':('Change shapes, colours and sounds. A skin that would hide a look or fail contrast cannot be saved: here the edge is too faint, and one button fixes it.','skin','JT-STU-01'),
'Automation':('Let other apps start a dictation or receive the result, one permission at a time.','cus','JT-AUTO'),
'ImportReview':('A shared pack is opened item by item. Anything that sends text, presses send or reads the screen arrives unticked.','share','JT-STU-09 · JT-STU-10'),
'Settings':('The whole app in one short list, with search over every setting.','s51','JT-STU-11'),
'Surfaces':('Every way in, whether it is on, and what it does. Bank mode has its own row, and a note says what still works if the Bead goes missing.','s5','JT-SRF'),
'Health':('Live checks, the phone-specific steps, your own counts of Inserted, Check it and Kept, a way to reset the Bead, and a test that runs the whole path.','s10','JT-REL-01 · JT-REL-08 · JT-REL-11 · JT-QA-03'),
'Privacy':('What Just Talk has sent off the phone, what it notices, how long things are kept, and a pause that stops it noticing anything.','s9','JT-PRIV-02 · JT-PRIV-08 · JT-PRIV-10'),
'AccessLog':('Every time Just Talk looked at a text box, and every time another app used it: when, in which app, what kind of look, and why. Password boxes are left alone and only counted.','s9','JT-PRIV-04'),
'Stats':('Words, speed and time saved, counted on the phone and never uploaded. One switch stops the counting and one button wipes it.','s9','JT-STAT'),
'Welcome':('One promise, one example of what the clean-up does, and two ways forward. No account, no carousel.','s52','JT-ONB-01'),
'WelcomeTalkBack':('The first screen when Android reports that a screen reader is on: the same promise, and an offer of the Accessible set-up that says what it changes.','s52','JT-ONB-01 · JT-ACC-22'),
'TryFirst':('The first dictation needs only the microphone. The better model downloads while you carry on.','s52','JT-ONB-01'),
'WaysIn':('The Bead, which is recommended, or the Just Talk keyboard, with what each one needs. You can use both. People whose bank app is strict are told here, before they choose.','s5 s52','JT-ONB-03 · JT-REL-09'),
'Disclosure':('What accessibility access is used for, what is read each time, and what it never does. A second button leads to the keyboard, which needs none of it.','s9 s52','JT-PRIV-09 · JT-PRIV-12'),
'FindSwitch':('A picture of the two switches Android will show, and which one to leave for later.','s52','JT-ONB-05'),
'Practice':('Five things to try once, in a safe box: tap, hold, keep listening, cancel and get it back, and undo. Here the hold is under way.','s52 s63','JT-ONB-04'),
'PracticeTapOnly':('Practice in the Accessible set-up, with nothing to hold or slide: start and finish, cancel and get it back, undo, and open More beside the Bead.','s52 s63','JT-ONB-04 · JT-ACC'),
'HowTidy':('The same sentence under Tidy and Rewrite, so the choice is made by looking.','s52 txt','JT-TXT-01'),
'KeepAwake':('The two settings this maker\'s phones need, each with its state: one was detected, one is still to do. Permission for notifications is asked for here, with the reason.','s52','JT-REL-08'),
'Keyboard':('A voice keyboard that needs no accessibility access. It switches back to your own keyboard when you finish.','s5','JT-SRF · JT-REL-06'),
'SystemSurfaces':('The tile in four of its states, the notifications for an open microphone and for kept text, the widget and the live update.','s5','JT-SRF'),
'BankMode':('Some bank apps will not open while any accessibility service is on. Bank mode switches Just Talk\'s off and shows two ways to bring it back.','s64','JT-REL-09'),
'Tablet':('On a tablet with a keyboard, Live text sits beside the pill and one key combination starts and finishes.','s64 s65','JT-STU-04'),
'BeadOffApp':('What you see when you open Just Talk after the phone has switched the Bead off: the cause, a line that nothing you said was lost, and the two steps that bring it back.','s62','JT-REL-02 · JT-REL-07'),
'BeadAccessible':('The Accessible set-up: a larger Bead with a stronger outline and a More button beside it, so nothing needs a hold or a slide.','s62 s63','JT-ACC'),
'BeadKeptDark':('The *Kept* card over another app, in the dark theme.','s65 ins','JT-INS-01 · JT-ACC'),
'LargeText':('Text at 200% on a narrow phone. The hold readout and the pill take two rows, and strips and cards grow with their words. In the last card, Retry has moved into More.','s65','JT-ACC'),
'BeadFeel':('Sounds, vibration, motion and labels, on a page of their own. Each of the four sounds plays when you tap it.','cus','JT-STU-11'),
'HomeFirstDay':('Home before the first dictation: a short lesson, one large button, and a line that says where your dictations will show up.','s51 s52','JT-ONB-01'),
'HistoryEmpty':('History before anything has been said: one line and one button.','s9','JT-HIST'),
'HistoryDark':('History in the dark theme. Every outcome keeps its word and its icon.','s9','JT-HIST · JT-ACC'),
'HealthFix':('Health when one check fails: the failure comes first, with one sentence and one button, and the checks that pass are one group below it.','s10','JT-REL-01 · JT-REL-08'),
'KeyboardListening':('The Just Talk keyboard with the microphone open. The Bead grows in the centre, your words go straight into the text box, and Cancel stays in sight.','s5','JT-SRF-02'),
'Capture':('The one recording screen in the app. "Dictate a note", the tile and the widget open it, and so does the Bead where Android refuses it the microphone. Here the tile opened it, so the words go to the clipboard, and to History and Notes.','s5 cap','JT-SRF-03 · JT-CAP-01'),
'SkinTally':('The same five looks as a mixing desk, for people who want every readout.','skin','JT-STU-01'),
'SkinBlend':('The same five looks tinted from the wallpaper.','skin','JT-STU-01'),
}
groups={}
rows={}
for f in idx['order']: rows[f[:-8]]=idx['boards'][f]
heads=[]
for k,v in idx['notes'].items(): heads.append((v['page'],v['y'],v['text']))
out=['# Screens','',
 f"Every screen in the design, in the order of the canvas: {len(rows)-1} still screens and one you can use. Images are in [`design/screens/`](../design/screens/) and their sources in [`design/canvas/`](../design/canvas/). The words on them follow [Copy](copy.md), the paths between them follow [Flows](flows.md), and the Bead is specified in [The Bead](bead-spec.md).",'',
 'The screens show a phone that is already set up, with example people, messages and figures. Numbers such as "0.4 s" or "10 s of speech in 1.1 s" are examples of what the screen would show, not measurements. No screen has been built or tested on a phone.','']
pn={p['id']:p['name'] for p in idx['pages']}
miss=[n for n in rows if n not in E]; extra=[n for n in E if n not in rows]
for pid,pname in pn.items():
    out+=[f'## {pname}','']
    hs=sorted([(y,t) for p,y,t in heads if p==pid])
    for i,(hy,t) in enumerate(hs):
        hi=hs[i+1][0] if i+1<len(hs) else 10**9
        names=sorted([n for n,b in rows.items() if b['page']==pid and hy<=b['y']<hi],key=lambda n:(rows[n]['y'],rows[n]['x']))
        if t!=pname: out+=[f'### {t}','']
        out+=['| | |','|---|---|']
        for n in names:
            d,secs,ids=E.get(n,('TODO','',''))
            title=rows[n]['title'].replace('|','\\|')
            for pre in ('Bead · ','Settings · ','Modes · ','Words · ','History · ','First run · '):
                if title.startswith(pre) and pid in('bead','start') : title=title[len(pre):]
            links=' · '.join(f'[{N[s]}]({B}{A[s]})' for s in secs.split())
            spec='Brief '+links+(f' · {ids}' if ids else '')
            wide=rows[n]['w']>500
            img='' if n=='BeadTry' else f'<a href="../design/screens/{n}.png"><img src="../design/screens/{n}.png" width="{300 if wide else 150}" alt="{title}"></a>'
            if n=='BeadTry': img='[The model](../../prototype/bead-lab/index.html)'
            out.append(f'| {img} | **{title[0].upper()+title[1:]}**<br>{d}<br><sub>{spec}</sub> |')
        out.append('')
open(R+'/docs/ux/screens.md','w').write('\n'.join(out).rstrip()+'\n')
print('rows',len(rows),'missing notes',miss,'notes without a screen',extra)
