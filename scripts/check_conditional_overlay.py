#!/usr/bin/env python3
"""Static checks only; a real-device test is still mandatory."""
from pathlib import Path
root=Path(__file__).resolve().parents[1]
base=root/'app/src/main/java/com/youabsorb/mobile/assistant'
sess=(base/'YouAbsorbVoiceSession.kt').read_text()
ui=(base/'AssistantSetupCard.kt').read_text()
floating=(base/'FloatingAssistantService.kt').read_text()
manifest=(root/'app/src/main/AndroidManifest.xml').read_text()
checks={
'assistant session creates the floating panel': 'onCreateContentView' in sess and 'AssistantSessionPanel' in sess,
'assistant window is bottom aligned and non-dimming': 'Gravity.BOTTOM' in sess and 'clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND' in sess,
'floating launcher uses the normal overlay permission': 'TYPE_APPLICATION_OVERLAY' in floating and 'SYSTEM_ALERT_WINDOW' in manifest,
'floating launcher is user stoppable': 'ACTION_STOP' in floating and 'stopSelf()' in floating,
'window request is visible in diagnostics': 'recordOverlay("WINDOW_REQUESTED"' in sess and 'store.overlayStatus()' in ui,
'no accessibility service': 'BIND_ACCESSIBILITY_SERVICE' not in manifest,
}
for name,ok in checks.items():
  print(('PASS' if ok else 'FAIL')+': '+name)
assert all(checks.values()), 'Static overlay check failed'
