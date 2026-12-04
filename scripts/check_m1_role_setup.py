#!/usr/bin/env python3
import pathlib, xml.etree.ElementTree as ET
r=pathlib.Path(__file__).resolve().parents[1]
ns='{http://schemas.android.com/apk/res/android}'
xml=ET.parse(r/'app/src/main/res/xml/youabsorb_voice_interaction.xml').getroot()
recognition=xml.attrib.get(ns+'recognitionService')
assert recognition == 'com.youabsorb.mobile.assistant.YouAbsorbRecognitionService', recognition
assert xml.attrib.get(ns+'sessionService')
assert xml.attrib.get(ns+'supportsAssist') == 'true'
manifest=ET.parse(r/'app/src/main/AndroidManifest.xml').getroot()
services=manifest.findall('.//service')
assert any(s.attrib.get(ns+'name')=='.assistant.YouAbsorbRecognitionService' and
           s.attrib.get(ns+'permission')=='android.permission.BIND_SPEECH_RECOGNITION_SERVICE'
           for s in services)
assert any(s.attrib.get(ns+'name')=='.assistant.YouAbsorbVoiceInteractionService' and
           s.attrib.get(ns+'permission')=='android.permission.BIND_VOICE_INTERACTION'
           for s in services)
source=(r/'app/src/main/java/com/youabsorb/mobile/assistant/AssistantOnboardingPrompt.kt').read_text()
assert 'createRequestRoleIntent(RoleManager.ROLE_ASSISTANT)' in source
assert 'Select assistant' in source
assert 'compact assistant test panel' in source or 'compact test panel' in source
print('PASS: assistant metadata, manifest, and explicit role onboarding')
