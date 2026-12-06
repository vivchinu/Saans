// Bridges browser APIs the prototype uses to native Android (TTS, keep-awake, background playback).
(function () {
  var N = window.SaansNative;
  if (!N) return;
  function Utter(text) { this.text = text; this.rate = 1; this.pitch = 1; }
  try { window.SpeechSynthesisUtterance = Utter; } catch (e) {}
  var synth = {
    speak: function (u) { N.speak(String(u.text), +u.rate || 1, +u.pitch || 1); },
    cancel: function () { N.stopSpeaking(); }
  };
  try { Object.defineProperty(window, 'speechSynthesis', { value: synth, configurable: true }); } catch (e) { window.speechSynthesis = synth; }
  var lock = {
    request: function () {
      N.sessionActive(true);
      return Promise.resolve({ release: function () { N.sessionActive(false); return Promise.resolve(); } });
    }
  };
  try { Object.defineProperty(navigator, 'wakeLock', { value: lock, configurable: true }); } catch (e) {}
})();
