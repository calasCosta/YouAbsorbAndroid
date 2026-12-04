"""Static source checks only; NOT an Android build or device verification."""
from pathlib import Path
import xml.etree.ElementTree as ET
root=Path(__file__).resolve().parent.parent
manifest=ET.parse(root/'app/src/main/AndroidManifest.xml').getroot()
ns='{http://schemas.android.com/apk/res/android}'
services=manifest.findall('./application/service')
voice=next(s for s in services if s.get(ns+'name')=='.assistant.YouAbsorbVoiceInteractionService')
assert voice.get(ns+'permission')=='android.permission.BIND_VOICE_INTERACTION'
assert voice.find('meta-data').get(ns+'resource')=='@xml/youabsorb_voice_interaction'
xml=ET.parse(root/'app/src/main/res/xml/youabsorb_voice_interaction.xml').getroot()
assert xml.get(ns+'supportsAssist')=='true'
assert xml.get(ns+'sessionService')=='com.youabsorb.mobile.assistant.YouAbsorbSessionService'
session=(root/'app/src/main/java/com/youabsorb/mobile/assistant/YouAbsorbVoiceSession.kt').read_text()
assert 'setUiEnabled(false)' in session
assert 'onHandleAssist(state: AssistState)' in session
assert 'onHandleAssist(data: Bundle?' in session
print('MODULE2 STATIC CHECK PASS — services, metadata, API callbacks, headless safety present')
